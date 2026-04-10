package com.niaka.dividend_calendar_api.stock.infrastructure.web

import com.niaka.dividend_calendar_api.stock.application.port.`in`.SearchStocksUseCase
import com.niaka.dividend_calendar_api.stock.infrastructure.web.dto.StockSearchResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/debug/stocks")
class StockSearchController(
    private val searchStocksUseCase: SearchStocksUseCase,
) {

    @GetMapping("/search")
    fun search(
        @RequestParam query: String,
        @RequestParam(defaultValue = "20") limit: Int,
    ): StockSearchResponse =
        searchStocksUseCase.search(
            query = query,
            limit = limit,
        )
}
