package com.example.quorra.data.local

import androidx.room.TypeConverter
import java.math.BigDecimal
import com.example.quorra.data.model.*

class Converters {
    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }

    @TypeConverter
    fun fromRiskLevel(value: RiskLevel?): String? = value?.name
    @TypeConverter
    fun toRiskLevel(value: String?): RiskLevel? = value?.let { RiskLevel.valueOf(it) }

    @TypeConverter
    fun fromUrgencyLevel(value: UrgencyLevel?): String? = value?.name
    @TypeConverter
    fun toUrgencyLevel(value: String?): UrgencyLevel? = value?.let { UrgencyLevel.valueOf(it) }

    @TypeConverter
    fun fromRecommendationStatus(value: RecommendationStatus?): String? = value?.name
    @TypeConverter
    fun toRecommendationStatus(value: String?): RecommendationStatus? = value?.let { RecommendationStatus.valueOf(it) }

    @TypeConverter
    fun fromPlaybookCategory(value: PlaybookCategory?): String? = value?.name
    @TypeConverter
    fun toPlaybookCategory(value: String?): PlaybookCategory? = value?.let { PlaybookCategory.valueOf(it) }

    @TypeConverter
    fun fromSourceType(value: SourceType?): String? = value?.name
    @TypeConverter
    fun toSourceType(value: String?): SourceType? = value?.let { SourceType.valueOf(it) }

    @TypeConverter
    fun fromConnectionStatus(value: ConnectionStatus?): String? = value?.name
    @TypeConverter
    fun toConnectionStatus(value: String?): ConnectionStatus? = value?.let { ConnectionStatus.valueOf(it) }

    @TypeConverter
    fun fromUserRole(value: UserRole?): String? = value?.name
    @TypeConverter
    fun toUserRole(value: String?): UserRole? = value?.let { UserRole.valueOf(it) }
    
    @TypeConverter
    fun fromConditionOperator(value: ConditionOperator?): String? = value?.name
    @TypeConverter
    fun toConditionOperator(value: String?): ConditionOperator? = value?.let { ConditionOperator.valueOf(it) }

    @TypeConverter
    fun fromSubscriptionTier(value: SubscriptionTier?): String? = value?.name
    @TypeConverter
    fun toSubscriptionTier(value: String?): SubscriptionTier? = value?.let { SubscriptionTier.valueOf(it) }

    @TypeConverter
    fun fromDecisionType(value: DecisionType?): String? = value?.name
    @TypeConverter
    fun toDecisionType(value: String?): DecisionType? = value?.let { DecisionType.valueOf(it) }
}
