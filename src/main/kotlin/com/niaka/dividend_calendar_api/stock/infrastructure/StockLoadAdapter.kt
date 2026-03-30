package com.niaka.dividend_calendar_api.stock.infrastructure

import com.niaka.dividend_calendar_api.stock.application.port.out.LoadStocksPort
import com.niaka.dividend_calendar_api.stock.domain.StockCompany
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component

@Component
class StockLoadAdapter(
    private val stockCompanyRepository: StockCompanyRepository,
) : LoadStocksPort {

    override fun search(query: String, limit: Int): List<StockCompany> =
        stockCompanyRepository.search(
            query = query.trim(),
            pageable = PageRequest.of(0, limit),
        ).map { entity ->
            StockCompany(
                corpCode = entity.corpCode,
                stockCode = entity.stockCode.orEmpty(),
                companyName = entity.corpName,
                corpCls = entity.corpCls.orEmpty(),
            )
        }
}
