package com.niaka.dividend_calendar_api.stock.application

import com.niaka.dividend_calendar_api.dart.client.dto.OpenDartCorpCodeItem
import com.niaka.dividend_calendar_api.dart.service.OpenDartCorpCodeFacade
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotStockCompanyEnrichmentResult
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotStockCompanyEnrichmentService
import com.niaka.dividend_calendar_api.stock.domain.StockCompanyEntity
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime

@Service
class StockCompanySyncService(
    private val openDartCorpCodeFacade: OpenDartCorpCodeFacade,
    private val stockCompanyRepository: StockCompanyRepository,
    private val dividendSnapshotStockCompanyEnrichmentService: DividendSnapshotStockCompanyEnrichmentService,
) {

    @Transactional
    fun sync(
        limit: Int? = null,
        query: String? = null,
    ): StockCompanySyncResult {
        val removedUnlistedCount = stockCompanyRepository.deleteByIsListedFalse()
        val listedCorpCodes = openDartCorpCodeFacade.fetchCorpCodes()
            .filter { it.isListedCandidate() }
        val filteredCorpCodes = listedCorpCodes
            .filterByQuery(query)
        val corpCodes = listedCorpCodes
            .let { filteredCorpCodes }
            .let { items ->
                limit?.let { boundedLimit ->
                    items.take(boundedLimit)
                } ?: items
            }
        var insertedCount = 0
        var updatedCount = 0
        val totalCount = corpCodes.size

        logger.info(
            "Starting stock company sync. listedCount={}, filteredCount={}, totalCount={}, limit={}, query={}, removedUnlistedCount={}",
            listedCorpCodes.size,
            filteredCorpCodes.size,
            totalCount,
            limit,
            query,
            removedUnlistedCount,
        )

        corpCodes.forEachIndexed { index, item ->
            val existing = stockCompanyRepository.findByCorpCode(item.corpCode)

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
            "Completed stock company sync. totalCount={}, insertedCount={}, updatedCount={}, removedUnlistedCount={}, query={}, snapshotCandidateCount={}, snapshotEnrichedCount={}, snapshotSkippedCount={}",
            totalCount,
            insertedCount,
            updatedCount,
            removedUnlistedCount,
            query,
            enrichmentResult.candidateCount,
            enrichmentResult.enrichedCount,
            enrichmentResult.skippedCount,
        )

        return StockCompanySyncResult(
            totalCount = totalCount,
            insertedCount = insertedCount,
            updatedCount = updatedCount,
            removedUnlistedCount = removedUnlistedCount,
            snapshotCandidateCount = enrichmentResult.candidateCount,
            snapshotEnrichedCount = enrichmentResult.enrichedCount,
            snapshotSkippedCount = enrichmentResult.skippedCount,
            appliedLimit = limit,
            appliedQuery = query?.trim()?.takeIf { it.isNotBlank() },
        )
    }

    private fun OpenDartCorpCodeItem.toEntity(): StockCompanyEntity {
        val now = OffsetDateTime.now()
        return StockCompanyEntity(
            corpCode = corpCode,
            stockCode = normalizeStockCode(stockCode),
            corpName = corpName.trim(),
            corpCls = inferCorpCls(stockCode),
            modifyDate = modifyDate,
            isListed = !stockCode.isNullOrBlank(),
            isActive = true,
            createdAt = now,
            updatedAt = now,
        )
    }

    private fun StockCompanyEntity.merge(item: OpenDartCorpCodeItem): StockCompanyEntity =
        StockCompanyEntity(
            id = id,
            corpCode = corpCode,
            stockCode = normalizeStockCode(item.stockCode),
            corpName = item.corpName.trim(),
            corpCls = inferCorpCls(item.stockCode),
            modifyDate = item.modifyDate,
            isListed = !item.stockCode.isNullOrBlank(),
            isActive = true,
            createdAt = createdAt,
            updatedAt = OffsetDateTime.now(),
        )

    private fun inferCorpCls(stockCode: String?): String? =
        stockCode
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { "LISTED" }

    private fun normalizeStockCode(stockCode: String?): String? =
        stockCode?.trim()?.takeUnless { it.isBlank() }

    private fun OpenDartCorpCodeItem.isListedCandidate(): Boolean =
        !normalizeStockCode(stockCode).isNullOrBlank()

    private fun List<OpenDartCorpCodeItem>.filterByQuery(query: String?): List<OpenDartCorpCodeItem> {
        val normalizedQuery = query?.trim()?.lowercase()?.takeIf { it.isNotBlank() } ?: return this
        return filter { item ->
            item.corpName.lowercase().contains(normalizedQuery) ||
                (item.stockCode?.lowercase()?.contains(normalizedQuery) == true)
        }
    }

    companion object {
        private val logger = LoggerFactory.getLogger(StockCompanySyncService::class.java)
        private const val PROGRESS_LOG_INTERVAL = 10
    }
}

data class StockCompanySyncResult(
    val totalCount: Int,
    val insertedCount: Int,
    val updatedCount: Int,
    val removedUnlistedCount: Long,
    val snapshotCandidateCount: Int,
    val snapshotEnrichedCount: Int,
    val snapshotSkippedCount: Int,
    val appliedLimit: Int? = null,
    val appliedQuery: String? = null,
)
