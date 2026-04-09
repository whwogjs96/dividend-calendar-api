package com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure

import com.niaka.dividend_calendar_api.dividend.domain.DividendType
import com.niaka.dividend_calendar_api.dividend.domain.ShareType
import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface DividendSnapshotJpaRepository : JpaRepository<DividendSnapshotEntity, Long> {
    @Query(
        """
        select s
        from DividendSnapshotEntity s
        where s.corpCode = :corpCode
        order by
            case
                when s.shareType = :commonShareType then 0
                when s.shareType = :preferredShareType then 1
                else 2
            end,
            s.baseYear desc,
            case
                when s.dividendType = :finalDividendType then 0
                when s.dividendType = :halfYearDividendType then 1
                when s.dividendType = :quarterDividendType then 2
                else 3
            end,
            s.lastSyncedAt desc
        """,
    )
    fun findPreferredOverviewSnapshotByCorpCode(
        @Param("corpCode") corpCode: String,
        @Param("commonShareType") commonShareType: ShareType,
        @Param("preferredShareType") preferredShareType: ShareType,
        @Param("finalDividendType") finalDividendType: DividendType,
        @Param("halfYearDividendType") halfYearDividendType: DividendType,
        @Param("quarterDividendType") quarterDividendType: DividendType,
    ): List<DividendSnapshotEntity>

    fun findByCorpCodeAndBaseYearAndReportCodeAndShareTypeAndDividendType(
        corpCode: String,
        baseYear: Int,
        reportCode: String,
        shareType: ShareType,
        dividendType: DividendType,
    ): DividendSnapshotEntity?

    fun existsByCorpCodeAndBaseYearAndDividendType(
        corpCode: String,
        baseYear: Int,
        dividendType: DividendType,
    ): Boolean

    @Query(
        """
        select s
        from DividendSnapshotEntity s
        where s.stockCode is null or s.stockCode = ''
        """,
    )
    fun findAllWithMissingStockCode(): List<DividendSnapshotEntity>
}
