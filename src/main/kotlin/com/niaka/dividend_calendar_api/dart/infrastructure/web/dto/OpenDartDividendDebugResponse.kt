package com.niaka.dividend_calendar_api.dart.infrastructure.web.dto

import com.niaka.dividend_calendar_api.dart.infrastructure.client.dto.OpenDartDividendItemResponse

data class OpenDartDividendDebugResponse(
    val corpCode: String,
    val businessYear: Int,
    val reportCode: String,
    val count: Int,
    val savedCount: Int,
    val skippedCount: Int,
    val snapshotCount: Int,
    val snapshots: List<OpenDartSnapshotDebugItem>,
    val items: List<OpenDartDividendItemResponse>,
)
