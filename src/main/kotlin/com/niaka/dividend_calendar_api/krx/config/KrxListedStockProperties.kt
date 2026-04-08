package com.niaka.dividend_calendar_api.krx.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "krx-listed")
data class KrxListedStockProperties(
    val baseUrl: String = "https://apis.data.go.kr/1160100/service/GetKrxListedInfoService",
    val serviceKey: String = "",
    val resultType: String = "json",
    val pageSize: Int = 1000,
    val connectTimeoutMillis: Int = 10000,
    val readTimeoutMillis: Int = 10000,
    val maxLookbackDays: Int = 7,
)
