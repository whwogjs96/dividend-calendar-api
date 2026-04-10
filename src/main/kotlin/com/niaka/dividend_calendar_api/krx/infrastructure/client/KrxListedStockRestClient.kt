package com.niaka.dividend_calendar_api.krx.infrastructure.client

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.krx.application.port.out.KrxListedStockClient
import com.niaka.dividend_calendar_api.krx.config.KrxListedStockProperties
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Component
class KrxListedStockRestClient(
    @Qualifier("krxListedStockApiRestClient")
    private val krxListedStockRestClient: RestClient,
    private val properties: KrxListedStockProperties,
    private val objectMapper: ObjectMapper,
) : KrxListedStockClient {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun fetchPage(
        baseDate: String,
        pageNo: Int,
    ): JsonNode {
        val serviceKey = normalizeServiceKey(properties.serviceKey)
        if (serviceKey.isEmpty()) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "KRX 상장종목정보 서비스 키가 설정되지 않았습니다. local.properties에 krx-listed.service-key를 설정해주세요.",
            )
        }

        val encodedServiceKey = encodeQueryValue(serviceKey)
        val requestUri = URI.create(
            buildString {
                append(properties.baseUrl.trimEnd('/'))
                append("/getItemInfo")
                append("?serviceKey=")
                append(encodedServiceKey)
                append("&resultType=")
                append(encodeQueryValue(properties.resultType))
                append("&numOfRows=")
                append(properties.pageSize)
                append("&pageNo=")
                append(pageNo)
                append("&basDt=")
                append(encodeQueryValue(baseDate))
            },
        )

        return try {
            logger.info(
                "KRX listed stock request started. pageNo={}, baseDate={}, serviceKeyContainsPlus={}, serviceKeyContainsPercent={}, encodedServiceKeyContainsPercent2B={}, requestUri={}",
                pageNo,
                baseDate,
                serviceKey.contains('+'),
                properties.serviceKey.contains('%'),
                encodedServiceKey.contains("%2B"),
                maskServiceKey(requestUri.toASCIIString()),
            )

            val body = krxListedStockRestClient.get()
                .uri(requestUri)
                .retrieve()
                .body(String::class.java)
                ?: throw ApiException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "KRX 상장종목정보 응답 본문이 비어 있습니다.",
                )

            objectMapper.readTree(body)
        } catch (exception: RestClientException) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "KRX 상장종목정보 조회에 실패했습니다: ${exception.message}",
            )
        }
    }

    private fun normalizeServiceKey(rawServiceKey: String): String {
        val trimmed = rawServiceKey.trim()
        if (trimmed.isEmpty()) {
            return trimmed
        }

        return if ('%' in trimmed) {
            URLDecoder.decode(trimmed, StandardCharsets.UTF_8)
        } else {
            trimmed
        }
    }

    private fun encodeQueryValue(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8)

    private fun maskServiceKey(uri: String): String =
        uri.replace(Regex("serviceKey=[^&]+"), "serviceKey=***MASKED***")
}
