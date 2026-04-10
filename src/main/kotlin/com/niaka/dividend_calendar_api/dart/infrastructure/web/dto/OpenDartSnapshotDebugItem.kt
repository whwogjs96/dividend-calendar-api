package com.niaka.dividend_calendar_api.dart.infrastructure.web.dto

import java.math.BigDecimal
import java.time.OffsetDateTime

data class OpenDartSnapshotDebugItem(
    val corpCode: String,
    val companyName: String,
    val shareType: String,
    val dividendType: String,
    val reportCode: String,
    val baseYear: Int,
    val lastYearDps: BigDecimal,
    val avg3yDps: BigDecimal,
    val year1Dps: BigDecimal,
    val year2Dps: BigDecimal,
    val year3Dps: BigDecimal,
    val sourceReceiptNumber: String,
    val sourceCategory: String,
    val lastSyncedAt: OffsetDateTime,
)
