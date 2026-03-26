package com.niaka.dividend_calendar_api.stock.domain

data class StockCompany(
    val corpCode: String,
    val stockCode: String,
    val companyName: String,
    val corpCls: String,
)
