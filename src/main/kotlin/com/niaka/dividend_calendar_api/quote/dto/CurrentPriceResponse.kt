package com.niaka.dividend_calendar_api.quote.dto

import java.math.BigDecimal
import java.time.OffsetDateTime

data class CurrentPriceResponse(
    val stockCode: String,
    val currentPrice: BigDecimal?,
    val priceAsOf: OffsetDateTime,
    val priceCached: Boolean,
    val priceSource: String,
)
