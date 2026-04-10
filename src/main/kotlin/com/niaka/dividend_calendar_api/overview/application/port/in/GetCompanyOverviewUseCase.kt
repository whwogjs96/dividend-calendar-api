package com.niaka.dividend_calendar_api.overview.application

import com.niaka.dividend_calendar_api.overview.infrastructure.web.dto.CompanyOverviewResponse

interface GetCompanyOverviewUseCase {
    fun getByCorpCode(corpCode: String): CompanyOverviewResponse
}
