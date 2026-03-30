package com.niaka.dividend_calendar_api.dividend.raw.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Lob
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.OffsetDateTime

@Entity
@Table(
    name = "dividend_raw_record",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_dividend_raw_record_receipt_stock_category",
            columnNames = ["receipt_number", "stock_kind", "category"],
        ),
    ],
)
class DividendRawRecordEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "corp_code", nullable = false, length = 8)
    val corpCode: String,
    @Column(name = "business_year", nullable = false)
    val businessYear: Int,
    @Column(name = "report_code", nullable = false, length = 5)
    val reportCode: String,
    @Column(name = "receipt_number", nullable = false, length = 32)
    val receiptNumber: String,
    @Column(name = "corporation_class", nullable = false, length = 8)
    val corporationClass: String,
    @Column(name = "corporation_name", nullable = false, length = 255)
    val corporationName: String,
    @Column(name = "stock_kind", nullable = false, length = 255)
    val stockKind: String,
    @Column(name = "category", nullable = false, length = 255)
    val category: String,
    @Column(name = "current_term", nullable = false, columnDefinition = "text")
    val currentTerm: String,
    @Column(name = "previous_term", nullable = false, columnDefinition = "text")
    val previousTerm: String,
    @Column(name = "two_years_ago", nullable = false, columnDefinition = "text")
    val twoYearsAgo: String,
    @Column(name = "settlement_date", nullable = false, length = 64)
    val settlementDate: String,
    @Lob
    @Column(name = "raw_payload", nullable = false, columnDefinition = "text")
    val rawPayload: String,
    @Column(name = "fetched_at", nullable = false)
    val fetchedAt: OffsetDateTime,
)
