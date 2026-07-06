package com.example.quorra.data.repository

import com.example.quorra.data.local.QuorraDao
import com.example.quorra.data.model.*
import com.example.quorra.data.remote.QuorraApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import java.math.BigDecimal

class QuorraRepository(
    private val apiService: QuorraApiService,
    private val dao: QuorraDao,
    private val externalScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    val recommendations: StateFlow<List<Recommendation>> = dao.getAllRecommendations()
        .stateIn(externalScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playbooks: StateFlow<List<Playbook>> = dao.getAllPlaybooks()
        .stateIn(externalScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val outcomes: StateFlow<List<Outcome>> = dao.getAllOutcomes()
        .stateIn(externalScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dataSources: StateFlow<List<DataSource>> = dao.getAllDataSources()
        .stateIn(externalScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<DecisionAuditLog>> = dao.getAllAuditLogs()
        .stateIn(externalScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val escalationRules: StateFlow<List<EscalationRule>> = dao.getAllEscalationRules()
        .stateIn(externalScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val useRealApi = false 

    suspend fun refreshRecommendations(companyId: Long) {
        val remoteData = if (useRealApi) apiService.getRecommendations(companyId) else mockRecommendations
        dao.insertRecommendations(remoteData)
    }

    suspend fun refreshPlaybooks(companyId: Long) {
        val remoteData = if (useRealApi) apiService.getPlaybooks(companyId) else mockPlaybooks
        dao.insertPlaybooks(remoteData)
    }

    suspend fun refreshOutcomes(companyId: Long) {
        val remoteData = if (useRealApi) apiService.getOutcomes(companyId) else mockOutcomes
        dao.insertOutcomes(remoteData)
    }

    suspend fun refreshDataSources(companyId: Long) {
        val remoteData = if (useRealApi) apiService.getDataSources(companyId) else mockDataSources
        dao.insertDataSources(remoteData)
    }

    suspend fun refreshEscalationRules(companyId: Long) {
        dao.insertEscalationRules(mockEscalationRules)
    }

    suspend fun insertPlaybooks(playbooks: List<Playbook>) {
        dao.insertPlaybooks(playbooks)
    }

    suspend fun insertEscalationRules(rules: List<EscalationRule>) {
        dao.insertEscalationRules(rules)
    }

    suspend fun getScenarios(recommendationId: Long): List<WhatIfScenario> {
        val scenarios = listOf(
            WhatIfScenario(100 + recommendationId, recommendationId, 1, "What if we use alternate freight?", java.util.Date().toString()),
            WhatIfScenario(200 + recommendationId, recommendationId, 1, "What if we split the shipment?", java.util.Date().toString())
        )
        dao.insertScenarios(scenarios)
        return dao.getScenariosForRecommendation(recommendationId)
    }

    suspend fun getScenarioOptions(scenarioId: Long): List<ScenarioOption> {
        val options = mockOptions(scenarioId)
        dao.insertOptions(options)
        return dao.getOptionsForScenario(scenarioId)
    }

    suspend fun saveAuditLog(log: DecisionAuditLog) {
        dao.insertAuditLog(log)
    }

    suspend fun addOutcome(outcome: Outcome) {
        dao.insertOutcomes(listOf(outcome))
        dao.deleteRecommendation(outcome.recommendationId)
    }
    
    suspend fun updateRecommendationStatus(id: Long, status: RecommendationStatus) {
        dao.updateRecommendationStatus(id, status)
    }

    private val mockEscalationRules = listOf(
        EscalationRule(1, 1, 1, "financial_impact_estimate", ConditionOperator.GREATER_THAN, BigDecimal("50000.00"), UserRole.APPROVER, true),
        EscalationRule(2, 1, 3, "urgency_level", ConditionOperator.EQUAL, BigDecimal("4.00"), UserRole.ADMIN, true),
        EscalationRule(3, 3, 4, "data_confidence_score", ConditionOperator.LESS_THAN, BigDecimal("70.00"), UserRole.APPROVER, true)
    )

    private val mockPlaybooks = listOf(
        Playbook(1, 1, "Stock-Out Prevention", PlaybookCategory.INVENTORY, "Flags likely regional stock-outs before they occur.", true, "2026-07-01"),
        Playbook(2, 1, "Cash Flow Risk Monitor", PlaybookCategory.FINANCE, "Monitors working capital exposure.", true, "2026-07-01"),
        Playbook(3, 2, "Supplier Delay Early Warning", PlaybookCategory.SUPPLIER_RISK, "Detects supplier shipment delays.", true, "2026-07-01"),
        Playbook(4, 3, "Competitive Pricing Response", PlaybookCategory.PRICING, "Recommends price adjustments.", true, "2026-07-01")
    )

    private val mockRecommendations = listOf(
        Recommendation(
            id = 1, companyId = 1, playbookId = 1, dataSourceId = 2,
            title = "Reorder SKU-4021 (Sea Salt Crackers, East Region)",
            reasoning = "Sales velocity increased 18%. replenshment delayed by 4 days.",
            dataConfidenceScore = 91.50, modelConfidenceScore = 87.25,
            financialImpactEstimate = BigDecimal("42500.00"),
            riskLevel = RiskLevel.HIGH, urgencyLevel = UrgencyLevel.HIGH,
            status = RecommendationStatus.PENDING,
            timeToImpactHours = 264, createdAt = "2026-07-03T09:15:00Z", updatedAt = "2026-07-03T09:15:00Z"
        ),
        Recommendation(
            id = 2, companyId = 1, playbookId = 2, dataSourceId = 1,
            title = "Delay non-critical supplier payment",
            reasoning = "Seasonal inventory buildup ahead will reduce capital below threshold.",
            dataConfidenceScore = 82.00, modelConfidenceScore = 79.40,
            financialImpactEstimate = BigDecimal("180000.00"),
            riskLevel = RiskLevel.MEDIUM, urgencyLevel = UrgencyLevel.MEDIUM,
            status = RecommendationStatus.PENDING,
            timeToImpactHours = 336, createdAt = "2026-07-01T11:00:00Z", updatedAt = "2026-07-01T11:00:00Z"
        ),
        Recommendation(
            id = 3, companyId = 2, playbookId = 3, dataSourceId = 3,
            title = "Expedite alternate freight for Component C-88",
            reasoning = "Primary supplier reported a 6-day customs delay. Buffer stock covers 3 days.",
            dataConfidenceScore = 88.75, modelConfidenceScore = 91.10,
            financialImpactEstimate = BigDecimal("96000.00"),
            riskLevel = RiskLevel.HIGH, urgencyLevel = UrgencyLevel.CRITICAL,
            status = RecommendationStatus.PENDING,
            timeToImpactHours = 72, createdAt = "2026-07-04T06:30:00Z", updatedAt = "2026-07-04T06:30:00Z"
        ),
        Recommendation(
            id = 4, companyId = 3, playbookId = 4, dataSourceId = 5,
            title = "Reduce price on SKU-1187 (Home Essentials Bundle)",
            reasoning = "Competitor dropped pricing by 9%. Regional demand softened 5%.",
            dataConfidenceScore = 61.00, modelConfidenceScore = 84.30,
            financialImpactEstimate = BigDecimal("21000.00"),
            riskLevel = RiskLevel.MEDIUM, urgencyLevel = UrgencyLevel.MEDIUM,
            status = RecommendationStatus.PENDING,
            timeToImpactHours = 120, createdAt = "2026-07-05T07:00:00Z", updatedAt = "2026-07-05T07:00:00Z"
        )
    )

    private val mockOutcomes = listOf(
        Outcome(1, 2, true, BigDecimal("178500.00"), "Payment delay executed as recommended.", "2026-07-15T10:00:00Z")
    )

    private val mockDataSources = listOf(
        DataSource(1, 1, "Core ERP System", SourceType.ERP, ConnectionStatus.CONNECTED, "2026-07-05T04:00:00Z", "2026-07-01T00:00:00Z"),
        DataSource(2, 1, "Regional WMS", SourceType.WMS, ConnectionStatus.CONNECTED, "2026-07-05T03:45:00Z", "2026-07-01T00:00:00Z"),
        DataSource(3, 2, "Enterprise Resource Planning", SourceType.ERP, ConnectionStatus.CONNECTED, "2026-07-05T02:30:00Z", "2026-07-01T00:00:00Z"),
        DataSource(4, 3, "Customer Relation Manager", SourceType.CRM, ConnectionStatus.CONNECTED, "2026-07-05T01:15:00Z", "2026-07-01T00:00:00Z"),
        DataSource(5, 3, "External Market Feed", SourceType.EXTERNAL_FEED, ConnectionStatus.PENDING, null, "2026-07-05T00:00:00Z")
    )

    private fun mockOptions(scenarioId: Long) = listOf(
        ScenarioOption(scenarioId * 10 + 1, scenarioId, "Expedited Carrier", BigDecimal("12000.00"), 3, "Resolves shortfall quickly.", 2.0, 5.0, false),
        ScenarioOption(scenarioId * 10 + 2, scenarioId, "Standard Re-route", BigDecimal("4500.00"), 8, "Cheaper but higher risk.", -5.0, -10.0, true)
    )
}
