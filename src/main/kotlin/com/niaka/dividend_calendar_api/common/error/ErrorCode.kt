package com.niaka.dividend_calendar_api.common.error

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val status: HttpStatus,
    val message: String,
) {
    STOCK_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 종목코드입니다."),
    DIVIDEND_DATA_NOT_FOUND(HttpStatus.NOT_FOUND, "배당 데이터가 아직 없습니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 요청입니다."),
    EXTERNAL_API_ERROR(HttpStatus.BAD_GATEWAY, "외부 API 호출 중 오류가 발생했습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
}
