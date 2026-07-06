package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

@Entity(tableName = "recommendations")
data class Recommendation(
    @PrimaryKey val id: Long,
    @SerializedName("company_id") val companyId: Long,
    @SerializedName("playbook_id") val playbookId: Long,
    @SerializedName("data_source_id") val dataSourceId: Long?,
    val title: String,
    val reasoning: String,
    @SerializedName("data_confidence_score") val dataConfidenceScore: Double,
    @SerializedName("model_confidence_score") val modelConfidenceScore: Double,
    @SerializedName("financial_impact_estimate") val financialImpactEstimate: BigDecimal,
    @SerializedName("risk_level") val riskLevel: RiskLevel,
    @SerializedName("urgency_level") val urgencyLevel: UrgencyLevel,
    val status: RecommendationStatus,
    @SerializedName("time_to_impact_hours") val timeToImpactHours: Int?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

enum class RiskLevel {
    @SerializedName("low") LOW,
    @SerializedName("medium") MEDIUM,
    @SerializedName("high") HIGH
}

enum class UrgencyLevel {
    @SerializedName("low") LOW,
    @SerializedName("medium") MEDIUM,
    @SerializedName("high") HIGH,
    @SerializedName("critical") CRITICAL
}

enum class RecommendationStatus {
    @SerializedName("pending") PENDING,
    @SerializedName("approved") APPROVED,
    @SerializedName("rejected") REJECTED,
    @SerializedName("escalated") ESCALATED,
    @SerializedName("expired") EXPIRED
}
