package com.niaka.dividend_calendar_api.stock.application.port.out

import com.niaka.dividend_calendar_api.stock.domain.StockCompany

interface LoadStocksPort {
    fun search(query: String, limit: Int): List<StockCompany>
}
