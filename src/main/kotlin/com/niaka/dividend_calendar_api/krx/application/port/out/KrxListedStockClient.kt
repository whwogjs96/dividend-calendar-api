package com.niaka.dividend_calendar_api.krx.application.port.out

import tools.jackson.databind.JsonNode

interface KrxListedStockClient {
    fun fetchPage(
        baseDate: String,
        pageNo: Int,
    ): JsonNode
}
