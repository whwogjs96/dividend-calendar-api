package com.niaka.dividend_calendar_api.stock.application

import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartCorpCodeItem
import com.niaka.dividend_calendar_api.dart.application.OpenDartCorpCodeFacade
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotStockCompanyEnrichmentResult
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotStockCompanyEnrichmentService
import com.niaka.dividend_calendar_api.krx.infrastructure.client.dto.KrxListedStockItem
import com.niaka.dividend_calendar_api.krx.application.KrxListedStockFacade
import com.niaka.dividend_calendar_api.stock.domain.StockCompanyEntity
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime

@Service
class StockCompanySyncService(
    private val krxListedStockFacade: KrxListedStockFacade,
    private val openDartCorpCodeFacade: OpenDartCorpCodeFacade,
    private val stockCompanyRepository: StockCompanyRepository,
    private val dividendSnapshotStockCompanyEnrichmentService: DividendSnapshotStockCompanyEnrichmentService,
) {

    @Transactional
    fun sync(
        limit: Int? = null,
        query: String? = null,
    ): StockCompanySyncResult {
        val krxListedStocks = krxListedStockFacade.fetchListedStocks()
        val openDartCorpCodes = openDartCorpCodeFacade.fetchCorpCodes()
        val dartByStockCode = openDartCorpCodes
            .mapNotNull { item ->
                normalizeStockCode(item.stockCode)?.let { stockCode -> stockCode to item }
            }
            .toMap()

        val filteredListedStocks = krxListedStocks.items
            .filterByQuery(query)
        val joinedCompanies = filteredListedStocks.mapNotNull { item ->
            dartByStockCode[normalizeStockCode(item.stockCode)]?.let { dartItem ->
                JoinedListedCompany(
                    krx = item,
                    dart = dartItem,
                )
            }
        }
        val companies = joinedCompanies.let { items ->
            limit?.let { boundedLimit ->
                items.take(boundedLimit)
            } ?: items
        }

        val removedCount = if (query.isNullOrBlank() && limit == null) {
            val currentCount = stockCompanyRepository.count()
            if (currentCount > 0) {
                stockCompanyRepository.deleteAllInBatch()
            }
            currentCount
        } else {
            0L
        }

        val unmatchedCorpCodeCount = filteredListedStocks.size - joinedCompanies.size
        var insertedCount = 0
        var updatedCount = 0
        val totalCount = companies.size

        logger.info(
            "Starting stock company sync. krxBaseDate={}, krxTotalCount={}, filteredCount={}, matchedCount={}, unmatchedCorpCodeCount={}, totalCount={}, limit={}, query={}, removedCount={}",
            krxListedStocks.baseDate,
            krxListedStocks.totalCount,
            filteredListedStocks.size,
            joinedCompanies.size,
            unmatchedCorpCodeCount,
            totalCount,
            limit,
            query,
            removedCount,
        )

        companies.forEachIndexed { index, item ->
            val existing = stockCompanyRepository.findByCorpCode(item.dart.corpCode)

            if (existing == null) {
                stockCompanyRepository.save(item.toEntity())
                insertedCount += 1
            } else {
                stockCompanyRepository.save(existing.merge(item))
                updatedCount += 1
            }

            val processedCount = index + 1
            if (processedCount == 1 || processedCount % PROGRESS_LOG_INTERVAL == 0 || processedCount == totalCount) {
                logger.info(
                    "Stock company sync progress. processedCount={}, totalCount={}, insertedCount={}, updatedCount={}",
                    processedCount,
                    totalCount,
                    insertedCount,
                    updatedCount,
                )
            }
        }
        val enrichmentResult = dividendSnapshotStockCompanyEnrichmentService.enrichMissingStockCodes()
        logger.info(
            "Completed stock company sync. krxBaseDate={}, totalCount={}, insertedCount={}, updatedCount={}, unmatchedCorpCodeCount={}, removedCount={}, query={}, snapshotCandidateCount={}, snapshotEnrichedCount={}, snapshotSkippedCount={}",
            krxListedStocks.baseDate,
            totalCount,
            insertedCount,
            updatedCount,
            unmatchedCorpCodeCount,
            removedCount,
            query,
            enrichmentResult.candidateCount,
            enrichmentResult.enrichedCount,
            enrichmentResult.skippedCount,
        )

        return StockCompanySyncResult(
            totalCount = totalCount,
            insertedCount = insertedCount,
            updatedCount = updatedCount,
            unmatchedCorpCodeCount = unmatchedCorpCodeCount,
            removedCount = removedCount,
            snapshotCandidateCount = enrichmentResult.candidateCount,
            snapshotEnrichedCount = enrichmentResult.enrichedCount,
            snapshotSkippedCount = enrichmentResult.skippedCount,
            appliedLimit = limit,
            appliedQuery = query?.trim()?.takeIf { it.isNotBlank() },
            sourceBaseDate = krxListedStocks.baseDate,
        )
    }

    private fun JoinedListedCompany.toEntity(): StockCompanyEntity {
        val now = OffsetDateTime.now()
        return StockCompanyEntity(
            corpCode = dart.corpCode,
            stockCode = normalizeStockCode(krx.stockCode),
            corpName = displayName(),
            corpCls = krx.marketCategory?.trim(),
            modifyDate = dart.modifyDate,
            isListed = true,
            isActive = true,
            createdAt = now,
            updatedAt = now,
        )
    }

    private fun StockCompanyEntity.merge(item: JoinedListedCompany): StockCompanyEntity =
        StockCompanyEntity(
            id = id,
            corpCode = corpCode,
            stockCode = normalizeStockCode(item.krx.stockCode),
            corpName = item.displayName(),
            corpCls = item.krx.marketCategory?.trim(),
            modifyDate = item.dart.modifyDate,
            isListed = true,
            isActive = true,
            createdAt = createdAt,
            updatedAt = OffsetDateTime.now(),
        )

    private fun JoinedListedCompany.displayName(): String =
        krx.itemName.trim().takeIf { it.isNotBlank() }
            ?: krx.corporationName.trim().takeIf { it.isNotBlank() }
            ?: dart.corpName.trim()

    private fun normalizeStockCode(stockCode: String?): String? =
        stockCode
            ?.trim()
            ?.takeUnless { it.isBlank() }
            ?.replace(Regex("[^0-9]"), "")
            ?.takeIf { it.isNotBlank() }
            ?.padStart(6, '0')

    private fun List<KrxListedStockItem>.filterByQuery(query: String?): List<KrxListedStockItem> {
        val normalizedQuery = query?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return this
        return filter { item ->
            item.itemName.lowercase().contains(normalizedQuery) ||
                item.corporationName.lowercase().contains(normalizedQuery) ||
                item.stockCode.lowercase().contains(normalizedQuery)
        }
    }

    private data class JoinedListedCompany(
        val krx: KrxListedStockItem,
        val dart: OpenDartCorpCodeItem,
    )

    companion object {
        private val logger = LoggerFactory.getLogger(StockCompanySyncService::class.java)
        private const val PROGRESS_LOG_INTERVAL = 10
    }
}

data class StockCompanySyncResult(
    val totalCount: Int,
    val insertedCount: Int,
    val updatedCount: Int,
    val unmatchedCorpCodeCount: Int,
    val removedCount: Long,
    val snapshotCandidateCount: Int,
    val snapshotEnrichedCount: Int,
    val snapshotSkippedCount: Int,
    val appliedLimit: Int? = null,
    val appliedQuery: String? = null,
    val sourceBaseDate: String? = null,
)
