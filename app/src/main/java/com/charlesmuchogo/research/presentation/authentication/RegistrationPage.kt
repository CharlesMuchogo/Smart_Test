package com.charlesmuchogo.research.presentation.authentication

import androidx.compose.foundation.layout.Arrangement
import com.joelkanyi.jcomposecountrycodepicker.component.rememberKomposeCountryCodePickerState
import com.joelkanyi.jcomposecountrycodepicker.component.KomposeCountryCodePicker
import androidx.compose.runtime.remember
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.charlesmuchogo.research.R
import com.charlesmuchogo.research.domain.actions.LoginAction
import com.charlesmuchogo.research.domain.viewmodels.AuthenticationViewModel
import com.charlesmuchogo.research.navigation.LoginPage
import com.charlesmuchogo.research.navigation.RegistrationPage
import com.charlesmuchogo.research.presentation.authentication.login.LoginViewModel
import com.charlesmuchogo.research.presentation.utils.PRIVACY_POLICY_URL
import com.charlesmuchogo.research.presentation.utils.ResultStatus
import com.charlesmuchogo.research.presentation.utils.TERMS_AND_CONDITIONS_URL
import com.charlesmuchogo.research.presentation.utils.getDeviceCountry
import com.charlesmuchogo.research.presentation.utils.openInAppBrowser
import com.mmk.kmpauth.google.GoogleButtonUiContainer
import com.charlesmuchogo.research.presentation.authentication.login.LoginAction as GoogleLoginAction

@Composable
fun RegistrationScreen(modifier: Modifier = Modifier, navController: NavController) {
    val authenticationViewModel = hiltViewModel<AuthenticationViewModel>()
    val googleViewModel = hiltViewModel<LoginViewModel>()
    val registrationStatus by authenticationViewModel.registrationStatus.collectAsState()
    val googleState by googleViewModel.state.collectAsStateWithLifecycle()
    val state = authenticationViewModel.loginPageState
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val (_, onHero) = authHeroColors()
    val googleError = stringResource(R.string.google_sign_in_failed)
    val onAction = authenticationViewModel::onAction

    val deviceCountry = remember { getDeviceCountry(context).takeIf { it.length == 2 } }
    val phonePicker = rememberKomposeCountryCodePickerState(defaultCountryCode = deviceCountry)
    val selectedCountry = phonePicker.selectedCountry

    LaunchedEffect(Unit) {
        deviceCountry?.let {
            onAction(LoginAction.OnCountryChange(it))
            googleViewModel.onAction(GoogleLoginAction.OnCountryChange(it))
        }
    }

    LaunchedEffect(state.phoneNumber, selectedCountry) {
        val localDigits = state.phoneNumber.filter { it.isDigit() }.trimStart('0')
        val fullNumber = if (localDigits.isEmpty()) "" else selectedCountry.phoneNoCode + localDigits
        onAction(
            LoginAction.OnPhoneValidityChange(
                fullNumber = fullNumber,
                isValid = fullNumber.isNotEmpty() && phonePicker.isPhoneNumberValid(fullNumber),
            ),
        )
    }

    val submit = {
        focusManager.clearFocus()
        onAction(LoginAction.OnSignup)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        AuthHeader(
            title = stringResource(R.string.create_your_account),
            subtitle = stringResource(R.string.signup_subtitle),
            topBar = {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = onHero.copy(alpha = 0.18f),
                            contentColor = onHero,
                        ),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.step_of, 1, 2),
                        modifier = Modifier.padding(end = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = onHero.copy(alpha = 0.9f),
                    )
                }
            },
            footer = { AuthProgress(step = 1, total = 2) },
        )

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AuthField(
                    label = stringResource(R.string.first_name),
                    placeholder = stringResource(R.string.placeholder_first_name),
                    value = state.firstName,
                    onValueChange = { onAction(LoginAction.OnFirstNameChange(it)) },
                    modifier = Modifier.weight(1f),
                    error = state.firstNameError,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Next) },
                )
                AuthField(
                    label = stringResource(R.string.last_name),
                    placeholder = stringResource(R.string.placeholder_last_name),
                    value = state.lastname,
                    onValueChange = { onAction(LoginAction.OnLastNameChange(it)) },
                    modifier = Modifier.weight(1f),
                    error = state.lastnameError,
                    onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                )
            }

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
                FieldLabel(label = stringResource(R.string.phone_number))
                KomposeCountryCodePicker(
                    state = phonePicker,
                    text = state.phoneNumber,
                    onValueChange = { onAction(LoginAction.OnPhoneNumberChange(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    error = state.phoneNumberError != null,
                    shape = FieldShape,
                    colors = authFieldColors(),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                )
                state.phoneNumberError?.let { FieldError(it) }
            }

            AuthField(
                label = stringResource(R.string.password),
                placeholder = stringResource(R.string.placeholder_new_password),
                value = state.password,
                onValueChange = { onAction(LoginAction.OnPasswordChange(it)) },
                leadingIcon = Icons.Outlined.Lock,
                error = state.passwordError,
                keyboardType = KeyboardType.Password,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                isPassword = true,
                showPassword = state.showPassword,
                onTogglePassword = { onAction(LoginAction.OnShowPasswordChange(!state.showPassword)) },
            )

            AuthField(
                label = stringResource(R.string.confirm_password),
                placeholder = stringResource(R.string.placeholder_confirm_password),
                value = state.confirmPassword,
                onValueChange = { onAction(LoginAction.OnConfirmPasswordChange(it)) },
                leadingIcon = Icons.Outlined.Lock,
                error = state.confirmPasswordError,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onImeAction = { focusManager.clearFocus() },
                isPassword = true,
                showPassword = state.showPassword,
                onTogglePassword = { onAction(LoginAction.OnShowPasswordChange(!state.showPassword)) },
            )

            TermsRow(
                checked = state.termsAndConditions,
                onCheckedChange = { onAction(LoginAction.OnTermsAndConditionsChange(agree = it)) },
                onOpenTerms = { openInAppBrowser(context = context, url = TERMS_AND_CONDITIONS_URL) },
                onOpenPrivacy = { openInAppBrowser(context = context, url = PRIVACY_POLICY_URL) },
            )

            registrationStatus.message?.takeIf { it.isNotBlank() }?.let { FieldError(it) }

            AuthPrimaryButton(
                text = stringResource(R.string.create_account),
                loading = registrationStatus.status == ResultStatus.LOADING,
                enabled = state.termsAndConditions,
                onClick = submit,
            )

            OrDivider()

            GoogleButtonUiContainer(
                filterByAuthorizedAccounts = false,
                onGoogleSignInResult = { googleUser ->
                    googleViewModel.onAction(GoogleLoginAction.OnGoogleLoadingChange(false))
                    if (googleUser == null) {
                        googleViewModel.onAction(GoogleLoginAction.OnGoogleErrorChange(googleError))
                    } else {
                        googleViewModel.onAction(GoogleLoginAction.OnGoogleLogin(googleUser.idToken))
                    }
                },
            ) {
                GoogleAuthButton(
                    text = stringResource(R.string.sign_up_with_google),
                    loading = googleState.isLoadingGoogleUsers || googleState.isLoggingIn,
                    onClick = {
                        googleViewModel.onAction(GoogleLoginAction.OnGoogleLoadingChange(true))
                        this.onClick()
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.have_an_account),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = {
                    if (!navController.popBackStack(LoginPage, inclusive = false)) {
                        navController.navigate(LoginPage) { popUpTo<RegistrationPage> { inclusive = true } }
                    }
                }) {
                    Text(stringResource(R.string.log_in), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TermsRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    val terms = stringResource(R.string.terms)
    val privacy = stringResource(R.string.privacy_policy)
    val sentence = stringResource(R.string.agree_terms_privacy, terms, privacy)
    val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold))
    val text = buildAnnotatedString {
        val termsStart = sentence.indexOf(terms)
        val privacyStart = sentence.indexOf(privacy)
        var cursor = 0
        listOf(
            Triple(termsStart, terms, onOpenTerms),
            Triple(privacyStart, privacy, onOpenPrivacy),
        ).filter { it.first >= 0 }.sortedBy { it.first }.forEach { (start, label, open) ->
            append(sentence.substring(cursor, start))
            withLink(LinkAnnotation.Clickable(tag = label, styles = linkStyle) { open() }) { append(label) }
            cursor = start + label.length
        }
        append(sentence.substring(cursor))
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
