package com.example.quorra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.quorra.data.local.QuorraDatabase
import com.example.quorra.data.remote.RetrofitClient
import com.example.quorra.data.repository.QuorraRepository
import com.example.quorra.ui.*
import com.example.quorra.ui.components.CompanySwitcher
import com.example.quorra.ui.components.UserRoleSwitcher
import com.example.quorra.ui.theme.QuorraTheme
import com.example.quorra.ui.util.NotificationHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val database = QuorraDatabase.getDatabase(applicationContext)
                val repository = QuorraRepository(
                    RetrofitClient.quorraApiService,
                    database.quorraDao()
                )
                return MainViewModel(repository) as T
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val notificationHelper = NotificationHelper(this)

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1
            )
        }

        enableEdgeToEdge()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.urgentEvent.collect { (title, message) ->
                    notificationHelper.showUrgentAlert(title, message)
                }
            }
        }

        setContent {
            QuorraTheme {
                val showOnboarding by viewModel.showOnboarding.collectAsState()
                val currentUserRole by viewModel.currentUserRole.collectAsState()
                val companies by viewModel.companies.collectAsState()
                val selectedCompany by viewModel.selectedCompany.collectAsState()
                val isLoading by viewModel.isLoading.collectAsState()

                if (showOnboarding) {
                    OnboardingScreen(
                        userRole = currentUserRole,
                        onDismiss = { viewModel.dismissOnboarding() }
                    )
                } else {
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        "Quorra",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                },
                                actions = {
                                    CompanySwitcher(
                                        companies = companies,
                                        selectedCompany = selectedCompany,
                                        onCompanySelected = { viewModel.selectCompany(it) }
                                    )
                                    UserRoleSwitcher(
                                        currentRole = currentUserRole,
                                        onRoleSelected = { viewModel.switchUserRole(it) }
                                    )
                                    IconButton(
                                        onClick = { viewModel.fetchRecommendations() },
                                        enabled = !isLoading
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                                        }
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 8.dp
                            ) {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                                    label = { Text("Feed") },
                                    selected = currentScreen == Screen.Feed,
                                    onClick = { viewModel.navigateTo(Screen.Feed) }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                                    label = { Text("Audit") },
                                    selected = currentScreen == Screen.Audit,
                                    onClick = { viewModel.navigateTo(Screen.Audit) }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                                    label = { Text("Analytics") },
                                    selected = currentScreen == Screen.Analytics,
                                    onClick = { viewModel.navigateTo(Screen.Analytics) }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                    label = { Text("Sources") },
                                    selected = currentScreen == Screen.Sources,
                                    onClick = { viewModel.navigateTo(Screen.Sources) }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    label = { Text("Rules") },
                                    selected = currentScreen == Screen.Rules,
                                    onClick = { viewModel.navigateTo(Screen.Rules) }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Build, contentDescription = null) },
                                    label = { Text("Config") },
                                    selected = currentScreen == Screen.Config,
                                    onClick = { viewModel.navigateTo(Screen.Config) }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                            Crossfade(targetState = currentScreen, label = "ScreenTransition") { screenState ->
                                when (screenState) {
                                    Screen.Feed -> RecommendationScreen(viewModel = viewModel)
                                    Screen.Audit -> AuditLogScreen(viewModel = viewModel)
                                    Screen.Analytics -> AnalyticsScreen(viewModel = viewModel)
                                    Screen.Sources -> DataSourceScreen(viewModel = viewModel)
                                    Screen.Rules -> EscalationRulesScreen(viewModel = viewModel)
                                    Screen.Config -> PlaybookConfigScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
        viewModel.fetchRecommendations()
    }
}
