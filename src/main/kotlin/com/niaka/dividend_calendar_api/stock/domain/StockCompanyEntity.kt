package com.niaka.dividend_calendar_api.stock.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.OffsetDateTime

@Entity
@Table(
    name = "stock_company",
    indexes = [
        Index(name = "idx_stock_company_corp_name", columnList = "corp_name"),
        Index(name = "idx_stock_company_stock_code", columnList = "stock_code"),
        Index(name = "idx_stock_company_is_listed_active", columnList = "is_listed, is_active"),
    ],
    uniqueConstraints = [
        UniqueConstraint(name = "uk_stock_company_corp_code", columnNames = ["corp_code"]),
        UniqueConstraint(name = "uk_stock_company_stock_code", columnNames = ["stock_code"]),
    ],
)
class StockCompanyEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    @Column(name = "corp_code", nullable = false, length = 8)
    val corpCode: String,
    @Column(name = "stock_code", length = 6)
    val stockCode: String? = null,
    @Column(name = "corp_name", nullable = false, length = 255)
    val corpName: String,
    @Column(name = "corp_cls", length = 8)
    val corpCls: String? = null,
    @Column(name = "modify_date", length = 8)
    val modifyDate: String? = null,
    @Column(name = "is_listed", nullable = false)
    val isListed: Boolean = false,
    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,
    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: OffsetDateTime = OffsetDateTime.now(),
)
