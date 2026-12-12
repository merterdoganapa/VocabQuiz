package com.mea.feature_auth.ui

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.breathe
import com.mea.core_ui.components.floatY
import com.mea.core_ui.components.ambientBackground
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.Mascot
import androidx.compose.material3.Snackbar
import com.mea.core_ui.components.LexiconLoading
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.mea.core_ui.components.TactileBox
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

    val context = LocalContext.current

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
        onGoogleSignIn = { viewModel.onGoogleSignInClick(context) },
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
                .ambientBackground()
                .padding(padding)
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            HeroBird()

            Spacer(Modifier.height(Spacing.xl))

            Text(
                text = stringResource(CoreR.string.welcome_to_vocabquiz),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.staggeredEntrance(2, "login-title"),
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = stringResource(CoreR.string.turn_words_into_knowledge_let_s_get_started),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.staggeredEntrance(3, "login-sub"),
            )

            Spacer(Modifier.height(Spacing.xl))

            Box(Modifier.height(60.dp).staggeredEntrance(5, "login-google"), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
                } else {
                    GoogleSignInButton(onClick = onGoogleSignIn)
                }
            }

            Spacer(Modifier.height(Spacing.lg))

            val uriHandler = LocalUriHandler.current
            val privacyUrl = stringResource(CoreR.string.privacy_policy_url)
            // Only the policy's name looks like a link; the whole line stays tappable.
            val linkText = stringResource(CoreR.string.privacy_policy_in_terms)
            val terms = stringResource(CoreR.string.terms_and_privacy_desc, linkText)
            val linkStyle = SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
            )
            Text(
                text = buildAnnotatedString {
                    append(terms)
                    val start = terms.indexOf(linkText)
                    if (start >= 0) addStyle(linkStyle, start, start + linkText.length)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable { uriHandler.openUri(privacyUrl) }.padding(Spacing.xs),
            )
        }
    }
}

/** Lexi surrounded by floating words: the app says what it does before any text is read. */
@Composable
private fun HeroBird() {
    val lexicon = LexiconTheme.colors
    Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(230.dp).breathe(0.05f).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), CircleShape))
        Box(Modifier.size(170.dp).breathe(0.08f).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f), CircleShape))
        Mascot(MascotMood.Cheer, Modifier.staggeredEntrance(0, "login-bird"), size = 170.dp)
        WordBubble("hello", "merhaba", lexicon.accentQuiz, Modifier.align(Alignment.TopStart).padding(top = 18.dp), 0f)
        WordBubble("book", "kitap", lexicon.accentMatch, Modifier.align(Alignment.TopEnd).padding(top = 44.dp), 0.3f)
        WordBubble("dream", "hayal", lexicon.accentSpell, Modifier.align(Alignment.BottomStart).padding(bottom = 30.dp), 0.6f)
        WordBubble("sun", "güneş", lexicon.accentReview, Modifier.align(Alignment.BottomEnd).padding(bottom = 12.dp), 0.85f)
    }
}

@Composable
private fun WordBubble(word: String, meaning: String, color: Color, modifier: Modifier, phase: Float) {
    TactileBox(
        modifier = modifier.floatY(amplitude = 8f, phase = phase),
        shape = MaterialTheme.shapes.medium,
        container = color,
        edgeColor = color.edge(0.35f),
        borderColor = null,
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(word, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(meaning, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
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
