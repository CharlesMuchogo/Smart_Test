package com.charlesmuchogo.research.presentation.authentication.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.charlesmuchogo.research.R
import com.charlesmuchogo.research.domain.states.LoginState
import com.charlesmuchogo.research.navController
import com.charlesmuchogo.research.navigation.ForgotPasswordPage
import com.charlesmuchogo.research.navigation.HomePage
import com.charlesmuchogo.research.navigation.RegistrationPage
import com.charlesmuchogo.research.presentation.authentication.AuthBrand
import com.charlesmuchogo.research.presentation.authentication.AuthField
import com.charlesmuchogo.research.presentation.authentication.AuthHeader
import com.charlesmuchogo.research.presentation.authentication.AuthPrimaryButton
import com.charlesmuchogo.research.presentation.authentication.FieldError
import com.charlesmuchogo.research.presentation.authentication.GoogleAuthButton
import com.charlesmuchogo.research.presentation.authentication.OrDivider
import com.charlesmuchogo.research.presentation.authentication.authHeroColors
import com.charlesmuchogo.research.presentation.utils.getDeviceCountry
import com.mmk.kmpauth.google.GoogleButtonUiContainer

@Composable
fun LoginRoot() {
    val loginViewModel = hiltViewModel<LoginViewModel>()
    val loginPageState by loginViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val country = getDeviceCountry(context)
        loginViewModel.onAction(LoginAction.OnCountryChange(country))
    }

    LoginScreen(
        state = loginPageState,
        onAction = loginViewModel::onAction,
    )
}

@Composable
fun LoginScreen(modifier: Modifier = Modifier, state: LoginState, onAction: (LoginAction) -> Unit) {
    val focusManager = LocalFocusManager.current
    val (_, onHero) = authHeroColors()
    val googleError = stringResource(R.string.google_sign_in_failed)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        AuthHeader(
            title = stringResource(R.string.welcome_back),
            subtitle = stringResource(R.string.login_subtitle),
            topBar = {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) { AuthBrand() }
                    TextButton(onClick = {
                        if (!navController.popBackStack()) navController.navigate(HomePage)
                    }) {
                        Text(
                            text = stringResource(R.string.skip_for_now),
                            color = onHero.copy(alpha = 0.92f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AuthField(
                label = stringResource(R.string.email),
                placeholder = stringResource(R.string.placeholder_email),
                value = state.email,
                onValueChange = { onAction(LoginAction.OnEmailChange(it)) },
                leadingIcon = Icons.Outlined.Mail,
                error = state.emailError,
                keyboardType = KeyboardType.Email,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AuthField(
                    label = stringResource(R.string.password),
                    placeholder = stringResource(R.string.placeholder_password),
                    value = state.password,
                    onValueChange = { onAction(LoginAction.OnPasswordChange(it)) },
                    leadingIcon = Icons.Outlined.Lock,
                    error = state.passwordError,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    onImeAction = {
                        focusManager.clearFocus()
                        onAction(LoginAction.OnLogin)
                    },
                    isPassword = true,
                    showPassword = state.showPassword,
                    onTogglePassword = { onAction(LoginAction.OnShowPasswordChange(!state.showPassword)) },
                )
                state.message?.takeIf { it.isNotBlank() }?.let { FieldError(it) }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AuthPrimaryButton(
                    text = stringResource(R.string.log_in),
                    loading = state.isLoggingIn && !state.isLoadingGoogleUsers,
                    onClick = {
                        focusManager.clearFocus()
                        onAction(LoginAction.OnLogin)
                    },
                )
                TextButton(onClick = { navController.navigate(ForgotPasswordPage) }) {
                    Text(stringResource(R.string.forgot_password), fontWeight = FontWeight.SemiBold)
                }
            }

            OrDivider()

            GoogleButtonUiContainer(
                filterByAuthorizedAccounts = false,
                onGoogleSignInResult = { googleUser ->
                    onAction(LoginAction.OnGoogleLoadingChange(false))
                    if (googleUser == null) {
                        onAction(LoginAction.OnGoogleErrorChange(googleError))
                    } else {
                        onAction(LoginAction.OnGoogleLogin(googleUser.idToken))
                    }
                },
            ) {
                GoogleAuthButton(
                    text = stringResource(R.string.continue_with_google),
                    loading = state.isLoadingGoogleUsers,
                    onClick = {
                        onAction(LoginAction.OnGoogleLoadingChange(true))
                        this.onClick()
                    },
                )
            }

            PrivacyNote()

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.new_to_smarttest),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { navController.navigate(RegistrationPage) }) {
                    Text(stringResource(R.string.create_an_account), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PrivacyNote() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(R.string.privacy_note),
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
