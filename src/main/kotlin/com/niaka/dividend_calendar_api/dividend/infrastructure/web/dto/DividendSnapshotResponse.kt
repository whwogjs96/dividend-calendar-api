package com.niaka.dividend_calendar_api.dividend.infrastructure.web.dto

import java.math.BigDecimal
import java.time.OffsetDateTime

data class DividendSnapshotResponse(
    val stockCode: String,
    val companyName: String,
    val shareType: String,
    val dividendType: String,
    val reprtCode: String,
    val baseYear: Int,
    val basisLabel: String,
    val lastYearDps: BigDecimal,
    val avg3yDps: BigDecimal,
    val year1Dps: BigDecimal,
    val year2Dps: BigDecimal,
    val year3Dps: BigDecimal,
    val sourceRceptNo: String,
    val lastSyncedAt: OffsetDateTime,
)
