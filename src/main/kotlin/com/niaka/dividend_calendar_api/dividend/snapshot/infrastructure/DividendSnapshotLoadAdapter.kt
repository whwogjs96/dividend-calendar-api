package com.niaka.dividend_calendar_api.dividend.snapshot.infrastructure

import com.niaka.dividend_calendar_api.dividend.application.port.out.LoadDividendSnapshotPort
import com.niaka.dividend_calendar_api.dividend.domain.DividendType
import com.niaka.dividend_calendar_api.dividend.domain.DividendSnapshot
import com.niaka.dividend_calendar_api.dividend.domain.ShareType
import com.niaka.dividend_calendar_api.dividend.snapshot.domain.DividendSnapshotEntity
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.Year

@Component
class DividendSnapshotLoadAdapter(
    private val dividendSnapshotJpaRepository: DividendSnapshotJpaRepository,
) : LoadDividendSnapshotPort {

    override fun loadByCorpCode(corpCode: String): DividendSnapshot? {
        val entities = dividendSnapshotJpaRepository
            .findPreferredOverviewSnapshotByCorpCode(
                corpCode = corpCode,
                commonShareType = ShareType.COMMON,
                preferredShareType = ShareType.PREFERRED,
                finalDividendType = DividendType.FINAL,
                halfYearDividendType = DividendType.HALF_YEAR,
                quarterDividendType = DividendType.QUARTER,
            )
        val entity = selectOverviewSnapshot(entities)
            ?: return null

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

    private fun selectOverviewSnapshot(
        entities: List<DividendSnapshotEntity>,
    ): DividendSnapshotEntity? {
        val primary = entities.firstOrNull() ?: return null
        val previousYear = Year.now().value - 1
        val twoYearsAgo = previousYear - 1
        val preferredShareType = primary.shareType
        val sameShareType = entities.filter { it.shareType == preferredShareType }

        return sameShareType.firstOrNull { candidate ->
            candidate.baseYear == previousYear &&
                candidate.lastYearDps.compareTo(BigDecimal.ZERO) > 0
        }
            ?: sameShareType.firstOrNull { candidate ->
                candidate.baseYear == twoYearsAgo &&
                    candidate.lastYearDps.compareTo(BigDecimal.ZERO) > 0
            }
            ?: sameShareType.firstOrNull { it.baseYear == previousYear }
            ?: sameShareType.firstOrNull { it.baseYear == twoYearsAgo }
            ?: primary
    }
}
