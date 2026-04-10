package com.niaka.dividend_calendar_api.quote.infrastructure.web

import com.niaka.dividend_calendar_api.quote.application.port.`in`.GetCurrentPriceUseCase
import com.niaka.dividend_calendar_api.quote.infrastructure.web.dto.CurrentPriceResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/companies")
class CurrentPriceController(
    private val getCurrentPriceUseCase: GetCurrentPriceUseCase,
) {

    @GetMapping("/{corpCode}/quote")
    fun getCurrentPrice(
        @PathVariable corpCode: String,
    ): CurrentPriceResponse {
        val quote = getCurrentPriceUseCase.getByCorpCode(corpCode)
        return CurrentPriceResponse(
            stockCode = quote.stockCode,
            currentPrice = quote.currentPrice,
            priceAsOf = quote.asOf,
            priceCached = quote.cached,
            priceSource = quote.source.name,
        )
    }
}
