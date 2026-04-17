package com.niaka.dividend_calendar_api.common.error

import jakarta.validation.ConstraintViolationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.http.ResponseEntity
import org.slf4j.LoggerFactory

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun handleApiException(exception: ApiException): ResponseEntity<ErrorResponse> {
        logger.warn(
            "API exception handled. code={}, message={}",
            exception.errorCode.name,
            exception.message ?: exception.errorCode.message,
        )

        val body = ErrorResponse.from(
            errorCode = exception.errorCode,
            message = exception.message ?: exception.errorCode.message,
        )

        return ResponseEntity
            .status(exception.errorCode.status)
            .body(body)
    }

    @ExceptionHandler(
        MethodArgumentNotValidException::class,
        ConstraintViolationException::class,
        MissingServletRequestParameterException::class,
        IllegalArgumentException::class,
    )
    fun handleBadRequest(exception: Exception): ResponseEntity<ErrorResponse> {
        logger.warn("Bad request handled. type={}, message={}", exception.javaClass.simpleName, exception.message)

        val body = ErrorResponse.from(
            errorCode = ErrorCode.INVALID_INPUT,
            message = exception.message ?: ErrorCode.INVALID_INPUT.message,
        )

        return ResponseEntity
            .status(ErrorCode.INVALID_INPUT.status)
            .body(body)
    }

    @ExceptionHandler(Exception::class)
    fun handleException(exception: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Unhandled exception handled by GlobalExceptionHandler", exception)

        val body = ErrorResponse.from(ErrorCode.INTERNAL_SERVER_ERROR)

        return ResponseEntity
            .status(ErrorCode.INTERNAL_SERVER_ERROR.status)
            .body(body)
    }
}
