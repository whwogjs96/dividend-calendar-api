package com.niaka.dividend_calendar_api.dart.infrastructure.client.dto

data class OpenDartCorpCodeItem(
    val corpCode: String,
    val corpName: String,
    val corpEngName: String?,
    val stockCode: String?,
    val modifyDate: String?,
)
