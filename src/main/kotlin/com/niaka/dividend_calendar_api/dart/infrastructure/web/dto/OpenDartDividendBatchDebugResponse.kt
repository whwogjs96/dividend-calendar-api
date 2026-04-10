package com.niaka.dividend_calendar_api.dart.infrastructure.web.dto

data class OpenDartDividendBatchDebugResponse(
    val businessYear: Int,
    val reportCode: String,
    val requestedLimit: Int,
    val processedCount: Int,
    val successCount: Int,
    val failureCount: Int,
    val totalSavedCount: Int,
    val totalSkippedCount: Int,
    val totalSnapshotCount: Int,
    val items: List<OpenDartDividendBatchDebugItem>,
)

data class OpenDartDividendBatchDebugItem(
    val corpCode: String,
    val stockCode: String,
    val companyName: String,
    val fetchedCount: Int = 0,
    val savedCount: Int = 0,
    val skippedCount: Int = 0,
    val snapshotCount: Int = 0,
    val status: String,
    val errorMessage: String? = null,
)
