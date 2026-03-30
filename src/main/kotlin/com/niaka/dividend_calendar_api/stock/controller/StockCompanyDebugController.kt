package com.niaka.dividend_calendar_api.stock.controller

import com.niaka.dividend_calendar_api.stock.application.StockCompanySyncResult
import com.niaka.dividend_calendar_api.stock.application.StockCompanySyncService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/debug/stocks")
class StockCompanyDebugController(
    private val stockCompanySyncService: StockCompanySyncService,
) {

    @GetMapping("/sync")
    fun sync(): StockCompanySyncResult =
        stockCompanySyncService.sync()
}
