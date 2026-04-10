package com.niaka.dividend_calendar_api.dividend.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dart.application.OpenDartDividendFacade
import com.niaka.dividend_calendar_api.dividend.domain.DividendType
import com.niaka.dividend_calendar_api.dividend.raw.application.DividendRawIngestionService
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotMaterializationService
import com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure.DividendSnapshotJpaRepository
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.MonthDay
import java.time.Year

@Service
class DividendAnnualReportRefreshService(
    private val stockCompanyRepository: StockCompanyRepository,
    private val openDartDividendFacade: OpenDartDividendFacade,
    private val dividendRawIngestionService: DividendRawIngestionService,
    private val dividendSnapshotMaterializationService: DividendSnapshotMaterializationService,
    private val dividendSnapshotJpaRepository: DividendSnapshotJpaRepository,
) {

    fun isAnnualReportSeason(date: LocalDate = LocalDate.now()): Boolean {
        val monthDay = MonthDay.from(date)
        return monthDay >= ANNUAL_REPORT_SEASON_START && monthDay <= ANNUAL_REPORT_SEASON_END
    }

    fun refreshForCorpCode(
        corpCode: String,
        years: List<Int> = defaultRefreshYears(),
    ): DividendAnnualReportRefreshResult {
        val normalizedCorpCode = corpCode.trim()
        if (normalizedCorpCode.isBlank()) {
            return DividendAnnualReportRefreshResult(
                corpCode = corpCode,
                attemptedYears = years.distinct(),
                refreshedYears = emptyList(),
            )
        }

        var totalFetchedCount = 0
        var totalSavedCount = 0
        var totalSkippedCount = 0
        var totalSnapshotCount = 0
        val refreshedYears = mutableListOf<Int>()
        val attemptedYears = years.distinct()

        attemptedYears.forEach { year ->
            runCatching {
                val items = openDartDividendFacade.fetchDividendItems(
                    corpCode = normalizedCorpCode,
                    businessYear = year,
                    reportCode = ANNUAL_REPORT_CODE,
                )
                totalFetchedCount += items.size
                val saveResult = dividendRawIngestionService.saveAll(
                    corpCode = normalizedCorpCode,
                    businessYear = year,
                    reportCode = ANNUAL_REPORT_CODE,
                    items = items,
                )
                totalSavedCount += saveResult.savedCount
                totalSkippedCount += saveResult.skippedCount

                val snapshotResult = dividendSnapshotMaterializationService.materialize(
                    corpCode = normalizedCorpCode,
                    businessYear = year,
                    reportCode = ANNUAL_REPORT_CODE,
                )
                totalSnapshotCount += snapshotResult.snapshotCount
                if (items.isNotEmpty() || snapshotResult.snapshotCount > 0) {
                    refreshedYears += year
                }
            }.onFailure { error ->
                if (error is ApiException && error.errorCode == ErrorCode.EXTERNAL_API_ERROR) {
                    logger.info(
                        "Skipping annual report refresh because no Open DART annual data is currently available. corpCode={}, businessYear={}, message={}",
                        normalizedCorpCode,
                        year,
                        error.message,
                    )
                } else {
                    logger.warn(
                        "Failed annual report refresh. corpCode={}, businessYear={}",
                        normalizedCorpCode,
                        year,
                        error,
                    )
                }
            }
        }

        return DividendAnnualReportRefreshResult(
            corpCode = normalizedCorpCode,
            attemptedYears = attemptedYears,
            refreshedYears = refreshedYears,
            totalFetchedCount = totalFetchedCount,
            totalSavedCount = totalSavedCount,
            totalSkippedCount = totalSkippedCount,
            totalSnapshotCount = totalSnapshotCount,
        )
    }

    fun refreshMissingPreviousYearAnnualSnapshots(): DividendAnnualBatchRefreshResult {
        val targetYear = Year.now().value - 1
        val companies = stockCompanyRepository.findAllByIsActiveTrueAndIsListedTrueOrderByIdAsc()

        var skippedCount = 0
        var refreshedCompanyCount = 0
        var totalFetchedCount = 0
        var totalSavedCount = 0
        var totalSkippedCount = 0
        var totalSnapshotCount = 0

        companies.forEach { company ->
            val alreadyPresent = dividendSnapshotJpaRepository.existsByCorpCodeAndBaseYearAndDividendType(
                corpCode = company.corpCode,
                baseYear = targetYear,
                dividendType = DividendType.FINAL,
            )

            if (alreadyPresent) {
                skippedCount += 1
                return@forEach
            }

            val result = refreshForCorpCode(
                corpCode = company.corpCode,
                years = listOf(targetYear),
            )

            if (result.refreshedYears.isNotEmpty()) {
                refreshedCompanyCount += 1
            }
            totalFetchedCount += result.totalFetchedCount
            totalSavedCount += result.totalSavedCount
            totalSkippedCount += result.totalSkippedCount
            totalSnapshotCount += result.totalSnapshotCount
        }

        return DividendAnnualBatchRefreshResult(
            targetYear = targetYear,
            processedCompanyCount = companies.size,
            refreshedCompanyCount = refreshedCompanyCount,
            skippedCompanyCount = skippedCount,
            totalFetchedCount = totalFetchedCount,
            totalSavedCount = totalSavedCount,
            totalSkippedCount = totalSkippedCount,
            totalSnapshotCount = totalSnapshotCount,
        )
    }

    private fun defaultRefreshYears(): List<Int> {
        val previousYear = Year.now().value - 1
        return listOf(previousYear, previousYear - 1)
    }

    companion object {
        private val logger = LoggerFactory.getLogger(DividendAnnualReportRefreshService::class.java)
        private const val ANNUAL_REPORT_CODE = "11011"
        private val ANNUAL_REPORT_SEASON_START = MonthDay.of(3, 1)
        private val ANNUAL_REPORT_SEASON_END = MonthDay.of(4, 15)
    }
}

data class DividendAnnualReportRefreshResult(
    val corpCode: String,
    val attemptedYears: List<Int>,
    val refreshedYears: List<Int>,
    val totalFetchedCount: Int = 0,
    val totalSavedCount: Int = 0,
    val totalSkippedCount: Int = 0,
    val totalSnapshotCount: Int = 0,
)

data class DividendAnnualBatchRefreshResult(
    val targetYear: Int,
    val processedCompanyCount: Int,
    val refreshedCompanyCount: Int,
    val skippedCompanyCount: Int,
    val totalFetchedCount: Int,
    val totalSavedCount: Int,
    val totalSkippedCount: Int,
    val totalSnapshotCount: Int,
)
