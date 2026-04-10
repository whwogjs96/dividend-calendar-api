package com.niaka.dividend_calendar_api.dividend.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dividend.application.DividendAnnualReportRefreshService
import com.niaka.dividend_calendar_api.dividend.application.port.`in`.GetDividendSnapshotUseCase
import com.niaka.dividend_calendar_api.dividend.application.port.out.LoadDividendSnapshotPort
import com.niaka.dividend_calendar_api.dividend.domain.DividendSnapshot
import com.niaka.dividend_calendar_api.dividend.infrastructure.web.dto.DividendSnapshotResponse
import org.springframework.stereotype.Service

@Service
class DividendSnapshotQueryService(
    private val loadDividendSnapshotPort: LoadDividendSnapshotPort,
    private val dividendAnnualReportRefreshService: DividendAnnualReportRefreshService,
) : GetDividendSnapshotUseCase {

    override fun getByCorpCode(corpCode: String): DividendSnapshotResponse {
        val normalizedCorpCode = corpCode.trim()
        if (normalizedCorpCode.isBlank()) {
            throw ApiException(ErrorCode.INVALID_INPUT, "corpCode는 비어 있을 수 없습니다.")
        }

        var snapshot = loadDividendSnapshotPort.loadByCorpCode(normalizedCorpCode)
        if (snapshot == null || shouldRefreshAnnualSnapshot(snapshot)) {
            dividendAnnualReportRefreshService.refreshForCorpCode(normalizedCorpCode)
            snapshot = loadDividendSnapshotPort.loadByCorpCode(normalizedCorpCode)
        }

        val resolvedSnapshot = snapshot
            ?: throw ApiException(ErrorCode.DIVIDEND_DATA_NOT_FOUND)

        return DividendSnapshotResponse(
            stockCode = resolvedSnapshot.stockCode,
            companyName = resolvedSnapshot.companyName,
            shareType = resolvedSnapshot.shareType.name,
            dividendType = resolvedSnapshot.dividendType.name,
            reprtCode = resolvedSnapshot.reprtCode,
            baseYear = resolvedSnapshot.baseYear,
            basisLabel = "${resolvedSnapshot.baseYear} ${reportLabel(resolvedSnapshot.reprtCode)} 기준",
            lastYearDps = resolvedSnapshot.lastYearDps,
            avg3yDps = resolvedSnapshot.avg3yDps,
            year1Dps = resolvedSnapshot.year1Dps,
            year2Dps = resolvedSnapshot.year2Dps,
            year3Dps = resolvedSnapshot.year3Dps,
            sourceRceptNo = resolvedSnapshot.sourceRceptNo,
            lastSyncedAt = resolvedSnapshot.lastSyncedAt,
        )
    }

    private fun shouldRefreshAnnualSnapshot(
        snapshot: DividendSnapshot,
    ): Boolean {
        if (!dividendAnnualReportRefreshService.isAnnualReportSeason()) {
            return false
        }

        val previousYear = java.time.Year.now().value - 1
        return snapshot.baseYear < previousYear || snapshot.reprtCode != ANNUAL_REPORT_CODE
    }

    private fun reportLabel(reportCode: String): String =
        when (reportCode) {
            "11011" -> "사업보고서"
            "11012" -> "반기보고서"
            "11013" -> "1분기보고서"
            "11014" -> "3분기보고서"
            else -> "배당 기준"
        }

    companion object {
        private const val ANNUAL_REPORT_CODE = "11011"
    }
}
