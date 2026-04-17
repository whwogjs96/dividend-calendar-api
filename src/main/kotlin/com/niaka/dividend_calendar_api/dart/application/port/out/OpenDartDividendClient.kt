package com.niaka.dividend_calendar_api.dart.application.port.out

import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartDividendItemResponse

interface OpenDartDividendClient {
    fun getDividendItems(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ): List<OpenDartDividendItemResponse>
}
