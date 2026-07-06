package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "what_if_scenarios")
data class WhatIfScenario(
    @PrimaryKey val id: Long,
    @SerializedName("recommendation_id") val recommendationId: Long,
    @SerializedName("created_by_user_id") val createdByUserId: Long,
    @SerializedName("query_text") val queryText: String,
    @SerializedName("created_at") val createdAt: String
)
