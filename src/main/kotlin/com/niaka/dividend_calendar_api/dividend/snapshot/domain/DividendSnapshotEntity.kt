package com.niaka.dividend_calendar_api.dividend.snapshot.domain

import com.niaka.dividend_calendar_api.dividend.domain.DividendType
import com.niaka.dividend_calendar_api.dividend.domain.ShareType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(
    name = "dividend_snapshot",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_dividend_snapshot_corp_year_report_share_type_dividend_type",
            columnNames = ["corp_code", "base_year", "report_code", "share_type", "dividend_type"],
        ),
    ],
)
class DividendSnapshotEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "corp_code", nullable = false, length = 8)
    val corpCode: String,
    @Column(name = "stock_code", length = 16)
    val stockCode: String? = null,
    @Column(name = "company_name", nullable = false, length = 255)
    val companyName: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "share_type", nullable = false, length = 32)
    val shareType: ShareType,
    @Enumerated(EnumType.STRING)
    @Column(name = "dividend_type", nullable = false, length = 32)
    val dividendType: DividendType,
    @Column(name = "report_code", nullable = false, length = 5)
    val reportCode: String,
    @Column(name = "base_year", nullable = false)
    val baseYear: Int,
    @Column(name = "last_year_dps", nullable = false, precision = 19, scale = 4)
    val lastYearDps: BigDecimal,
    @Column(name = "avg3y_dps", nullable = false, precision = 19, scale = 4)
    val avg3yDps: BigDecimal,
    @Column(name = "year1_dps", nullable = false, precision = 19, scale = 4)
    val year1Dps: BigDecimal,
    @Column(name = "year2_dps", nullable = false, precision = 19, scale = 4)
    val year2Dps: BigDecimal,
    @Column(name = "year3_dps", nullable = false, precision = 19, scale = 4)
    val year3Dps: BigDecimal,
    @Column(name = "source_rcept_no", nullable = false, length = 32)
    val sourceReceiptNumber: String,
    @Column(name = "source_category", nullable = false, length = 255)
    val sourceCategory: String,
    @Column(name = "last_synced_at", nullable = false)
    val lastSyncedAt: OffsetDateTime,
)
