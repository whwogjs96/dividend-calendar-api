package com.niaka.dividend_calendar_api.dividend.raw.infrastructure

import com.niaka.dividend_calendar_api.dividend.raw.domain.DividendRawRecordEntity
import org.springframework.data.jpa.repository.JpaRepository

interface DividendRawRecordRepository : JpaRepository<DividendRawRecordEntity, Long> {
    fun existsByReceiptNumberAndStockKindAndCategory(
        receiptNumber: String,
        stockKind: String,
        category: String,
    ): Boolean

    fun findByCorpCodeAndBusinessYearAndReportCodeOrderByFetchedAtDescIdDesc(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ): List<DividendRawRecordEntity>
}
