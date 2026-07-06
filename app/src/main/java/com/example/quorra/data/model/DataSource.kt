package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "data_sources")
data class DataSource(
    @PrimaryKey val id: Long,
    @SerializedName("company_id") val companyId: Long,
    val name: String,
    @SerializedName("source_type") val sourceType: SourceType,
    @SerializedName("connection_status") val connectionStatus: ConnectionStatus,
    @SerializedName("last_synced_at") val lastSyncedAt: String?,
    @SerializedName("created_at") val createdAt: String
)

enum class SourceType {
    @SerializedName("erp") ERP,
    @SerializedName("crm") CRM,
    @SerializedName("wms") WMS,
    @SerializedName("external_feed") EXTERNAL_FEED
}

enum class ConnectionStatus {
    @SerializedName("connected") CONNECTED,
    @SerializedName("error") ERROR,
    @SerializedName("pending") PENDING,
    @SerializedName("disconnected") DISCONNECTED
}
