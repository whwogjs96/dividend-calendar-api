package com.niaka.dividend_calendar_api.quote.domain

import java.math.BigDecimal
import java.time.OffsetDateTime

data class CurrentPriceQuote(
    val stockCode: String,
    val currentPrice: BigDecimal?,
    val asOf: OffsetDateTime,
    val cached: Boolean,
    val source: CurrentPriceSource,
)
