package com.niaka.dividend_calendar_api.dart.client.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class OpenDartDividendItemResponse(
    @JsonProperty("rcept_no")
    val receiptNumber: String,
    @JsonProperty("corp_cls")
    val corporationClass: String,
    @JsonProperty("corp_code")
    val corporationCode: String,
    @JsonProperty("corp_name")
    val corporationName: String,
    @JsonProperty("se")
    val category: String,
    @JsonProperty("stock_knd")
    val stockKind: String,
    @JsonProperty("thstrm")
    val currentTerm: String,
    @JsonProperty("frmtrm")
    val previousTerm: String,
    @JsonProperty("lwfr")
    val twoYearsAgo: String,
    @JsonProperty("stlm_dt")
    val settlementDate: String,
)
