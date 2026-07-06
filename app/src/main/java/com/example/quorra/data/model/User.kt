package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Long,
    @SerializedName("company_id") val companyId: Long,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("password_hash") val passwordHash: String,
    val role: UserRole,
    @SerializedName("job_title") val jobTitle: String?,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("last_login_at") val lastLoginAt: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

enum class UserRole {
    @SerializedName("operator") OPERATOR,
    @SerializedName("configurer") CONFIGURER,
    @SerializedName("approver") APPROVER,
    @SerializedName("admin") ADMIN
}
