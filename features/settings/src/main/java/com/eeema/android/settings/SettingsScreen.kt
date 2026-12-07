package com.eeema.android.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eeema.android.components.effect.LaunchEffectHandler
import com.eeema.android.theme.SavingsTheme
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val viewModel = koinViewModel<SettingsViewModel>()
    SettingsContent(
        state = viewModel.state.collectAsStateWithLifecycle().value,
        onClose = onClose,
        onLogout = viewModel::onLogout,
        onConsumeEffect = viewModel::onConsumeEffect,
        onLoggedOut = onLoggedOut,
    )
}

@Suppress("FunctionNaming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onClose: () -> Unit,
    onLogout: () -> Unit,
    onConsumeEffect: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Close",
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .consumeWindowInsets(innerPadding),
        ) {
            Text("Settings Screen")
            Spacer(modifier = Modifier.weight(1f))
            TextButton(
                onClick = onLogout,
                enabled = !state.isLoading,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(stringResource(R.string.settings_logout))
            }
        }
    }
    LaunchEffectHandler(
        state.effect,
        onEffect = {
            when (it) {
                is SettingsUiEffect.NavigateToSignIn -> onLoggedOut()

                is SettingsUiEffect.ShowError -> scope.launch {
                    snackbarHostState.showSnackbar(context.getString(it.messageRes))
                }

                else -> Unit
            }
        },
        onConsumeEffect = onConsumeEffect,
    )
}

@PreviewLightDark
@Composable
private fun Preview() {
    SavingsTheme {
        SettingsContent(
            state = SettingsUiState(),
            onClose = {},
            onLogout = {},
            onConsumeEffect = {},
            onLoggedOut = {},
        )
    }
}
