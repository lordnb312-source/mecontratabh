package com.brener.mecontratabh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.brener.mecontratabh.presentation.AlertsScreen
import com.brener.mecontratabh.presentation.AppViewModel
import com.brener.mecontratabh.presentation.FeedScreen
import com.brener.mecontratabh.presentation.MapScreen
import com.brener.mecontratabh.presentation.ProfileScreen
import com.brener.mecontratabh.presentation.ResumeScreen
import com.brener.mecontratabh.presentation.SourcesScreen
import com.brener.mecontratabh.presentation.MeContrataBHTheme
import com.brener.mecontratabh.work.Notifications

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifications.ensureChannel(this)
        setContent {
            MeContrataBHTheme {
                MeContrataBHApp()
            }
        }
    }
}

private enum class Tab(val label: String) {
    VAGAS("Vagas"),
    MAPA("Mapa"),
    CURRICULO("Currículo"),
    PERFIL("Perfil"),
    ALERTAS("Alertas"),
    MAIS("Mais")
}

@Composable
fun MeContrataBHApp(viewModel: AppViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var tab by remember { mutableStateOf(Tab.VAGAS) }

    if (!state.profileLoaded) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (!state.profile.onboardingDone) {
        ProfileScreen(
            initial = state.profile,
            isOnboarding = true,
            onSave = { profile ->
                viewModel.saveProfile(profile)
                tab = Tab.VAGAS
            }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(item.label.take(1)) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                Tab.VAGAS -> FeedScreen(state, viewModel, onOpenPremium = { tab = Tab.MAIS })
                Tab.MAPA -> MapScreen(state, viewModel)
                Tab.PERFIL -> ProfileScreen(
                    initial = state.profile,
                    isOnboarding = false,
                    onSave = { viewModel.saveProfile(it) }
                )
                Tab.CURRICULO -> ResumeScreen(
                    state, viewModel, onOpenPremium = { tab = Tab.MAIS }
                )
                Tab.ALERTAS -> AlertsScreen(state, viewModel)
                Tab.MAIS -> SourcesScreen(state, viewModel)
            }
        }
    }
}
