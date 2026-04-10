package com.niaka.dividend_calendar_api.quote.infrastructure.client.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class KoreaInvestmentCurrentPriceResponse(
    @JsonProperty("output")
    val output: KoreaInvestmentCurrentPriceOutput? = null,
)

data class KoreaInvestmentCurrentPriceOutput(
    @JsonProperty("stck_prpr")
    val stockCurrentPrice: String? = null,
)
