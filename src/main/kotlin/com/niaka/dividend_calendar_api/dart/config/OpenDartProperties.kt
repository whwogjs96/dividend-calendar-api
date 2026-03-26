package com.niaka.dividend_calendar_api.dart.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "open-dart")
data class OpenDartProperties(
    val baseUrl: String = "https://opendart.fss.or.kr",
    val apiKey: String = "",
    val connectTimeoutMillis: Int = 3000,
    val readTimeoutMillis: Int = 5000,
)
