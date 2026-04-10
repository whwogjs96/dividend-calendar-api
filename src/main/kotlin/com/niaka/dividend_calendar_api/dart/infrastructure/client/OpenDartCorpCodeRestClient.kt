package com.niaka.dividend_calendar_api.dart.infrastructure.client

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dart.application.port.out.OpenDartCorpCodeClient
import com.niaka.dividend_calendar_api.dart.config.OpenDartProperties
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

@Component
class OpenDartCorpCodeRestClient(
    @Qualifier("openDartRestClient")
    private val openDartRestClient: RestClient,
    private val openDartProperties: OpenDartProperties,
) : OpenDartCorpCodeClient {

    override fun downloadCorpCodes(): ByteArray {
        val apiKey = openDartProperties.apiKey.trim()
        if (apiKey.isEmpty()) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "Open DART API 키가 설정되지 않았습니다. local.properties 또는 환경변수에 키를 설정해주세요.",
            )
        }

        return try {
            openDartRestClient.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/corpCode.xml")
                        .queryParam("crtfc_key", apiKey)
                        .build()
                }
                .retrieve()
                .body(ByteArray::class.java)
                ?: throw ApiException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "Open DART 고유번호 응답 본문이 비어 있습니다.",
                )
        } catch (exception: RestClientException) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "Open DART 고유번호 다운로드에 실패했습니다: ${exception.message}",
            )
        }
    }
}
