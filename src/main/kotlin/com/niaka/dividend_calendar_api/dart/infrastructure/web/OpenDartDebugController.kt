package com.niaka.dividend_calendar_api.dart.infrastructure.web

import com.niaka.dividend_calendar_api.dart.infrastructure.web.dto.OpenDartDividendBatchDebugItem
import com.niaka.dividend_calendar_api.dart.infrastructure.web.dto.OpenDartDividendBatchDebugResponse
import com.niaka.dividend_calendar_api.dart.infrastructure.web.dto.OpenDartDividendDebugResponse
import com.niaka.dividend_calendar_api.dart.infrastructure.web.dto.OpenDartSnapshotDebugItem
import com.niaka.dividend_calendar_api.dart.application.OpenDartDividendFacade
import com.niaka.dividend_calendar_api.dividend.raw.application.DividendRawIngestionService
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotMaterializationService
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.springframework.data.domain.PageRequest
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/debug/open-dart")
class OpenDartDebugController(
    private val openDartDividendFacade: OpenDartDividendFacade,
    private val dividendRawIngestionService: DividendRawIngestionService,
    private val dividendSnapshotMaterializationService: DividendSnapshotMaterializationService,
    private val stockCompanyRepository: StockCompanyRepository,
) {

    @GetMapping("/dividends")
    fun getDividends(
        @RequestParam corpCode: String,
        @RequestParam businessYear: Int,
        @RequestParam(defaultValue = "11011") reportCode: String,
    ): OpenDartDividendDebugResponse {
        val items = openDartDividendFacade.fetchDividendItems(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
        )
        val saveResult = dividendRawIngestionService.saveAll(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
            items = items,
        )
        val snapshotResult = dividendSnapshotMaterializationService.materialize(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
        )

        return OpenDartDividendDebugResponse(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
            count = items.size,
            savedCount = saveResult.savedCount,
            skippedCount = saveResult.skippedCount,
            snapshotCount = snapshotResult.snapshotCount,
            snapshots = snapshotResult.snapshots.map { snapshot ->
                OpenDartSnapshotDebugItem(
                    corpCode = snapshot.corpCode,
                    companyName = snapshot.companyName,
                    shareType = snapshot.shareType.name,
                    dividendType = snapshot.dividendType.name,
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
            },
            items = items,
        )
    }

    @GetMapping("/dividends/batch")
    fun getDividendsBatch(
        @RequestParam businessYear: Int,
        @RequestParam(defaultValue = "11011") reportCode: String,
        @RequestParam(defaultValue = "20") limit: Int,
    ): OpenDartDividendBatchDebugResponse {
        val companies = stockCompanyRepository.findAllByIsActiveTrueAndIsListedTrueOrderByIdAsc(
            PageRequest.of(0, limit),
        )

        val results = companies.map { company ->
            runCatching {
                val items = openDartDividendFacade.fetchDividendItems(
                    corpCode = company.corpCode,
                    businessYear = businessYear,
                    reportCode = reportCode,
                )
                val saveResult = dividendRawIngestionService.saveAll(
                    corpCode = company.corpCode,
                    businessYear = businessYear,
                    reportCode = reportCode,
                    items = items,
                )
                val snapshotResult = dividendSnapshotMaterializationService.materialize(
                    corpCode = company.corpCode,
                    businessYear = businessYear,
                    reportCode = reportCode,
                )

                OpenDartDividendBatchDebugItem(
                    corpCode = company.corpCode,
                    stockCode = company.stockCode.orEmpty(),
                    companyName = company.corpName,
                    fetchedCount = items.size,
                    savedCount = saveResult.savedCount,
                    skippedCount = saveResult.skippedCount,
                    snapshotCount = snapshotResult.snapshotCount,
                    status = "SUCCESS",
                )
            }.getOrElse { error ->
                OpenDartDividendBatchDebugItem(
                    corpCode = company.corpCode,
                    stockCode = company.stockCode.orEmpty(),
                    companyName = company.corpName,
                    status = "FAILED",
                    errorMessage = error.message,
                )
            }
        }

        return OpenDartDividendBatchDebugResponse(
            businessYear = businessYear,
            reportCode = reportCode,
            requestedLimit = limit,
            processedCount = results.size,
            successCount = results.count { it.status == "SUCCESS" },
            failureCount = results.count { it.status == "FAILED" },
            totalSavedCount = results.sumOf { it.savedCount },
            totalSkippedCount = results.sumOf { it.skippedCount },
            totalSnapshotCount = results.sumOf { it.snapshotCount },
            items = results,
        )
    }
}
