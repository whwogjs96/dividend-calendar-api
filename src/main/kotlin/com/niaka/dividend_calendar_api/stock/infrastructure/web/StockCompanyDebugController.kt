package com.niaka.dividend_calendar_api.stock.infrastructure.web

import com.niaka.dividend_calendar_api.stock.application.StockCompanySyncResult
import com.niaka.dividend_calendar_api.stock.application.StockCompanySyncService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/debug/stocks")
class StockCompanyDebugController(
    private val stockCompanySyncService: StockCompanySyncService,
) {

    @GetMapping("/sync")
    fun sync(
        @RequestParam(required = false) limit: Int?,
        @RequestParam(required = false) query: String?,
    ): StockCompanySyncResult =
        stockCompanySyncService.sync(
            limit = limit,
            query = query,
        )
}
