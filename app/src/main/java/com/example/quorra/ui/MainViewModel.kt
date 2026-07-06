package com.example.quorra.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quorra.data.model.*
import com.example.quorra.data.repository.QuorraRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal

enum class Screen {
    Feed, Audit, Analytics, Sources, Rules, Config
}

enum class SortOrder {
    URGENCY, IMPACT, CONFIDENCE
}

class MainViewModel(
    private val repository: QuorraRepository
) : ViewModel() {
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _showOnboarding = MutableStateFlow(true)
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()

    private val _companies = MutableStateFlow<List<Company>>(emptyList())
    val companies: StateFlow<List<Company>> = _companies.asStateFlow()

    private val _selectedCompany = MutableStateFlow<Company?>(null)
    val selectedCompany: StateFlow<Company?> = _selectedCompany.asStateFlow()

    private val _currentScreen = MutableStateFlow(Screen.Feed)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentUserRole = MutableStateFlow(UserRole.OPERATOR)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _selectedCategory = MutableStateFlow<PlaybookCategory?>(null)
    val selectedCategory: StateFlow<PlaybookCategory?> = _selectedCategory.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.URGENCY)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _playbookToEdit = MutableStateFlow<Playbook?>(null)
    val playbookToEdit: StateFlow<Playbook?> = _playbookToEdit.asStateFlow()

    private val _showPlaybookDialog = MutableStateFlow(false)
    val showPlaybookDialog: StateFlow<Boolean> = _showPlaybookDialog.asStateFlow()

    private val _ruleToEdit = MutableStateFlow<EscalationRule?>(null)
    val ruleToEdit: StateFlow<EscalationRule?> = _ruleToEdit.asStateFlow()

    private val _showRuleDialog = MutableStateFlow(false)
    val showRuleDialog: StateFlow<Boolean> = _showRuleDialog.asStateFlow()

    val playbooks: StateFlow<List<Playbook>> = repository.playbooks

    val recommendations: StateFlow<List<Recommendation>> = combine(
        repository.recommendations, 
        _selectedCategory,
        _selectedCompany,
        _sortOrder
    ) { recos, category, company, sort ->
        var filtered = recos
        if (company != null) {
            filtered = filtered.filter { it.companyId == company.id }
        }
        if (category != null) {
            filtered = filtered.filter { reco ->
                val playbook = playbooks.value.find { it.id == reco.playbookId }
                playbook?.category == category
            }
        }
        
        when (sort) {
            SortOrder.URGENCY -> filtered.sortedByDescending { 
                when(it.urgencyLevel) {
                    UrgencyLevel.CRITICAL -> 4
                    UrgencyLevel.HIGH -> 3
                    UrgencyLevel.MEDIUM -> 2
                    UrgencyLevel.LOW -> 1
                }
            }
            SortOrder.IMPACT -> filtered.sortedByDescending { it.financialImpactEstimate }
            SortOrder.CONFIDENCE -> filtered.sortedByDescending { it.modelConfidenceScore + it.dataConfidenceScore }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedRecommendation = MutableStateFlow<Recommendation?>(null)
    val selectedRecommendation: StateFlow<Recommendation?> = _selectedRecommendation.asStateFlow()

    private val _scenarios = MutableStateFlow<List<WhatIfScenario>>(emptyList())
    val scenarios: StateFlow<List<WhatIfScenario>> = _scenarios.asStateFlow()

    private val _scenarioOptions = MutableStateFlow<Map<Long, List<ScenarioOption>>>(emptyMap())
    val scenarioOptions: StateFlow<Map<Long, List<ScenarioOption>>> = _scenarioOptions.asStateFlow()

    private val _suggestedAction = MutableStateFlow<String?>(null)
    val suggestedAction: StateFlow<String?> = _suggestedAction.asStateFlow()

    private val _pendingDecision = MutableStateFlow<DecisionType?>(null)
    val pendingDecision: StateFlow<DecisionType?> = _pendingDecision.asStateFlow()

    val auditLogs: StateFlow<List<DecisionAuditLog>> = repository.auditLogs

    val outcomes: StateFlow<List<Outcome>> = repository.outcomes

    private val _historicalImpactPoints = MutableStateFlow<List<Float>>(listOf(10f, 25f, 15f, 40f, 35f, 55f, 50f))
    val historicalImpactPoints: StateFlow<List<Float>> = _historicalImpactPoints.asStateFlow()

    val dataSources: StateFlow<List<DataSource>> = repository.dataSources

    val escalationRules: StateFlow<List<EscalationRule>> = repository.escalationRules

    private val _urgentEvent = MutableSharedFlow<Pair<String, String>>()
    val urgentEvent: SharedFlow<Pair<String, String>> = _urgentEvent.asSharedFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun switchUserRole(role: UserRole) {
        _currentUserRole.value = role
    }

    fun selectCompany(company: Company?) {
        _selectedCompany.value = company
    }

    fun dismissOnboarding() {
        _showOnboarding.value = false
    }

    fun selectCategory(category: PlaybookCategory?) {
        _selectedCategory.value = category
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun selectRecommendation(recommendation: Recommendation) {
        _selectedRecommendation.value = recommendation
        checkEscalationRules(recommendation)
        fetchScenarios(recommendation.id)
    }

    private fun checkEscalationRules(recommendation: Recommendation) {
        val rules = escalationRules.value
        val trigger = rules.find { rule ->
            if (!rule.isActive) return@find false
            when (rule.conditionField) {
                "financial_impact_estimate" -> {
                    recommendation.financialImpactEstimate > rule.thresholdValue
                }
                "urgency_level" -> {
                    val level = when(recommendation.urgencyLevel) {
                        UrgencyLevel.LOW -> 1
                        UrgencyLevel.MEDIUM -> 2
                        UrgencyLevel.HIGH -> 3
                        UrgencyLevel.CRITICAL -> 4
                    }
                    level >= rule.thresholdValue.toDouble().toInt()
                }
                "data_confidence_score" -> {
                    BigDecimal.valueOf(recommendation.dataConfidenceScore) < rule.thresholdValue
                }
                else -> false
            }
        }
        
        _suggestedAction.value = if (trigger != null) {
            "GOVERNANCE TRIGGER: Escalate to ${trigger.escalateToRole}"
        } else {
            null
        }
    }

    fun clearSelection() {
        _selectedRecommendation.value = null
        _scenarios.value = emptyList()
        _scenarioOptions.value = emptyMap()
        _suggestedAction.value = null
        _pendingDecision.value = null
    }

    fun initiateDecision(type: DecisionType) {
        _pendingDecision.value = type
    }

    fun cancelDecision() {
        _pendingDecision.value = null
    }

    fun askScenario(query: String) {
        val recoId = _selectedRecommendation.value?.id ?: return
        viewModelScope.launch {
            _isLoading.value = true
            kotlinx.coroutines.delay(500)
            
            val scenarioId = (_scenarios.value.size + 1).toLong()
            val newScenario = WhatIfScenario(
                id = System.currentTimeMillis(),
                recommendationId = recoId,
                createdByUserId = 1,
                queryText = query,
                createdAt = java.util.Date().toString()
            )
            _scenarios.value = _scenarios.value + newScenario

            val options = listOf(
                ScenarioOption(System.currentTimeMillis() + 1, newScenario.id, "Path A (Aggressive)", BigDecimal("22000.00"), 2, "High impact, high risk.", -5.0, -2.0, false),
                ScenarioOption(System.currentTimeMillis() + 2, newScenario.id, "Path B (Stable)", BigDecimal("38000.00"), 5, "Consistent results.", 2.0, 5.0, true)
            )
            _scenarioOptions.value = _scenarioOptions.value + (newScenario.id to options)
            _isLoading.value = false
        }
    }

    fun selectScenarioOption(scenarioId: Long, optionId: Long) {
        val currentOptions = _scenarioOptions.value[scenarioId] ?: return
        val updatedOptions = currentOptions.map {
            it.copy(selected = it.id == optionId)
        }
        _scenarioOptions.value = _scenarioOptions.value + (scenarioId to updatedOptions)
    }

    fun makeDecision(type: DecisionType, notes: String? = null) {
        val currentReco = _selectedRecommendation.value ?: return
        viewModelScope.launch {
            val newStatus = when(type) {
                DecisionType.APPROVED -> RecommendationStatus.APPROVED
                DecisionType.REJECTED -> RecommendationStatus.REJECTED
                DecisionType.ESCALATED -> RecommendationStatus.ESCALATED
            }
            repository.updateRecommendationStatus(currentReco.id, newStatus)
            
            val newLog = DecisionAuditLog(
                id = System.currentTimeMillis(),
                decisionId = currentReco.id,
                actorUserId = _currentUserRole.value.ordinal.toLong() + 1,
                action = "DECISION_${type.name}",
                actionDetails = "By ${_currentUserRole.value.name}: Recommendation '${currentReco.title}' was ${type.name.lowercase()} with notes: $notes",
                createdAt = java.util.Date().toString()
            )
            repository.saveAuditLog(newLog)
            clearSelection()
        }
    }

    fun submitOutcome(recommendationId: Long, wasCorrect: Boolean, impact: BigDecimal, notes: String) {
        viewModelScope.launch {
            val newOutcome = Outcome(
                id = System.currentTimeMillis(),
                recommendationId = recommendationId,
                wasCorrect = wasCorrect,
                actualImpact = impact,
                notes = notes,
                recordedAt = java.util.Date().toString()
            )
            repository.addOutcome(newOutcome)
        }
    }

    fun savePlaybook(playbook: Playbook) {
        viewModelScope.launch {
            repository.insertPlaybooks(listOf(playbook))
            _showPlaybookDialog.value = false
            _playbookToEdit.value = null
        }
    }

    fun deletePlaybook(id: Long) {
        // Implementation for repository if needed
    }

    fun openPlaybookDialog(playbook: Playbook? = null) {
        _playbookToEdit.value = playbook
        _showPlaybookDialog.value = true
    }

    fun closePlaybookDialog() {
        _showPlaybookDialog.value = false
        _playbookToEdit.value = null
    }

    fun saveEscalationRule(rule: EscalationRule) {
        viewModelScope.launch {
            repository.insertEscalationRules(listOf(rule))
            _showRuleDialog.value = false
            _ruleToEdit.value = null
        }
    }

    fun openRuleDialog(rule: EscalationRule? = null) {
        _ruleToEdit.value = rule
        _showRuleDialog.value = true
    }

    fun closeRuleDialog() {
        _showRuleDialog.value = false
        _ruleToEdit.value = null
    }

    fun toggleRuleStatus(rule: EscalationRule) {
        viewModelScope.launch {
            repository.insertEscalationRules(listOf(rule.copy(isActive = !rule.isActive)))
        }
    }

    fun fetchRecommendations() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val companyId = 1L
                repository.refreshPlaybooks(companyId)
                repository.refreshRecommendations(companyId)
                repository.refreshOutcomes(companyId)
                repository.refreshDataSources(companyId)
                repository.refreshEscalationRules(companyId)
                
                // Trigger urgent notification if any recommendation is critical
                recommendations.take(1).collect { recos ->
                    recos.find { it.urgencyLevel == UrgencyLevel.CRITICAL || it.urgencyLevel == UrgencyLevel.HIGH }?.let {
                        _urgentEvent.emit("CRITICAL ALERT" to "Urgent action required: ${it.title}")
                    }
                }

                _companies.value = listOf(
                    Company(1, "Meridian Foods", "CPG", SubscriptionTier.GROWTH, "US", true, "", ""),
                    Company(2, "Halberd Mfg", "Industrial", SubscriptionTier.PILOT, "DE", true, "", ""),
                    Company(3, "Solstice Retail", "Retail", SubscriptionTier.ENTERPRISE, "GB", true, "", "")
                )
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchScenarios(recommendationId: Long) {
        viewModelScope.launch {
            try {
                val scenarioList = repository.getScenarios(recommendationId)
                _scenarios.value = scenarioList
                
                val optionsMap = scenarioList.associate { scenario ->
                    scenario.id to repository.getScenarioOptions(scenario.id)
                }
                _scenarioOptions.value = optionsMap
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
