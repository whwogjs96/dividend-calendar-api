package com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure

import com.niaka.dividend_calendar_api.dividend.domain.DividendType
import com.niaka.dividend_calendar_api.dividend.domain.ShareType
import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface DividendSnapshotJpaRepository : JpaRepository<DividendSnapshotEntity, Long> {
    fun findTopByCorpCodeOrderByLastSyncedAtDesc(corpCode: String): DividendSnapshotEntity?

    fun findByCorpCodeAndBaseYearAndReportCodeAndShareTypeAndDividendType(
        corpCode: String,
        baseYear: Int,
        reportCode: String,
        shareType: ShareType,
        dividendType: DividendType,
    ): DividendSnapshotEntity?

    @Query(
        """
        select s
        from DividendSnapshotEntity s
        where s.stockCode is null or s.stockCode = ''
        """,
    )
    fun findAllWithMissingStockCode(): List<DividendSnapshotEntity>
}
