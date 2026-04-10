package com.niaka.dividend_calendar_api.overview.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dividend.application.DividendAnnualReportRefreshService
import com.niaka.dividend_calendar_api.dividend.application.port.out.LoadDividendSnapshotPort
import com.niaka.dividend_calendar_api.dividend.domain.DividendSnapshot
import com.niaka.dividend_calendar_api.overview.infrastructure.web.dto.CompanyOverviewResponse
import com.niaka.dividend_calendar_api.quote.application.port.`in`.GetCurrentPriceUseCase
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.springframework.stereotype.Service
import java.time.Year

@Service
class CompanyOverviewQueryService(
    private val loadDividendSnapshotPort: LoadDividendSnapshotPort,
    private val getCurrentPriceUseCase: GetCurrentPriceUseCase,
    private val stockCompanyRepository: StockCompanyRepository,
    private val dividendAnnualReportRefreshService: DividendAnnualReportRefreshService,
) : GetCompanyOverviewUseCase {

    override fun getByCorpCode(corpCode: String): CompanyOverviewResponse {
        val normalizedCorpCode = corpCode.trim()
        val stockCompany = stockCompanyRepository.findByCorpCode(normalizedCorpCode)
            ?: throw ApiException(
                ErrorCode.STOCK_NOT_FOUND,
                "회사를 찾을 수 없습니다.",
            )
        var dividend = loadDividendSnapshotPort.loadByCorpCode(normalizedCorpCode)
        if (shouldRefreshAnnualSnapshot(dividend)) {
            dividendAnnualReportRefreshService.refreshForCorpCode(normalizedCorpCode)
            dividend = loadDividendSnapshotPort.loadByCorpCode(normalizedCorpCode)
        }
        val quote = getCurrentPriceUseCase.getByCorpCode(normalizedCorpCode)

        return CompanyOverviewResponse(
            corpCode = normalizedCorpCode,
            stockCode = dividend?.stockCode ?: stockCompany.stockCode.orEmpty(),
            companyName = dividend?.companyName ?: stockCompany.corpName,
            currentPrice = quote.currentPrice,
            priceAsOf = quote.asOf,
            priceCached = quote.cached,
            priceSource = quote.source.name,
            dividendAvailable = dividend != null,
            shareType = dividend?.shareType?.name,
            dividendType = dividend?.dividendType?.name,
            reprtCode = dividend?.reprtCode,
            baseYear = dividend?.baseYear,
            basisLabel = dividend?.let { "${it.baseYear} ${reportLabel(it.reprtCode)} 기준" },
            lastYearDps = dividend?.lastYearDps,
            avg3yDps = dividend?.avg3yDps,
            year1Dps = dividend?.year1Dps,
            year2Dps = dividend?.year2Dps,
            year3Dps = dividend?.year3Dps,
            sourceRceptNo = dividend?.sourceRceptNo,
            lastSyncedAt = dividend?.lastSyncedAt,
        )
    }

    private fun shouldRefreshAnnualSnapshot(
        dividend: DividendSnapshot?,
    ): Boolean {
        if (dividend == null) {
            return true
        }

        if (!dividendAnnualReportRefreshService.isAnnualReportSeason()) {
            return false
        }

        val previousYear = Year.now().value - 1
        return dividend.baseYear < previousYear || dividend.reprtCode != ANNUAL_REPORT_CODE
    }

    private fun reportLabel(reportCode: String?): String =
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
