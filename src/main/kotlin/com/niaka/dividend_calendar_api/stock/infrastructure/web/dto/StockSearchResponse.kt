package com.niaka.dividend_calendar_api.stock.infrastructure.web.dto

data class StockSearchResponse(
    val items: List<StockSearchItemResponse>,
    val count: Int,
)
