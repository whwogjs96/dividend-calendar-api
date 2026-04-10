package com.niaka.dividend_calendar_api.stock.application.port.`in`

import com.niaka.dividend_calendar_api.stock.infrastructure.web.dto.StockSearchResponse

interface SearchStocksUseCase {
    fun search(query: String, limit: Int = 20): StockSearchResponse
}
