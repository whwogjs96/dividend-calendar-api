package com.niaka.dividend_calendar_api.common.error

import java.time.OffsetDateTime

data class ErrorResponse(
    val code: String,
    val message: String,
    val status: Int,
    val timestamp: OffsetDateTime,
) {
    companion object {
        fun from(errorCode: ErrorCode, message: String = errorCode.message): ErrorResponse =
            ErrorResponse(
                code = errorCode.name,
                message = message,
                status = errorCode.status.value(),
                timestamp = OffsetDateTime.now(),
            )
    }
}
