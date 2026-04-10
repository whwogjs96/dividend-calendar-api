package com.niaka.dividend_calendar_api.overview.infrastructure.web.dto

import java.math.BigDecimal
import java.time.OffsetDateTime

data class CompanyOverviewResponse(
    val corpCode: String,
    val stockCode: String,
    val companyName: String,
    val currentPrice: BigDecimal?,
    val priceAsOf: OffsetDateTime,
    val priceCached: Boolean,
    val priceSource: String,
    val dividendAvailable: Boolean,
    val shareType: String?,
    val dividendType: String?,
    val reprtCode: String?,
    val baseYear: Int?,
    val basisLabel: String?,
    val lastYearDps: BigDecimal?,
    val avg3yDps: BigDecimal?,
    val year1Dps: BigDecimal?,
    val year2Dps: BigDecimal?,
    val year3Dps: BigDecimal?,
    val sourceRceptNo: String?,
    val lastSyncedAt: OffsetDateTime?,
)
