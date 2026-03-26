package com.niaka.dividend_calendar_api.dart.dto

import com.niaka.dividend_calendar_api.dart.client.dto.OpenDartDividendItemResponse

data class OpenDartDividendDebugResponse(
    val corpCode: String,
    val businessYear: Int,
    val reportCode: String,
    val count: Int,
    val items: List<OpenDartDividendItemResponse>,
)
