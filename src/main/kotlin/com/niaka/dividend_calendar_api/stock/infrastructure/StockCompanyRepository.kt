package com.niaka.dividend_calendar_api.stock.infrastructure

import com.niaka.dividend_calendar_api.stock.domain.StockCompanyEntity
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface StockCompanyRepository : JpaRepository<StockCompanyEntity, Long> {
    fun findByCorpCode(corpCode: String): StockCompanyEntity?

    fun deleteByIsListedFalse(): Long

    fun findAllByIsActiveTrueAndIsListedTrueOrderByIdAsc(): List<StockCompanyEntity>

    fun findAllByIsActiveTrueAndIsListedTrueOrderByIdAsc(pageable: Pageable): List<StockCompanyEntity>

    @Query(
        """
        select s
        from StockCompanyEntity s
        where s.isActive = true
          and s.isListed = true
          and (
            lower(s.corpName) like lower(concat('%', :query, '%'))
            or s.stockCode like concat('%', :query, '%')
          )
        order by
          case
            when s.stockCode = :query then 0
            when lower(s.corpName) = lower(:query) then 1
            when lower(s.corpName) like lower(concat(:query, '%')) then 2
            else 3
          end,
          s.corpName asc
        """,
    )
    fun search(
        @Param("query") query: String,
        pageable: Pageable,
    ): List<StockCompanyEntity>
}
