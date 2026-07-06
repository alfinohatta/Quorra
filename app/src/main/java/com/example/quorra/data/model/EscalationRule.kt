package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

@Entity(tableName = "escalation_rules")
data class EscalationRule(
    @PrimaryKey val id: Long,
    @SerializedName("company_id") val companyId: Long,
    @SerializedName("playbook_id") val playbookId: Long,
    @SerializedName("condition_field") val conditionField: String,
    @SerializedName("condition_operator") val conditionOperator: ConditionOperator,
    @SerializedName("threshold_value") val thresholdValue: BigDecimal,
    @SerializedName("escalate_to_role") val escalateToRole: UserRole,
    @SerializedName("is_active") val isActive: Boolean
)

enum class ConditionOperator {
    @SerializedName(">") GREATER_THAN,
    @SerializedName(">=") GREATER_THAN_OR_EQUAL,
    @SerializedName("<") LESS_THAN,
    @SerializedName("<=") LESS_THAN_OR_EQUAL,
    @SerializedName("=") EQUAL
}
