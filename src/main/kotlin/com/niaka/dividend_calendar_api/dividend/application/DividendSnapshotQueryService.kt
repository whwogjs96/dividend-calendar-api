package com.niaka.dividend_calendar_api.dividend.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dividend.application.port.`in`.GetDividendSnapshotUseCase
import com.niaka.dividend_calendar_api.dividend.application.port.out.LoadDividendSnapshotPort
import com.niaka.dividend_calendar_api.dividend.dto.DividendSnapshotResponse
import org.springframework.stereotype.Service

@Service
class DividendSnapshotQueryService(
    private val loadDividendSnapshotPort: LoadDividendSnapshotPort,
) : GetDividendSnapshotUseCase {

    override fun getByCorpCode(corpCode: String): DividendSnapshotResponse {
        val normalizedCorpCode = corpCode.trim()
        if (normalizedCorpCode.isBlank()) {
            throw ApiException(ErrorCode.INVALID_INPUT, "corpCode는 비어 있을 수 없습니다.")
        }

        val snapshot = loadDividendSnapshotPort.loadByCorpCode(normalizedCorpCode)
            ?: throw ApiException(ErrorCode.DIVIDEND_DATA_NOT_FOUND)

        return DividendSnapshotResponse(
            stockCode = snapshot.stockCode,
            companyName = snapshot.companyName,
            shareType = snapshot.shareType.name,
            dividendType = snapshot.dividendType.name,
            reprtCode = snapshot.reprtCode,
            baseYear = snapshot.baseYear,
            lastYearDps = snapshot.lastYearDps,
            avg3yDps = snapshot.avg3yDps,
            year1Dps = snapshot.year1Dps,
            year2Dps = snapshot.year2Dps,
            year3Dps = snapshot.year3Dps,
            sourceRceptNo = snapshot.sourceRceptNo,
            lastSyncedAt = snapshot.lastSyncedAt,
        )
    }
}
