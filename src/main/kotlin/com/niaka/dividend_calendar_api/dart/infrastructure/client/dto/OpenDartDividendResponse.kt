package com.niaka.dividend_calendar_api.dart.infrastructure.client.dto

data class OpenDartDividendResponse(
    val status: String? = null,
    val message: String? = null,
    val list: List<OpenDartDividendItemResponse> = emptyList(),
)
