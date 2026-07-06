package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "companies")
data class Company(
    @PrimaryKey val id: Long,
    val name: String,
    val industry: String,
    @SerializedName("subscription_tier") val subscriptionTier: SubscriptionTier,
    @SerializedName("country_code") val countryCode: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

enum class SubscriptionTier {
    @SerializedName("pilot") PILOT,
    @SerializedName("growth") GROWTH,
    @SerializedName("enterprise") ENTERPRISE
}
