package com.example.quorra.data.local

import androidx.room.*
import com.example.quorra.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuorraDao {

    @Query("SELECT * FROM companies")
    fun getAllCompanies(): Flow<List<Company>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanies(companies: List<Company>)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Query("SELECT * FROM recommendations")
    fun getAllRecommendations(): Flow<List<Recommendation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<Recommendation>)

    @Query("UPDATE recommendations SET status = :status WHERE id = :id")
    suspend fun updateRecommendationStatus(id: Long, status: RecommendationStatus)

    @Query("SELECT * FROM playbooks")
    fun getAllPlaybooks(): Flow<List<Playbook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaybooks(playbooks: List<Playbook>)

    @Query("SELECT * FROM data_sources")
    fun getAllDataSources(): Flow<List<DataSource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDataSources(dataSources: List<DataSource>)

    @Query("SELECT * FROM outcomes")
    fun getAllOutcomes(): Flow<List<Outcome>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutcomes(outcomes: List<Outcome>)

    @Query("DELETE FROM recommendations WHERE id = :recoId")
    suspend fun deleteRecommendation(recoId: Long)

    @Query("SELECT * FROM decision_audit_logs")
    fun getAllAuditLogs(): Flow<List<DecisionAuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: DecisionAuditLog)

    @Query("SELECT * FROM escalation_rules")
    fun getAllEscalationRules(): Flow<List<EscalationRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEscalationRules(rules: List<EscalationRule>)
    
    @Query("SELECT * FROM what_if_scenarios WHERE recommendationId = :recoId")
    suspend fun getScenariosForRecommendation(recoId: Long): List<WhatIfScenario>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenarios(scenarios: List<WhatIfScenario>)

    @Query("SELECT * FROM scenario_options WHERE scenarioId = :scenarioId")
    suspend fun getOptionsForScenario(scenarioId: Long): List<ScenarioOption>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<ScenarioOption>)
}
