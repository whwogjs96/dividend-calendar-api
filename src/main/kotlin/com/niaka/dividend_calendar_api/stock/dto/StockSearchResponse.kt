package com.niaka.dividend_calendar_api.stock.dto

data class StockSearchResponse(
    val items: List<StockSearchItemResponse>,
    val count: Int,
)
