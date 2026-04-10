package com.niaka.dividend_calendar_api.dividend.infrastructure.web

import com.niaka.dividend_calendar_api.dividend.application.port.`in`.GetDividendSnapshotUseCase
import com.niaka.dividend_calendar_api.dividend.infrastructure.web.dto.DividendSnapshotResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/companies")
class DividendQueryController(
    private val getDividendSnapshotUseCase: GetDividendSnapshotUseCase,
) {

    @GetMapping("/{corpCode}/dividend")
    fun getDividendSnapshot(
        @PathVariable corpCode: String,
    ): DividendSnapshotResponse =
        getDividendSnapshotUseCase.getByCorpCode(corpCode)
}
