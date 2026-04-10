package com.niaka.dividend_calendar_api.dart.application

import com.niaka.dividend_calendar_api.dart.application.port.out.OpenDartDividendClient
import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartDividendItemResponse
import org.springframework.stereotype.Service

@Service
class OpenDartDividendFacade(
    private val openDartDividendClient: OpenDartDividendClient,
) {
    fun fetchDividendItems(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ): List<OpenDartDividendItemResponse> =
        openDartDividendClient.getDividendItems(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
        )
}
