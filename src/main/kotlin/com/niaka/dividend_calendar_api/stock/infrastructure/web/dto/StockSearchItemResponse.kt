package com.niaka.dividend_calendar_api.stock.infrastructure.web.dto

data class StockSearchItemResponse(
    val corpCode: String,
    val stockCode: String,
    val companyName: String,
    val corpCls: String,
)
