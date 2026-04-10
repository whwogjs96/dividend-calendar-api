package com.niaka.dividend_calendar_api.db.infrastructure.web.dto

data class DatabasePingResponse(
    val status: String,
    val productName: String,
    val productVersion: String,
    val url: String,
    val currentTimestamp: String,
)
