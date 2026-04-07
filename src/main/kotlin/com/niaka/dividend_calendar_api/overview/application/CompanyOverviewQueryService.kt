package com.niaka.dividend_calendar_api.overview.application

import com.niaka.dividend_calendar_api.dividend.application.port.`in`.GetDividendSnapshotUseCase
import com.niaka.dividend_calendar_api.overview.dto.CompanyOverviewResponse
import com.niaka.dividend_calendar_api.quote.application.port.`in`.GetCurrentPriceUseCase
import org.springframework.stereotype.Service

@Service
class CompanyOverviewQueryService(
    private val getDividendSnapshotUseCase: GetDividendSnapshotUseCase,
    private val getCurrentPriceUseCase: GetCurrentPriceUseCase,
) : GetCompanyOverviewUseCase {

    override fun getByCorpCode(corpCode: String): CompanyOverviewResponse {
        val dividend = getDividendSnapshotUseCase.getByCorpCode(corpCode)
        val quote = getCurrentPriceUseCase.getByCorpCode(corpCode)

        return CompanyOverviewResponse(
            corpCode = corpCode.trim(),
            stockCode = dividend.stockCode,
            companyName = dividend.companyName,
            currentPrice = quote.currentPrice,
            priceAsOf = quote.asOf,
            priceCached = quote.cached,
            priceSource = quote.source.name,
            shareType = dividend.shareType,
            dividendType = dividend.dividendType,
            reprtCode = dividend.reprtCode,
            baseYear = dividend.baseYear,
            lastYearDps = dividend.lastYearDps,
            avg3yDps = dividend.avg3yDps,
            year1Dps = dividend.year1Dps,
            year2Dps = dividend.year2Dps,
            year3Dps = dividend.year3Dps,
            sourceRceptNo = dividend.sourceRceptNo,
            lastSyncedAt = dividend.lastSyncedAt,
        )
    }
}
