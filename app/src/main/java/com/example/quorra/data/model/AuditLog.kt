package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "decision_audit_logs")
data class DecisionAuditLog(
    @PrimaryKey val id: Long,
    @SerializedName("decision_id") val decisionId: Long,
    @SerializedName("actor_user_id") val actorUserId: Long,
    val action: String,
    @SerializedName("action_details") val actionDetails: String?, // Simplified from JSON for now
    @SerializedName("created_at") val createdAt: String
)
