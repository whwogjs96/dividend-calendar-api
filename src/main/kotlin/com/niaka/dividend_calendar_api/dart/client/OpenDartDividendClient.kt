package com.niaka.dividend_calendar_api.dart.client

import com.niaka.dividend_calendar_api.dart.client.dto.OpenDartDividendItemResponse

interface OpenDartDividendClient {
    fun getDividendItems(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ): List<OpenDartDividendItemResponse>
}
