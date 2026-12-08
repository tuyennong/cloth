package com.aifashionstylist.feature.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aifashionstylist.core.ui.LocalAppContainer
import com.aifashionstylist.core.ui.components.PrimaryAction
import com.aifashionstylist.core.ui.components.SecondaryAction
import com.aifashionstylist.core.ui.theme.Cream
import com.aifashionstylist.core.ui.theme.SoftPink
import com.aifashionstylist.feature.onboarding.OnboardingFlow
import com.aifashionstylist.navigation.MainShell

@Composable
fun AppRoot() {
    val container = LocalAppContainer.current
    val viewModel: AppViewModel = viewModel(
        factory = viewModelFactory { initializer { AppViewModel(container) } }
    )
    val state by viewModel.state.collectAsState()

    when (val current = state) {
        SessionState.Loading -> SplashPane()
        SessionState.Onboarding -> OnboardingFlow(onFinished = viewModel::onOnboardingFinished)
        SessionState.Ready -> MainShell(onSignOut = viewModel::signOut)
        is SessionState.Failed -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌷", fontSize = 52.sp)
                Spacer(Modifier.height(14.dp))
                Text(
                    "Can't reach your stylist",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    current.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))
                PrimaryAction(text = "Try again", onClick = viewModel::restore)
                Spacer(Modifier.height(10.dp))
                SecondaryAction(text = "Start a new guest profile", onClick = viewModel::resetSession)
            }
        }
    }
}

@Composable
private fun SplashPane() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Cream, SoftPink.copy(alpha = 0.55f), Cream))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("👗", fontSize = 66.sp)
            Spacer(Modifier.height(14.dp))
            Text(
                "AI Fashion Stylist",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Cute looks, styled around your day",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.5.dp,
            )
        }
    }
}
