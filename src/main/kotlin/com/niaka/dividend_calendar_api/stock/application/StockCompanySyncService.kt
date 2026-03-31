package com.niaka.dividend_calendar_api.stock.application

import com.niaka.dividend_calendar_api.dart.client.dto.OpenDartCorpCodeItem
import com.niaka.dividend_calendar_api.dart.service.OpenDartCorpCodeFacade
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotStockCompanyEnrichmentResult
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotStockCompanyEnrichmentService
import com.niaka.dividend_calendar_api.stock.domain.StockCompanyEntity
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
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
    fun sync(): StockCompanySyncResult {
        val corpCodes = openDartCorpCodeFacade.fetchCorpCodes()
        var insertedCount = 0
        var updatedCount = 0

        corpCodes.forEach { item ->
            val existing = stockCompanyRepository.findByCorpCode(item.corpCode)

            if (existing == null) {
                stockCompanyRepository.save(item.toEntity())
                insertedCount += 1
            } else {
                stockCompanyRepository.save(existing.merge(item))
                updatedCount += 1
            }
        }
        val enrichmentResult = dividendSnapshotStockCompanyEnrichmentService.enrichMissingStockCodes()

        return StockCompanySyncResult(
            totalCount = corpCodes.size,
            insertedCount = insertedCount,
            updatedCount = updatedCount,
            snapshotCandidateCount = enrichmentResult.candidateCount,
            snapshotEnrichedCount = enrichmentResult.enrichedCount,
            snapshotSkippedCount = enrichmentResult.skippedCount,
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
}

data class StockCompanySyncResult(
    val totalCount: Int,
    val insertedCount: Int,
    val updatedCount: Int,
    val snapshotCandidateCount: Int,
    val snapshotEnrichedCount: Int,
    val snapshotSkippedCount: Int,
)
