package com.niaka.dividend_calendar_api.quote.application

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.quote.application.port.`in`.GetCurrentPriceUseCase
import com.niaka.dividend_calendar_api.quote.application.port.out.LoadLiveCurrentPricePort
import com.niaka.dividend_calendar_api.quote.config.MarketQuoteProperties
import com.niaka.dividend_calendar_api.quote.domain.CurrentPriceQuote
import com.niaka.dividend_calendar_api.quote.domain.CurrentPriceSource
import com.niaka.dividend_calendar_api.stock.infrastructure.StockCompanyRepository
import org.springframework.stereotype.Service
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap

@Service
class CurrentPriceQueryService(
    private val stockCompanyRepository: StockCompanyRepository,
    private val loadLiveCurrentPricePort: LoadLiveCurrentPricePort,
    private val properties: MarketQuoteProperties,
) : GetCurrentPriceUseCase {

    private val zoneId = ZoneId.of("Asia/Seoul")
    private val cache = ConcurrentHashMap<String, CachedQuote>()

    override fun getByCorpCode(corpCode: String): CurrentPriceQuote {
        val normalizedCorpCode = corpCode.trim()
        if (normalizedCorpCode.isBlank()) {
            throw ApiException(ErrorCode.INVALID_INPUT, "corpCode는 비어 있을 수 없습니다.")
        }

        val stockCompany = stockCompanyRepository.findByCorpCode(normalizedCorpCode)
            ?: throw ApiException(ErrorCode.STOCK_NOT_FOUND, "회사를 찾을 수 없습니다.")

        val stockCode = stockCompany.stockCode?.trim().takeUnless { it.isNullOrEmpty() }
            ?: throw ApiException(ErrorCode.STOCK_NOT_FOUND, "상장 종목코드가 없는 회사입니다.")

        val now = OffsetDateTime.now(zoneId)
        val cached = cache[stockCode]
        if (cached != null && cached.expiresAt.isAfter(now)) {
            return cached.quote.copy(cached = true)
        }

        val livePrice = loadLiveCurrentPricePort.loadByStockCode(stockCode)

        val quote = if (livePrice != null && livePrice > java.math.BigDecimal.ZERO) {
            CurrentPriceQuote(
                stockCode = stockCode,
                currentPrice = livePrice,
                asOf = now,
                cached = false,
                source = CurrentPriceSource.LIVE,
            )
        } else {
            CurrentPriceQuote(
                stockCode = stockCode,
                currentPrice = null,
                asOf = now,
                cached = false,
                source = CurrentPriceSource.UNAVAILABLE,
            )
        }

        if (quote.source == CurrentPriceSource.LIVE) {
            cache[stockCode] = CachedQuote(
                quote = quote,
                expiresAt = calculateExpiry(now),
            )
            return quote
        }

        if (cached != null && cached.quote.currentPrice != null) {
            return cached.quote.copy(
                cached = true,
                source = CurrentPriceSource.STALE_CACHE,
            )
        }

        return quote
    }

    private fun calculateExpiry(now: OffsetDateTime): OffsetDateTime {
        val localDateTime = now.atZoneSameInstant(zoneId)
        val isTradingDay = localDateTime.dayOfWeek !in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
        val time = localDateTime.toLocalTime()

        if (isTradingDay && time >= LocalTime.of(9, 0) && time < LocalTime.of(18, 0)) {
            return now.plusSeconds(properties.marketOpenCacheSeconds)
        }

        if (isTradingDay && time < LocalTime.of(8, 30)) {
            return localDateTime.toLocalDate()
                .atTime(8, 30)
                .atZone(zoneId)
                .toOffsetDateTime()
        }

        return nextMarketOpen(localDateTime.toLocalDate())
    }

    private fun nextMarketOpen(baseDate: LocalDate): OffsetDateTime {
        var candidate = baseDate.plusDays(1)
        while (candidate.dayOfWeek == DayOfWeek.SATURDAY || candidate.dayOfWeek == DayOfWeek.SUNDAY) {
            candidate = candidate.plusDays(1)
        }

        return candidate.atTime(8, 30)
            .atZone(zoneId)
            .toOffsetDateTime()
    }

    private data class CachedQuote(
        val quote: CurrentPriceQuote,
        val expiresAt: OffsetDateTime,
    )
}
