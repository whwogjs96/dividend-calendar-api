package com.niaka.dividend_calendar_api.overview.application

import com.niaka.dividend_calendar_api.dividend.application.port.out.LoadDividendSnapshotPort
import com.niaka.dividend_calendar_api.overview.dto.CompanyOverviewResponse
import com.niaka.dividend_calendar_api.quote.application.port.`in`.GetCurrentPriceUseCase
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.springframework.stereotype.Service

@Service
class CompanyOverviewQueryService(
    private val loadDividendSnapshotPort: LoadDividendSnapshotPort,
    private val getCurrentPriceUseCase: GetCurrentPriceUseCase,
    private val stockCompanyRepository: StockCompanyRepository,
) : GetCompanyOverviewUseCase {

    override fun getByCorpCode(corpCode: String): CompanyOverviewResponse {
        val normalizedCorpCode = corpCode.trim()
        val stockCompany = stockCompanyRepository.findByCorpCode(normalizedCorpCode)
            ?: throw com.niaka.dividend_calendar_api.common.error.ApiException(
                com.niaka.dividend_calendar_api.common.error.ErrorCode.STOCK_NOT_FOUND,
                "회사를 찾을 수 없습니다.",
            )
        val dividend = loadDividendSnapshotPort.loadByCorpCode(normalizedCorpCode)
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
            lastYearDps = dividend?.lastYearDps,
            avg3yDps = dividend?.avg3yDps,
            year1Dps = dividend?.year1Dps,
            year2Dps = dividend?.year2Dps,
            year3Dps = dividend?.year3Dps,
            sourceRceptNo = dividend?.sourceRceptNo,
            lastSyncedAt = dividend?.lastSyncedAt,
        )
    }
}
