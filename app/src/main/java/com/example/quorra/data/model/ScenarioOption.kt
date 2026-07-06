package com.example.quorra.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

@Entity(tableName = "scenario_options")
data class ScenarioOption(
    @PrimaryKey val id: Long,
    @SerializedName("scenario_id") val scenarioId: Long,
    @SerializedName("option_label") val optionLabel: String,
    @SerializedName("projected_cost") val projectedCost: BigDecimal,
    @SerializedName("projected_days") val projectedDays: Int?,
    @SerializedName("projected_outcome") val projectedOutcome: String,
    @SerializedName("data_confidence_impact") val dataConfidenceImpact: Double = 0.0,
    @SerializedName("model_confidence_impact") val modelConfidenceImpact: Double = 0.0,
    @SerializedName("is_selected") val selected: Boolean
)
