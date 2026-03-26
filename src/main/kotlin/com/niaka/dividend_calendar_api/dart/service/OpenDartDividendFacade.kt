package com.niaka.dividend_calendar_api.dart.service

import com.niaka.dividend_calendar_api.dart.client.OpenDartDividendClient
import com.niaka.dividend_calendar_api.dart.client.dto.OpenDartDividendItemResponse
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
