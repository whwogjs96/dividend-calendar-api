package com.niaka.dividend_calendar_api.dart.infrastructure.client

import com.niaka.dividend_calendar_api.common.error.ApiException
import com.niaka.dividend_calendar_api.common.error.ErrorCode
import com.niaka.dividend_calendar_api.dart.application.port.out.OpenDartDividendClient
import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartDividendItemResponse
import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartDividendResponse
import com.niaka.dividend_calendar_api.dart.config.OpenDartProperties
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

@Component
class OpenDartDividendRestClient(
    @Qualifier("openDartRestClient")
    private val openDartRestClient: RestClient,
    private val openDartProperties: OpenDartProperties,
) : OpenDartDividendClient {

    override fun getDividendItems(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ): List<OpenDartDividendItemResponse> {
        validateRequest(corpCode = corpCode, businessYear = businessYear, reportCode = reportCode)

        val apiKey = openDartProperties.apiKey.trim()
        if (apiKey.isEmpty()) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "Open DART API 키가 설정되지 않았습니다. OPEN_DART_API_KEY 환경변수를 설정해주세요.",
            )
        }

        val response = try {
            openDartRestClient.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/alotMatter.json")
                        .queryParam("crtfc_key", apiKey)
                        .queryParam("corp_code", corpCode.trim())
                        .queryParam("bsns_year", businessYear)
                        .queryParam("reprt_code", reportCode.trim())
                        .build()
                }
                .retrieve()
                .body(OpenDartDividendResponse::class.java)
                ?: throw ApiException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "Open DART 응답 본문이 비어 있습니다.",
                )
        } catch (exception: RestClientException) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "Open DART 호출에 실패했습니다: ${exception.message}",
            )
        }

        if (response.status != SUCCESS_STATUS) {
            throw ApiException(
                ErrorCode.EXTERNAL_API_ERROR,
                "Open DART 오류 [${response.status ?: "UNKNOWN"}]: ${response.message ?: "응답 메시지가 없습니다."}",
            )
        }

        return response.list
    }

    private fun validateRequest(
        corpCode: String,
        businessYear: Int,
        reportCode: String,
    ) {
        if (corpCode.trim().isEmpty()) {
            throw ApiException(ErrorCode.INVALID_INPUT, "corpCode는 비어 있을 수 없습니다.")
        }

        if (businessYear < MIN_BUSINESS_YEAR) {
            throw ApiException(
                ErrorCode.INVALID_INPUT,
                "businessYear는 $MIN_BUSINESS_YEAR 이상이어야 합니다.",
            )
        }

        if (reportCode.trim().isEmpty()) {
            throw ApiException(ErrorCode.INVALID_INPUT, "reportCode는 비어 있을 수 없습니다.")
        }
    }

    companion object {
        private const val SUCCESS_STATUS = "000"
        private const val MIN_BUSINESS_YEAR = 2015
    }
}
