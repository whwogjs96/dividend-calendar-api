package com.niaka.dividend_calendar_api.quote.domain

enum class CurrentPriceSource {
    LIVE,
    STALE_CACHE,
    UNAVAILABLE,
}
