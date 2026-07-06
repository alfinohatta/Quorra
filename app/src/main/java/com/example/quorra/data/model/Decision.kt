package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "decisions")
data class Decision(
    @PrimaryKey val id: Long,
    @SerializedName("recommendation_id") val recommendationId: Long,
    @SerializedName("decided_by_user_id") val decidedByUserId: Long,
    @SerializedName("decision_type") val decisionType: DecisionType,
    @SerializedName("decision_notes") val decisionNotes: String?,
    @SerializedName("decided_at") val decidedAt: String
)

enum class DecisionType {
    @SerializedName("approved") APPROVED,
    @SerializedName("rejected") REJECTED,
    @SerializedName("escalated") ESCALATED
}
