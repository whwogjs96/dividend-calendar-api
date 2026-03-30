package com.niaka.dividend_calendar_api.dividend.snapshot.domain

data class DividendSnapshotMaterializationResult(
    val snapshotCount: Int,
    val snapshots: List<DividendSnapshotEntity>,
)
