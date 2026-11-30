package com.sielza.optimizer.android.core.rollback

data class ChangeRecord(
    val id: String,
    val profileId: String,
    val title: String,
    val timestamp: String,
    val appliedActions: List<String>,
    val reversible: Boolean,
    val status: String,
)
