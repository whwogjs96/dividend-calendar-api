package com.niaka.dividend_calendar_api.quote.application.port.`in`

import com.niaka.dividend_calendar_api.quote.domain.CurrentPriceQuote

interface GetCurrentPriceUseCase {
    fun getByCorpCode(corpCode: String): CurrentPriceQuote
}
