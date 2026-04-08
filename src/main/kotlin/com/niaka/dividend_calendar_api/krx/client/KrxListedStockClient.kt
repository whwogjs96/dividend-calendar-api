package com.niaka.dividend_calendar_api.krx.client

import tools.jackson.databind.JsonNode

interface KrxListedStockClient {
    fun fetchPage(
        baseDate: String,
        pageNo: Int,
    ): JsonNode
}
