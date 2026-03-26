package com.niaka.dividend_calendar_api.dividend.application.port.`in`

import com.niaka.dividend_calendar_api.dividend.dto.DividendSnapshotResponse

interface GetDividendSnapshotUseCase {
    fun getByStockCode(stockCode: String): DividendSnapshotResponse
}
