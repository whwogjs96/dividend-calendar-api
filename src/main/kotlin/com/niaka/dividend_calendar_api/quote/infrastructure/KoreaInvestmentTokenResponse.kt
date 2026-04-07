package com.niaka.dividend_calendar_api.quote.infrastructure

import com.fasterxml.jackson.annotation.JsonProperty

data class KoreaInvestmentTokenResponse(
    @JsonProperty("access_token")
    val accessToken: String? = null,
    @JsonProperty("expires_in")
    val expiresIn: Long? = null,
)
