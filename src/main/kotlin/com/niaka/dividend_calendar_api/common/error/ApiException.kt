package com.niaka.dividend_calendar_api.common.error

class ApiException(
    val errorCode: ErrorCode,
    message: String = errorCode.message,
) : RuntimeException(message)
