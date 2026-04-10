package com.niaka.dividend_calendar_api.sync.infrastructure.scheduler

import com.niaka.dividend_calendar_api.dividend.application.DividendAnnualReportRefreshService
import com.niaka.dividend_calendar_api.stock.application.StockCompanySyncService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class DataRefreshScheduler(
    private val stockCompanySyncService: StockCompanySyncService,
    private val dividendAnnualReportRefreshService: DividendAnnualReportRefreshService,
) {

    @Scheduled(cron = "0 0 5 1 * *", zone = "Asia/Seoul")
    fun syncStockCompaniesMonthly() {
        logger.info("Starting scheduled monthly stock company sync.")
        val result = stockCompanySyncService.sync()
        logger.info(
            "Completed scheduled monthly stock company sync. totalCount={}, insertedCount={}, updatedCount={}, removedCount={}, sourceBaseDate={}",
            result.totalCount,
            result.insertedCount,
            result.updatedCount,
            result.removedCount,
            result.sourceBaseDate,
        )
    }

    @Scheduled(cron = "0 0 6 * * MON-FRI", zone = "Asia/Seoul")
    fun refreshAnnualDividendsInSeason() {
        if (!dividendAnnualReportRefreshService.isAnnualReportSeason()) {
            logger.debug("Skipping seasonal annual dividend refresh because today is outside annual report season.")
            return
        }

        logger.info("Starting scheduled annual dividend refresh for annual report season.")
        val result = dividendAnnualReportRefreshService.refreshMissingPreviousYearAnnualSnapshots()
        logger.info(
            "Completed scheduled annual dividend refresh. targetYear={}, processedCompanyCount={}, refreshedCompanyCount={}, skippedCompanyCount={}, totalFetchedCount={}, totalSavedCount={}, totalSkippedCount={}, totalSnapshotCount={}",
            result.targetYear,
            result.processedCompanyCount,
            result.refreshedCompanyCount,
            result.skippedCompanyCount,
            result.totalFetchedCount,
            result.totalSavedCount,
            result.totalSkippedCount,
            result.totalSnapshotCount,
        )
    }

    companion object {
        private val logger = LoggerFactory.getLogger(DataRefreshScheduler::class.java)
    }
}
