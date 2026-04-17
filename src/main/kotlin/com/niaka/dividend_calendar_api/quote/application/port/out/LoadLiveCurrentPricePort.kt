package com.niaka.dividend_calendar_api.quote.application.port.out

import java.math.BigDecimal

interface LoadLiveCurrentPricePort {
    fun loadByStockCode(stockCode: String): BigDecimal?
}
