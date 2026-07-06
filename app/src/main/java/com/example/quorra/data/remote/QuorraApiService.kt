package com.example.quorra.data.remote

import com.example.quorra.data.model.*
import retrofit2.http.*

interface QuorraApiService {

    @GET("recommendations")
    suspend fun getRecommendations(
        @Query("company_id") companyId: Long,
        @Query("status") status: String? = null
    ): List<Recommendation>

    @GET("recommendations/{id}")
    suspend fun getRecommendationById(@Path("id") id: Long): Recommendation

    @POST("decisions")
    suspend fun submitDecision(@Body decision: Decision): Decision

    @GET("recommendations/{id}/scenarios")
    suspend fun getScenariosForRecommendation(@Path("id") recommendationId: Long): List<WhatIfScenario>

    @GET("scenarios/{id}/options")
    suspend fun getScenarioOptions(@Path("id") scenarioId: Long): List<ScenarioOption>

    @GET("playbooks")
    suspend fun getPlaybooks(@Query("company_id") companyId: Long): List<Playbook>

    @GET("outcomes")
    suspend fun getOutcomes(@Query("company_id") companyId: Long): List<Outcome>

    @GET("data_sources")
    suspend fun getDataSources(@Query("company_id") companyId: Long): List<DataSource>
}
