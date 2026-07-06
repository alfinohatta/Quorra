package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

@Entity(tableName = "outcomes")
data class Outcome(
    @PrimaryKey val id: Long,
    @SerializedName("recommendation_id") val recommendationId: Long,
    @SerializedName("was_correct") val wasCorrect: Boolean,
    @SerializedName("actual_impact") val actualImpact: BigDecimal?,
    val notes: String?,
    @SerializedName("recorded_at") val recordedAt: String
)
