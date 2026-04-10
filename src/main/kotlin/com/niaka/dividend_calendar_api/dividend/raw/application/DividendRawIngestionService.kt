package com.niaka.dividend_calendar_api.dividend.raw.application

import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartDividendItemResponse
import com.niaka.dividend_calendar_api.dividend.raw.domain.DividendRawRecordEntity
import com.niaka.dividend_calendar_api.dividend.raw.domain.DividendRawSaveResult
import com.niaka.dividend_calendar_api.dividend.raw.infrastructure.DividendRawRecordRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.time.OffsetDateTime

@Service
class DividendRawIngestionService(
    private val dividendRawRecordRepository: DividendRawRecordRepository,
    private val objectMapper: ObjectMapper,
) {

    @Transactional
    fun saveAll(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
        items: List<OpenDartDividendItemResponse>,
    ): DividendRawSaveResult {
        var savedCount = 0
        var skippedCount = 0

        items.forEach { item ->
            val entity = item.toEntity(
                corpCode = corpCode,
                businessYear = businessYear,
                reportCode = reportCode,
                rawPayload = objectMapper.writeValueAsString(item),
            )

            val exists = dividendRawRecordRepository.existsByReceiptNumberAndStockKindAndCategory(
                receiptNumber = entity.receiptNumber,
                stockKind = entity.stockKind,
                category = entity.category,
            )

            if (exists) {
                skippedCount += 1
            } else {
                dividendRawRecordRepository.save(entity)
                savedCount += 1
            }
        }

        return DividendRawSaveResult(
            savedCount = savedCount,
            skippedCount = skippedCount,
        )
    }

    private fun OpenDartDividendItemResponse.toEntity(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
        rawPayload: String,
    ): DividendRawRecordEntity =
        DividendRawRecordEntity(
            corpCode = normalizeOrFallback(corporationCode, corpCode),
            businessYear = businessYear,
            reportCode = reportCode,
            receiptNumber = normalize(receiptNumber),
            corporationClass = normalize(corporationClass),
            corporationName = normalize(corporationName),
            stockKind = normalize(stockKind),
            category = normalize(category),
            currentTerm = normalize(currentTerm),
            previousTerm = normalize(previousTerm),
            twoYearsAgo = normalize(twoYearsAgo),
            settlementDate = normalize(settlementDate),
            rawPayload = rawPayload,
            fetchedAt = OffsetDateTime.now(),
        )

    private fun normalize(value: String?): String = value?.trim().orEmpty()

    private fun normalizeOrFallback(value: String?, fallback: String): String =
        value?.trim().takeUnless { it.isNullOrEmpty() } ?: fallback.trim()
}
