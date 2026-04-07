package com.niaka.dividend_calendar_api.quote.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "market-quote")
data class MarketQuoteProperties(
    val provider: String = "fallback",
    val baseUrl: String = "https://openapi.koreainvestment.com:9443",
    val appKey: String = "",
    val appSecret: String = "",
    val connectTimeoutMillis: Int = 3000,
    val readTimeoutMillis: Int = 5000,
    val marketOpenCacheSeconds: Long = 300,
    val marketClosedCacheSeconds: Long = 43200,
)
