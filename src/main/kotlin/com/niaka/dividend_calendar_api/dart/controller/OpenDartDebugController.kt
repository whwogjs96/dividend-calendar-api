package com.niaka.dividend_calendar_api.dart.controller

import com.niaka.dividend_calendar_api.dart.dto.OpenDartDividendDebugResponse
import com.niaka.dividend_calendar_api.dart.dto.OpenDartSnapshotDebugItem
import com.niaka.dividend_calendar_api.dart.service.OpenDartDividendFacade
import com.niaka.dividend_calendar_api.dividend.raw.application.DividendRawIngestionService
import com.niaka.dividend_calendar_api.dividend.snapshot.application.DividendSnapshotMaterializationService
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
}
