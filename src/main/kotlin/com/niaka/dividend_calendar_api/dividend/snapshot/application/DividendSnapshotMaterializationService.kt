package com.niaka.dividend_calendar_api.dividend.snapshot.application

import com.niaka.dividend_calendar_api.dividend.domain.DividendType
import com.niaka.dividend_calendar_api.dividend.domain.ShareType
import com.niaka.dividend_calendar_api.dividend.raw.domain.DividendRawRecordEntity
import com.niaka.dividend_calendar_api.dividend.raw.infrastructure.DividendRawRecordRepository
import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotEntity
import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotMaterializationResult
import com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure.DividendSnapshotJpaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.niaka.dividend_calendar_api.stock.domain.StockCompanyEntity
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.OffsetDateTime

@Service
class DividendSnapshotMaterializationService(
    private val dividendRawRecordRepository: DividendRawRecordRepository,
    private val dividendSnapshotJpaRepository: DividendSnapshotJpaRepository,
    private val stockCompanyRepository: StockCompanyRepository,
) {

    @Transactional
    fun materialize(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ): DividendSnapshotMaterializationResult {
        val rawRecords = dividendRawRecordRepository
            .findByCorpCodeAndBusinessYearAndReportCodeOrderByFetchedAtDescIdDesc(
                corpCode = corpCode,
                businessYear = businessYear,
                reportCode = reportCode,
            )
        val stockCompany = stockCompanyRepository.findByCorpCode(corpCode)

        val snapshots = rawRecords
            .asSequence()
            .filter { it.isSnapshotCandidate() }
            .mapNotNull { raw -> raw.toSnapshotEntityOrNull(stockCompany) }
            .groupBy { snapshot ->
                SnapshotKey(
                    corpCode = snapshot.corpCode,
                    baseYear = snapshot.baseYear,
                    reportCode = snapshot.reportCode,
                    shareType = snapshot.shareType,
                    dividendType = snapshot.dividendType,
                )
            }
            .mapNotNull { (_, duplicates) ->
                duplicates.maxWithOrNull(
                    compareBy<DividendSnapshotEntity> { it.lastYearDps }
                        .thenBy { it.avg3yDps }
                        .thenBy { it.lastSyncedAt },
                )
            }
            .map { snapshot ->
                val existing = dividendSnapshotJpaRepository
                    .findByCorpCodeAndBaseYearAndReportCodeAndShareTypeAndDividendType(
                        corpCode = snapshot.corpCode,
                        baseYear = snapshot.baseYear,
                        reportCode = snapshot.reportCode,
                        shareType = snapshot.shareType,
                        dividendType = snapshot.dividendType,
                    )

                if (existing == null) {
                    snapshot
                } else {
                    DividendSnapshotEntity(
                        id = existing.id,
                        corpCode = snapshot.corpCode,
                        stockCode = snapshot.stockCode ?: existing.stockCode,
                        companyName = snapshot.companyName,
                        shareType = snapshot.shareType,
                        dividendType = snapshot.dividendType,
                        reportCode = snapshot.reportCode,
                        baseYear = snapshot.baseYear,
                        lastYearDps = snapshot.lastYearDps,
                        avg3yDps = snapshot.avg3yDps,
                        year1Dps = snapshot.year1Dps,
                        year2Dps = snapshot.year2Dps,
                        year3Dps = snapshot.year3Dps,
                        sourceReceiptNumber = snapshot.sourceReceiptNumber,
                        sourceCategory = snapshot.sourceCategory,
                        lastSyncedAt = snapshot.lastSyncedAt,
                    )
                }
            }
            .map { dividendSnapshotJpaRepository.save(it) }
            .toList()

        return DividendSnapshotMaterializationResult(
            snapshotCount = snapshots.size,
            snapshots = snapshots,
        )
    }

    private fun DividendRawRecordEntity.isSnapshotCandidate(): Boolean {
        val normalizedCategory = category.toCategoryKey()

        val isPerShareDividend = normalizedCategory.startsWith("주당") ||
            normalizedCategory.startsWith("1주당")
        val isCashDividend = normalizedCategory.contains("현금배당금")
        val isExcludedCategory = EXCLUDED_CATEGORY_KEYWORDS.any { keyword ->
            normalizedCategory.contains(keyword)
        }

        return isPerShareDividend && isCashDividend && !isExcludedCategory
    }

    private fun DividendRawRecordEntity.toSnapshotEntityOrNull(
        stockCompany: StockCompanyEntity?,
    ): DividendSnapshotEntity? {
        val year1Dps = currentTerm.toDpsOrNull() ?: return null
        val year2Dps = previousTerm.toDpsOrNull() ?: return null
        val year3Dps = twoYearsAgo.toDpsOrNull() ?: return null
        val average = listOf(year1Dps, year2Dps, year3Dps)
            .averageDps()

        return DividendSnapshotEntity(
            corpCode = corpCode,
            stockCode = stockCompany?.stockCode,
            companyName = stockCompany?.corpName ?: corporationName,
            shareType = stockKind.toShareType(),
            dividendType = reportCode.toDividendType(),
            reportCode = reportCode,
            baseYear = businessYear,
            lastYearDps = year1Dps,
            avg3yDps = average,
            year1Dps = year1Dps,
            year2Dps = year2Dps,
            year3Dps = year3Dps,
            sourceReceiptNumber = receiptNumber,
            sourceCategory = category,
            lastSyncedAt = fetchedAt,
        )
    }

    private fun String.toShareType(): ShareType {
        val normalized = lowercase()
        return when {
            normalized.contains("우선") -> ShareType.PREFERRED
            normalized.contains("종류주") -> ShareType.PREFERRED
            normalized.contains("preferred") -> ShareType.PREFERRED
            normalized.isBlank() -> ShareType.UNKNOWN
            else -> ShareType.COMMON
        }
    }

    private fun String.toDividendType(): DividendType =
        when (trim()) {
            "11011" -> DividendType.FINAL
            "11012" -> DividendType.HALF_YEAR
            "11013", "11014" -> DividendType.QUARTER
            else -> DividendType.UNKNOWN
        }

    private fun String.toDpsOrNull(): BigDecimal? {
        val normalized = trim()
        if (normalized.isBlank() || normalized in EMPTY_DPS_MARKERS) {
            return BigDecimal.ZERO
        }

        val cleaned = normalized
            .replace(",", "")
            .replace("원", "")
            .replace(" ", "")
        val matched = DPS_NUMBER_REGEX.find(cleaned)?.value ?: return null

        return matched.toBigDecimalOrNull()
    }

    private fun String.toCategoryKey(): String =
        trim()
            .replace(" ", "")
            .replace("\u00A0", "")
            .lowercase()

    private fun List<BigDecimal>.averageDps(): BigDecimal {
        if (isEmpty()) {
            return BigDecimal.ZERO
        }

        val sum = fold(BigDecimal.ZERO, BigDecimal::add)
        return sum.divide(BigDecimal(size), 4, RoundingMode.HALF_UP)
    }

    private data class SnapshotKey(
        val corpCode: String,
        val baseYear: Int,
        val reportCode: String,
        val shareType: ShareType,
        val dividendType: DividendType,
    )

    companion object {
        private val DPS_NUMBER_REGEX = Regex("""-?\d+(\.\d+)?""")
        private val EMPTY_DPS_MARKERS = setOf("-", "--", "—", "―", "없음", "해당없음", "n/a")
        private val EXCLUDED_CATEGORY_KEYWORDS = setOf(
            "총액",
            "수익률",
            "배당성향",
            "주당순이익",
            "연결",
            "별도",
        )
    }
}
