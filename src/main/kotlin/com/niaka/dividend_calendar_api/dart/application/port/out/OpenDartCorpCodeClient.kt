package com.niaka.dividend_calendar_api.dart.application.port.out

interface OpenDartCorpCodeClient {
    fun downloadCorpCodes(): ByteArray
}
