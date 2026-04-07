package com.niaka.dividend_calendar_api.overview.controller

import com.niaka.dividend_calendar_api.overview.application.GetCompanyOverviewUseCase
import com.niaka.dividend_calendar_api.overview.dto.CompanyOverviewResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/companies")
class CompanyOverviewController(
    private val getCompanyOverviewUseCase: GetCompanyOverviewUseCase,
) {

    @GetMapping("/{corpCode}/overview")
    fun getCompanyOverview(
        @PathVariable corpCode: String,
    ): CompanyOverviewResponse =
        getCompanyOverviewUseCase.getByCorpCode(corpCode)
}
