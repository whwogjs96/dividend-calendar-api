package com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure

import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotEntity
import org.springframework.data.jpa.repository.JpaRepository

interface DividendSnapshotJpaRepository : JpaRepository<DividendSnapshotEntity, Long> {
    fun findByStockCode(stockCode: String): DividendSnapshotEntity?

    fun findByCorpCodeAndBaseYearAndReportCodeAndShareTypeAndDividendType(
        corpCode: String,
        baseYear: Int,
        reportCode: String,
        shareType: String,
        dividendType: String,
    ): DividendSnapshotEntity?
}
