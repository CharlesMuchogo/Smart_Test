package com.charlesmuchogo.research.presentation.authentication.forgotPassword

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.charlesmuchogo.research.R
import com.charlesmuchogo.research.navController
import com.charlesmuchogo.research.presentation.authentication.AuthField
import com.charlesmuchogo.research.presentation.authentication.AuthHeader
import com.charlesmuchogo.research.presentation.authentication.AuthPrimaryButton
import com.charlesmuchogo.research.presentation.authentication.authHeroColors
import kotlinx.coroutines.delay

private const val RESEND_COOLDOWN_SECONDS = 30

@Composable
fun ForgotPasswordRoot() {
    val viewmodel = hiltViewModel<ForgotPasswordViewmodel>()
    val state by viewmodel.state.collectAsStateWithLifecycle()

    ForgotPasswordScreen(
        state = state,
        onAction = viewmodel::onAction,
    )
}

@Composable
fun ForgotPasswordScreen(
    modifier: Modifier = Modifier,
    state: ForgotPasswordState,
    onAction: (ForgotPasswordAction) -> Unit,
) {
    val (_, onHero) = authHeroColors()
    val sent = state.hasSubmittedEmail

    BackHandler(enabled = sent) { onAction(ForgotPasswordAction.OnChangeEmail) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        AuthHeader(
            title = stringResource(if (sent) R.string.check_your_inbox else R.string.reset_password_title),
            subtitle = if (sent) {
                stringResource(R.string.reset_link_sent_to, state.email.trim())
            } else {
                stringResource(R.string.reset_password_subtitle)
            },
            topBar = {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (sent) onAction(ForgotPasswordAction.OnChangeEmail) else navController.popBackStack()
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = onHero.copy(alpha = 0.18f),
                            contentColor = onHero,
                        ),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            },
        )

        AnimatedContent(
            targetState = sent,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "forgotPasswordStep",
        ) { isSent ->
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (isSent) {
                    EmailSentContent(state = state, onAction = onAction)
                } else {
                    RequestLinkContent(state = state, onAction = onAction)
                }

                BackToLoginRow()
            }
        }
    }
}

@Composable
private fun RequestLinkContent(
    state: ForgotPasswordState,
    onAction: (ForgotPasswordAction) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onAction(ForgotPasswordAction.OnSubmit)
    }

    AuthField(
        label = stringResource(R.string.email),
        placeholder = stringResource(R.string.placeholder_email),
        value = state.email,
        onValueChange = { onAction(ForgotPasswordAction.OnUpdateEmail(it)) },
        leadingIcon = Icons.Outlined.Mail,
        error = state.emailError,
        keyboardType = KeyboardType.Email,
        imeAction = ImeAction.Send,
        onImeAction = submit,
    )

    AuthPrimaryButton(
        text = stringResource(R.string.send_reset_link),
        loading = state.isSubmittingEmail,
        enabled = state.email.isNotBlank(),
        onClick = submit,
    )
}

@Composable
private fun EmailSentContent(
    state: ForgotPasswordState,
    onAction: (ForgotPasswordAction) -> Unit,
) {
    val context = LocalContext.current
    val noEmailApp = stringResource(R.string.no_email_app)
    var secondsLeft by rememberSaveable { mutableIntStateOf(RESEND_COOLDOWN_SECONDS) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1_000)
            secondsLeft--
        }
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.MarkEmailRead,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp),
            )
        }
    }

    AuthPrimaryButton(
        text = stringResource(R.string.open_email_app),
        loading = false,
        onClick = {
            val intent = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_APP_EMAIL)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
                .onFailure { Toast.makeText(context, noEmailApp, Toast.LENGTH_SHORT).show() }
        },
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.didnt_get_email),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        TextButton(
            enabled = secondsLeft == 0 && !state.isSubmittingEmail,
            onClick = {
                onAction(ForgotPasswordAction.OnSubmit)
                secondsLeft = RESEND_COOLDOWN_SECONDS
            },
        ) {
            Text(
                text = if (secondsLeft > 0) {
                    stringResource(R.string.resend_link_in, secondsLeft)
                } else {
                    stringResource(R.string.resend_link)
                },
                fontWeight = FontWeight.Bold,
            )
        }
        TextButton(onClick = { onAction(ForgotPasswordAction.OnChangeEmail) }) {
            Text(stringResource(R.string.use_different_email), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun BackToLoginRow() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.remember_password),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = { navController.popBackStack() }) {
            Text(stringResource(R.string.log_in), fontWeight = FontWeight.Bold)
        }
    }
}
