package com.niaka.dividend_calendar_api.overview.application

import com.niaka.dividend_calendar_api.overview.dto.CompanyOverviewResponse

interface GetCompanyOverviewUseCase {
    fun getByCorpCode(corpCode: String): CompanyOverviewResponse
}
