package com.niaka.dividend_calendar_api.krx.infrastructure.client.dto

data class KrxListedStockItem(
    val baseDate: String,
    val stockCode: String,
    val itemName: String,
    val corporationName: String,
    val marketCategory: String?,
    val isinCode: String?,
    val corporationRegistrationNumber: String?,
)

data class KrxListedStockPage(
    val totalCount: Int,
    val items: List<KrxListedStockItem>,
)
