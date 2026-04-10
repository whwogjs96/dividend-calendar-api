package com.niaka.dividend_calendar_api.stock.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.stock.application.port.`in`.SearchStocksUseCase
import com.niaka.dividend_calendar_api.stock.application.port.out.LoadStocksPort
import com.niaka.dividend_calendar_api.stock.infrastructure.web.dto.StockSearchItemResponse
import com.niaka.dividend_calendar_api.stock.infrastructure.web.dto.StockSearchResponse
import org.springframework.stereotype.Service

@Service
class StockSearchService(
    private val loadStocksPort: LoadStocksPort,
) : SearchStocksUseCase {

    override fun search(query: String, limit: Int): StockSearchResponse {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isBlank()) {
            throw ApiException(ErrorCode.INVALID_INPUT, "query는 비어 있을 수 없습니다.")
        }

        if (limit <= 0) {
            throw ApiException(ErrorCode.INVALID_INPUT, "limit는 1 이상이어야 합니다.")
        }

        val items = loadStocksPort.search(normalizedQuery, limit)
            .map { stock ->
                StockSearchItemResponse(
                    corpCode = stock.corpCode,
                    stockCode = stock.stockCode,
                    companyName = stock.companyName,
                    corpCls = stock.corpCls,
                )
            }

        return StockSearchResponse(
            items = items,
            count = items.size,
        )
    }
}
