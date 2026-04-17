package com.niaka.dividend_calendar_api.dividend.application.port.out

import com.niaka.dividend_calendar_api.dividend.domain.DividendSnapshot

interface LoadDividendSnapshotPort {
    fun loadByCorpCode(corpCode: String): DividendSnapshot?
}
