package com.example.quorra.ui

import com.example.quorra.data.model.*
import com.example.quorra.data.repository.QuorraRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository = mockk<QuorraRepository>()
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        coEvery { repository.getRecommendations(any()) } returns listOf(
            Recommendation(
                id = 1, companyId = 1, playbookId = 1, dataSourceId = 1,
                title = "Test", reasoning = "Test", 10.0, 10.0,
                java.math.BigDecimal.ONE, RiskLevel.LOW, UrgencyLevel.LOW,
                RecommendationStatus.PENDING, 1, "now", "now"
            )
        )
        coEvery { repository.getPlaybooks(any()) } returns emptyList()
        coEvery { repository.getOutcomes(any()) } returns emptyList()
        coEvery { repository.getDataSources(any()) } returns emptyList()

        viewModel = MainViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `navigateTo should update currentScreen`() {
        viewModel.navigateTo(Screen.Audit)
        assertEquals(Screen.Audit, viewModel.currentScreen.value)
    }

    @Test
    fun `switchUserRole should update currentUserRole`() {
        viewModel.switchUserRole(UserRole.APPROVER)
        assertEquals(UserRole.APPROVER, viewModel.currentUserRole.value)
    }

    @Test
    fun `makeDecision should update recommendation status and add to audit log`() = runTest {
        val job = launch { viewModel.recommendations.collect {} }
        
        viewModel.fetchRecommendations()
        advanceUntilIdle()
        
        val recommendation = viewModel.recommendations.value.first()
        viewModel.selectRecommendation(recommendation)
        
        viewModel.makeDecision(DecisionType.APPROVED, "Tests approved")
        advanceUntilIdle()
        
        val updatedRecommendation = viewModel.recommendations.value.find { it.id == recommendation.id }
        assertEquals(RecommendationStatus.APPROVED, updatedRecommendation?.status)
        
        val latestLog = viewModel.auditLogs.value.last()
        assertEquals("DECISION_APPROVED", latestLog.action)
        
        job.cancel()
    }
}
