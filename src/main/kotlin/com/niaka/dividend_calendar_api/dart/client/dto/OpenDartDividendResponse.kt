package com.niaka.dividend_calendar_api.dart.client.dto

data class OpenDartDividendResponse(
    val status: String,
    val message: String,
    val list: List<OpenDartDividendItemResponse> = emptyList(),
)
