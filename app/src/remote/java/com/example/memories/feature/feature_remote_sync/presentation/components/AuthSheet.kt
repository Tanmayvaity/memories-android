package com.example.memories.feature.feature_remote_sync.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memories.R
import com.example.memories.core.util.noRippleClickable
import com.example.memories.feature.feature_feed.presentation.history.components.AnimatedSegmentedRow
import com.example.memories.feature.feature_remote_sync.domain.model.SocialProvider
import com.example.memories.feature.feature_remote_sync.presentation.AuthMode
import com.example.memories.ui.theme.MemoriesTheme

private const val MIN_PASSWORD_LENGTH = 8
private const val PASSWORD_LENGTH_HINT = "Use at least $MIN_PASSWORD_LENGTH characters"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthSheet(
    authMode: AuthMode = AuthMode.LOGIN,
    onAuthModeChange: (AuthMode) -> Unit = {},
    isLoading: Boolean = false,
    // Sign-in rejected with wrong email or password: the password goes red until either field is edited.
    isCredentialsError: Boolean = false,
    onCredentialsErrorCleared: () -> Unit = {},
    onSubmit: (mode: AuthMode, email: String, password: String) -> Unit = { _, _, _ -> },
    onSocialSignIn: (SocialProvider) -> Unit = {},
    onForgotPassword: () -> Unit = {},
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var isPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }

    val indicatorPosition by animateFloatAsState(
        targetValue = authMode.ordinal.toFloat(),
        label = "authModeIndicator"
    )

    val emailError = remember(email, hasSubmitted) {
        if (!hasSubmitted) null
        else when {
            email.isBlank() -> "Enter your email"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                "Enter a valid email address"

            else -> null
        }
    }
    val passwordError = remember(password, hasSubmitted, authMode) {
        if (!hasSubmitted) null
        else when {
            password.isBlank() -> "Enter your password"
            authMode == AuthMode.REGISTER && password.length < MIN_PASSWORD_LENGTH ->
                PASSWORD_LENGTH_HINT

            else -> null
        }
    }
    val confirmPasswordError = remember(password, confirmPassword, hasSubmitted, authMode) {
        if (!hasSubmitted || authMode != AuthMode.REGISTER) null
        else if (confirmPassword != password) "Passwords don't match" else null
    }

    val hasErrors = emailError != null || passwordError != null || confirmPasswordError != null

    RemoteSyncSheet(onDismiss = onDismiss, sheetState = sheetState) {
        AnimatedSegmentedRow(
            selectedIndex = authMode.ordinal,
            options = AuthMode.entries.map { it.label },
            onSelect = { index ->
                if (!isLoading) {
                    onAuthModeChange(AuthMode.entries[index])
                    hasSubmitted = false
                }
            },
            pagerPosition = indicatorPosition,
            modifier = Modifier.fillMaxWidth()
        )

        SheetTextField(
            label = "Email",
            value = email,
            onValueChange = {
                email = it
                onCredentialsErrorCleared()
            },
            enabled = !isLoading,
            isError = emailError != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.padding(top = 4.dp)
        )
        emailError?.let { FieldError(text = it) }

        PasswordField(
            value = password,
            onValueChange = {
                password = it
                onCredentialsErrorCleared()
            },
            label = "Password",
            enabled = !isLoading,
            isVisible = isPasswordVisible,
            onVisibilityToggle = { isPasswordVisible = !isPasswordVisible },
            errorMessage = passwordError
                ?: if (isCredentialsError) "Incorrect email or password" else null,
            hint = if (authMode == AuthMode.REGISTER) PASSWORD_LENGTH_HINT else null,
            imeAction = if (authMode == AuthMode.REGISTER) ImeAction.Next else ImeAction.Done
        )

        AnimatedContent(
            targetState = authMode,
            transitionSpec = {
                val fade = fadeIn(tween(durationMillis = 150, delayMillis = 100)) togetherWith
                        fadeOut(tween(durationMillis = 100))
                fade.using(SizeTransform(clip = false) { _, _ -> tween(durationMillis = 250) })
            },
            label = "authModeFields"
        ) { targetMode ->
            Column(modifier = Modifier.fillMaxWidth()) {
                when (targetMode) {
                    AuthMode.REGISTER -> PasswordField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = "Confirm password",
                        enabled = !isLoading,
                        isVisible = isPasswordVisible,
                        onVisibilityToggle = { isPasswordVisible = !isPasswordVisible },
                        errorMessage = confirmPasswordError,
                        imeAction = ImeAction.Done
                    )

                    AuthMode.LOGIN -> Text(
                        text = "Forgot password?",
                        fontSize = 13.sp,
                        letterSpacing = 0.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .noRippleClickable(onClick = onForgotPassword)
                            .padding(horizontal = 2.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Button(
            onClick = {
                hasSubmitted = true
                val trimmedEmail = email.trim()
                val isValid = trimmedEmail.isNotBlank() &&
                        android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() &&
                        password.isNotBlank() &&
                        (authMode == AuthMode.LOGIN || password.length >= MIN_PASSWORD_LENGTH) &&
                        (authMode == AuthMode.LOGIN || confirmPassword == password)
                if (isValid) onSubmit(authMode, trimmedEmail, password)
            },
            enabled = !isLoading && !hasErrors,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(text = authMode.label, fontWeight = FontWeight.SemiBold)
            }
        }

        AnimatedVisibility(visible = authMode == AuthMode.LOGIN) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LabelledDivider(
                    label = "or continue with",
                    modifier = Modifier.padding(top = 20.dp, bottom = 6.dp)
                )
                SocialProvider.entries.forEach { provider ->
                    SocialSignInButton(
                        provider = provider,
                        enabled = !isLoading,
                        onClick = { onSocialSignIn(provider) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    isVisible: Boolean,
    onVisibilityToggle: () -> Unit,
    errorMessage: String?,
    imeAction: ImeAction,
    hint: String? = null,
) {
    Column {
        SheetTextField(
            label = label,
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            isError = errorMessage != null,
            visualTransformation = if (isVisible) VisualTransformation.None
            else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction
            ),
            trailingIcon = {
                IconButton(onClick = onVisibilityToggle) {
                    Icon(
                        painter = painterResource(
                            if (isVisible) R.drawable.ic_not_hidden else R.drawable.ic_hidden
                        ),
                        contentDescription = if (isVisible) "Hide password" else "Show password",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )
        if (errorMessage != null) {
            FieldError(text = errorMessage)
        } else if (hint != null) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, top = 9.dp)
            )
        }
    }
}

@Composable
private fun LabelledDivider(label: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(color = colors.outline, modifier = Modifier.weight(1f))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
        HorizontalDivider(color = colors.outline, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SocialSignInButton(
    provider: SocialProvider,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surfaceContainerLow,
            contentColor = colors.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Icon(
            painter = painterResource(provider.iconRes),
            contentDescription = null,
            tint = if (provider.tintWithTheme) LocalContentColor.current else Color.Unspecified,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = provider.displayName,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun AuthSheetLoginPreview() {
    MemoriesTheme {
        AuthSheet(
            authMode = AuthMode.LOGIN,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun AuthSheetCredentialsErrorPreview() {
    MemoriesTheme {
        AuthSheet(
            authMode = AuthMode.LOGIN,
            isCredentialsError = true,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun AuthSheetRegisterPreview() {
    MemoriesTheme {
        AuthSheet(
            authMode = AuthMode.REGISTER,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        )
    }
}
