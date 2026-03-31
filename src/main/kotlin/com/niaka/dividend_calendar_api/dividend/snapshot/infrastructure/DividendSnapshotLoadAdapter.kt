package com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure

import com.niaka.dividend_calendar_api.dividend.application.port.out.LoadDividendSnapshotPort
import com.niaka.dividend_calendar_api.dividend.domain.DividendSnapshot
import org.springframework.stereotype.Component

@Component
class DividendSnapshotLoadAdapter(
    private val dividendSnapshotJpaRepository: DividendSnapshotJpaRepository,
) : LoadDividendSnapshotPort {

    override fun loadByCorpCode(corpCode: String): DividendSnapshot? {
        val entity = dividendSnapshotJpaRepository.findTopByCorpCodeOrderByLastSyncedAtDesc(corpCode) ?: return null

        return DividendSnapshot(
            stockCode = entity.stockCode.orEmpty(),
            companyName = entity.companyName,
            shareType = entity.shareType,
            dividendType = entity.dividendType,
            reprtCode = entity.reportCode,
            baseYear = entity.baseYear,
            lastYearDps = entity.lastYearDps,
            avg3yDps = entity.avg3yDps,
            year1Dps = entity.year1Dps,
            year2Dps = entity.year2Dps,
            year3Dps = entity.year3Dps,
            sourceRceptNo = entity.sourceReceiptNumber,
            lastSyncedAt = entity.lastSyncedAt,
        )
    }
}
