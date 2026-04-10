package com.niaka.dividend_calendar_api.quote.infrastructure

import com.niaka.dividend_calendar_api.quote.application.port.out.LoadLiveCurrentPricePort
import com.niaka.dividend_calendar_api.quote.config.MarketQuoteProperties
import com.niaka.dividend_calendar_api.quote.infrastructure.client.dto.KoreaInvestmentCurrentPriceResponse
import com.niaka.dividend_calendar_api.quote.infrastructure.client.dto.KoreaInvestmentTokenResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import tools.jackson.databind.ObjectMapper
import java.math.BigDecimal
import java.time.OffsetDateTime

@Component
class KoreaInvestmentCurrentPriceClient(
    @Qualifier("marketQuoteRestClient")
    private val marketQuoteRestClient: RestClient,
    private val properties: MarketQuoteProperties,
    private val objectMapper: ObjectMapper,
) : LoadLiveCurrentPricePort {
    // TODO: 한국투자 Open API 연동 검증 및 운영 키 적용
    // 현재는 provider/app key/app secret이 모두 설정된 경우에만 라이브 시세를 호출합니다.

    private val logger = LoggerFactory.getLogger(javaClass)

    @Volatile
    private var tokenCache: AccessTokenCache? = null

    init {
        logger.info(
            "KIS config state: provider={}, appKeyPresent={}, appSecretPresent={}, maskCredentials={}",
            properties.provider,
            properties.appKey.isNotBlank(),
            properties.appSecret.isNotBlank(),
            properties.maskCredentials,
        )
    }

    override fun loadByStockCode(stockCode: String): BigDecimal? {
        if (!isConfigured()) {
            logger.info("KIS quote skipped because provider is not fully configured. stockCode={}", stockCode)
            return null
        }

        val totalAttempts = properties.retryCount.coerceAtLeast(0) + 1
        var lastError: Throwable? = null

        repeat(totalAttempts) { index ->
            val attempt = index + 1
            logger.info(
                "KIS quote request started. stockCode={}, attempt={}/{}",
                stockCode,
                attempt,
                totalAttempts,
            )

            val result = runCatching {
                val accessToken = getAccessToken()
                val response = marketQuoteRestClient.get()
                    .uri { uriBuilder ->
                        uriBuilder
                            .path("/uapi/domestic-stock/v1/quotations/inquire-price")
                            .queryParam("FID_COND_MRKT_DIV_CODE", "J")
                            .queryParam("FID_INPUT_ISCD", stockCode)
                            .build()
                    }
                    .header("authorization", "Bearer $accessToken")
                    .header("appkey", properties.appKey)
                    .header("appsecret", properties.appSecret)
                    .header("tr_id", "FHKST01010100")
                    .retrieve()
                    .toEntity(String::class.java)

                logger.info(
                    "KIS quote response received. stockCode={}, attempt={}, status={}, body={}",
                    stockCode,
                    attempt,
                    response.statusCode.value(),
                    snippet(response.body),
                )

                val body = response.body.orEmpty()
                val parsed = objectMapper.readValue(body, KoreaInvestmentCurrentPriceResponse::class.java)
                val price = parsed.output?.stockCurrentPrice
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?.toBigDecimal()

                if (price == null) {
                    logger.warn(
                        "KIS quote response parsed without price. stockCode={}, attempt={}, status={}, body={}",
                        stockCode,
                        attempt,
                        response.statusCode.value(),
                        snippet(body),
                    )
                } else {
                    logger.info(
                        "KIS quote parsed successfully. stockCode={}, attempt={}, currentPrice={}",
                        stockCode,
                        attempt,
                        price,
                    )
                }

                price
            }

            if (result.isSuccess) {
                return result.getOrNull()
            }

            lastError = result.exceptionOrNull()
            logger.warn(
                "Failed to load live current price for stockCode={}, attempt={}/{}",
                stockCode,
                attempt,
                totalAttempts,
                lastError,
            )
        }

        return null
    }

    private fun isConfigured(): Boolean =
        properties.provider.equals("kis", ignoreCase = true) &&
            properties.appKey.isNotBlank() &&
            properties.appSecret.isNotBlank()

    private fun getAccessToken(): String {
        val cachedToken = tokenCache
        if (cachedToken != null && cachedToken.expiresAt.isAfter(OffsetDateTime.now().plusMinutes(5))) {
            logger.info("KIS access token cache hit.")
            return cachedToken.value
        }

        logger.info("KIS access token request started.")

        val response = marketQuoteRestClient.post()
            .uri("/oauth2/tokenP")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                mapOf(
                    "grant_type" to "client_credentials",
                    "appkey" to properties.appKey,
                    "appsecret" to properties.appSecret,
                ),
            )
            .retrieve()
            .toEntity(String::class.java)

        logger.info(
            "KIS access token response received. status={}, body={}",
            response.statusCode.value(),
            snippet(response.body),
        )

        val parsed = objectMapper.readValue(
            response.body.orEmpty(),
            KoreaInvestmentTokenResponse::class.java,
        )

        val accessToken = parsed.accessToken?.trim().takeUnless { it.isNullOrEmpty() }
            ?: error("한국투자 Open API 접근 토큰이 비어 있습니다.")

        val expiresIn = parsed.expiresIn ?: 3600L
        tokenCache = AccessTokenCache(
            value = accessToken,
            expiresAt = OffsetDateTime.now().plusSeconds(expiresIn),
        )

        logger.info("KIS access token cached. expiresInSeconds={}", expiresIn)
        return accessToken
    }

    private fun snippet(body: String?): String {
        val normalized = body?.replace("\\s+".toRegex(), " ")?.trim().orEmpty()
        val value = if (properties.maskCredentials) maskCredentials(normalized) else normalized
        return if (value.length <= 280) value else value.take(280) + "..."
    }

    private fun maskCredentials(body: String): String {
        if (body.isBlank()) {
            return body
        }

        return body
            .replace(Regex("\"access_token\"\\s*:\\s*\"[^\"]+\""), "\"access_token\":\"***MASKED***\"")
            .replace(Regex("\"appkey\"\\s*:\\s*\"[^\"]+\""), "\"appkey\":\"***MASKED***\"")
            .replace(Regex("\"appsecret\"\\s*:\\s*\"[^\"]+\""), "\"appsecret\":\"***MASKED***\"")
    }

    private data class AccessTokenCache(
        val value: String,
        val expiresAt: OffsetDateTime,
    )
}
