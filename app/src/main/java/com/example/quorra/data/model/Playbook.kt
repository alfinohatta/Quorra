package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "playbooks")
data class Playbook(
    @PrimaryKey val id: Long,
    @SerializedName("company_id") val companyId: Long,
    val name: String,
    val category: PlaybookCategory,
    val description: String?,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String
)

enum class PlaybookCategory {
    @SerializedName("inventory") INVENTORY,
    @SerializedName("pricing") PRICING,
    @SerializedName("finance") FINANCE,
    @SerializedName("supplier_risk") SUPPLIER_RISK
}
