package com.niaka.dividend_calendar_api.dart.controller

import com.niaka.dividend_calendar_api.dart.dto.OpenDartDividendDebugResponse
import com.niaka.dividend_calendar_api.dart.service.OpenDartDividendFacade
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/debug/open-dart")
class OpenDartDebugController(
    private val openDartDividendFacade: OpenDartDividendFacade,
) {

    @GetMapping("/dividends")
    fun getDividends(
        @RequestParam corpCode: String,
        @RequestParam businessYear: Int,
        @RequestParam(defaultValue = "11011") reportCode: String,
    ): OpenDartDividendDebugResponse {
        val items = openDartDividendFacade.fetchDividendItems(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
        )

        return OpenDartDividendDebugResponse(
            corpCode = corpCode,
            businessYear = businessYear,
            reportCode = reportCode,
            count = items.size,
            items = items,
        )
    }
}
