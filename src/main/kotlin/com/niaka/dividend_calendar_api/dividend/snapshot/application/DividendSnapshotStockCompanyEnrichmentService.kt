package com.niaka.dividend_calendar_api.dividend.snapshot.application

import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotEntity
import com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure.DividendSnapshotJpaRepository
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime

@Service
class DividendSnapshotStockCompanyEnrichmentService(
    private val dividendSnapshotJpaRepository: DividendSnapshotJpaRepository,
    private val stockCompanyRepository: StockCompanyRepository,
) {

    @Transactional
    fun enrichMissingStockCodes(): DividendSnapshotStockCompanyEnrichmentResult {
        val snapshots = dividendSnapshotJpaRepository.findAllWithMissingStockCode()
        var enrichedCount = 0
        var skippedCount = 0

        snapshots.forEach { snapshot ->
            val stockCompany = stockCompanyRepository.findByCorpCode(snapshot.corpCode)
            val stockCode = stockCompany?.stockCode

            if (stockCode.isNullOrBlank()) {
                skippedCount += 1
            } else {
                dividendSnapshotJpaRepository.save(
                    snapshot.withStockCompany(
                        stockCode = stockCode,
                        companyName = stockCompany.corpName,
                    ),
                )
                enrichedCount += 1
            }
        }

        return DividendSnapshotStockCompanyEnrichmentResult(
            candidateCount = snapshots.size,
            enrichedCount = enrichedCount,
            skippedCount = skippedCount,
        )
    }

    private fun DividendSnapshotEntity.withStockCompany(
        stockCode: String,
        companyName: String,
    ): DividendSnapshotEntity =
        DividendSnapshotEntity(
            id = id,
            corpCode = corpCode,
            stockCode = stockCode,
            companyName = companyName,
            shareType = shareType,
            dividendType = dividendType,
            reportCode = reportCode,
            baseYear = baseYear,
            lastYearDps = lastYearDps,
            avg3yDps = avg3yDps,
            year1Dps = year1Dps,
            year2Dps = year2Dps,
            year3Dps = year3Dps,
            sourceReceiptNumber = sourceReceiptNumber,
            sourceCategory = sourceCategory,
            lastSyncedAt = OffsetDateTime.now(),
        )
}

data class DividendSnapshotStockCompanyEnrichmentResult(
    val candidateCount: Int,
    val enrichedCount: Int,
    val skippedCount: Int,
)
