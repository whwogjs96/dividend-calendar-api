package com.niaka.dividend_calendar_api.dividend.domain

import java.math.BigDecimal
import java.time.OffsetDateTime

data class DividendSnapshot(
    val stockCode: String,
    val companyName: String,
    val shareType: ShareType,
    val dividendType: DividendType,
    val reprtCode: String,
    val baseYear: Int,
    val lastYearDps: BigDecimal,
    val avg3yDps: BigDecimal,
    val year1Dps: BigDecimal,
    val year2Dps: BigDecimal,
    val year3Dps: BigDecimal,
    val sourceRceptNo: String,
    val lastSyncedAt: OffsetDateTime,
)
