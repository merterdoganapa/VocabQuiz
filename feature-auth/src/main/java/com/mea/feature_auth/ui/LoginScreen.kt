package com.mea.feature_auth.ui

import androidx.compose.material3.Snackbar
import com.mea.core_ui.components.LexiconLoading
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.edge
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mea.core_data.R as CoreR
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import com.mea.feature_auth.R

const val LOGIN_ROUTE = "login"
private const val ARG_IS_LOGOUT = "isLogout"
const val LOGIN_ROUTE_PATTERN = "$LOGIN_ROUTE?$ARG_IS_LOGOUT={$ARG_IS_LOGOUT}"

fun loginRoute(isLogout: Boolean = false) = "$LOGIN_ROUTE?$ARG_IS_LOGOUT=$isLogout"

fun NavGraphBuilder.loginScreen(onLoginSuccess: () -> Unit) {
    composable(
        route = LOGIN_ROUTE_PATTERN,
        arguments = listOf(
            navArgument(ARG_IS_LOGOUT) {
                type = NavType.BoolType
                defaultValue = false
            },
        ),
    ) { entry ->
        LoginRoute(
            isLogout = entry.arguments?.getBoolean(ARG_IS_LOGOUT) ?: false,
            onLoginSuccess = onLoginSuccess,
        )
    }
}

@Composable
fun LoginRoute(
    isLogout: Boolean,
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnLoginSuccess = rememberUpdatedState(onLoginSuccess)
    val snackbarHostState = remember { SnackbarHostState() }

    val signInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            viewModel.onSignInResult(result.data)
        }
    }

    LaunchedEffect(isLogout) {
        if (isLogout) viewModel.signOut() else viewModel.checkExistingSession()
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is LoginUiState.Success -> latestOnLoginSuccess.value()
            is LoginUiState.Error -> snackbarHostState.showSnackbar(state.message)
            else -> Unit
        }
    }

    LoginScreen(
        isLoading = uiState is LoginUiState.Loading,
        snackbarHostState = snackbarHostState,
        onGoogleSignIn = { viewModel.onGoogleSignInClick { sender ->
            signInLauncher.launch(IntentSenderRequest.Builder(sender).build())
        } },
    )
}

@Composable
fun LoginScreen(
    isLoading: Boolean,
    snackbarHostState: SnackbarHostState,
    onGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    data,
                    shape = MaterialTheme.shapes.large,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // The illustration has a white background, so it always sits on a white card.
            TactileBox(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                container = Color.White,
                edgeColor = MaterialTheme.colorScheme.outlineVariant,
            ) {
                Image(
                    painter = painterResource(R.drawable.welcoming_page),
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(Spacing.xl))

            Text(
                text = stringResource(CoreR.string.welcome_to_vocabquiz),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = stringResource(CoreR.string.turn_words_into_knowledge_let_s_get_started),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(Spacing.xl))

            Box(Modifier.height(60.dp), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
                } else {
                    GoogleSignInButton(onClick = onGoogleSignIn)
                }
            }

            Spacer(Modifier.height(Spacing.sm))

            // Email sign-in is not wired to a backend flow yet (same as before the migration).
            EmailSignInButton(onClick = {})

            Spacer(Modifier.height(Spacing.lg))

            Text(
                text = stringResource(CoreR.string.terms_and_privacy_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EmailSignInButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TactileBox(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        container = MaterialTheme.colorScheme.primary,
        edgeColor = MaterialTheme.colorScheme.primary.edge(),
        borderColor = null,
    ) {
        Row(
            Modifier.fillMaxWidth().height(52.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Email,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = stringResource(CoreR.string.sign_in_with_email),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun GoogleSignInButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TactileBox(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        container = MaterialTheme.colorScheme.surface,
        edgeColor = MaterialTheme.colorScheme.outlineVariant,
    ) {
        Row(
            Modifier.fillMaxWidth().height(52.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The Google "G" is drawn on a white chip so it stays legible in dark theme.
            Box(
                Modifier
                    .size(28.dp)
                    .background(Color.White, MaterialTheme.shapes.extraSmall),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_google),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.size(12.dp))
            Text(
                text = stringResource(CoreR.string.sign_in_with_google),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginPreview() = LexiconTheme {
    LoginScreen(isLoading = false, snackbarHostState = remember { SnackbarHostState() }, onGoogleSignIn = {})
}

@Preview(showBackground = true)
@Composable
private fun LoginLoadingPreview() = LexiconTheme {
    LoginScreen(isLoading = true, snackbarHostState = remember { SnackbarHostState() }, onGoogleSignIn = {})
}
