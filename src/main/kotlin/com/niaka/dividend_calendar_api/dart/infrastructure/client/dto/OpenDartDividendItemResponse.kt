package com.niaka.dividend_calendar_api.dart.infrastructure.client.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class OpenDartDividendItemResponse(
    @JsonProperty("rcept_no")
    val receiptNumber: String? = null,
    @JsonProperty("corp_cls")
    val corporationClass: String? = null,
    @JsonProperty("corp_code")
    val corporationCode: String? = null,
    @JsonProperty("corp_name")
    val corporationName: String? = null,
    @JsonProperty("se")
    val category: String? = null,
    @JsonProperty("stock_knd")
    val stockKind: String? = null,
    @JsonProperty("thstrm")
    val currentTerm: String? = null,
    @JsonProperty("frmtrm")
    val previousTerm: String? = null,
    @JsonProperty("lwfr")
    val twoYearsAgo: String? = null,
    @JsonProperty("stlm_dt")
    val settlementDate: String? = null,
)
