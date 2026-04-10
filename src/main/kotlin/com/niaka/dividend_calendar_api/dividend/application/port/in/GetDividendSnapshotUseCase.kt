package com.niaka.dividend_calendar_api.dividend.application.port.`in`

import com.niaka.dividend_calendar_api.dividend.infrastructure.web.dto.DividendSnapshotResponse

interface GetDividendSnapshotUseCase {
    fun getByCorpCode(corpCode: String): DividendSnapshotResponse
}
