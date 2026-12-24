package com.autiroutine.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.autiroutine.app.domain.AuthValidator
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onGoLogin: () -> Unit,
    onBack: () -> Unit,
    onRegister: suspend (String, String, String) -> Result<Unit>
) {
    val c = AppTheme.colors
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    AppScaffold(title = "Create Parent Account", subtitle = "Your family's calm space", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(8.dp))
            Text("Register", style = MaterialTheme.typography.headlineMedium, color = c.text)
            Text("Set up a secure account to manage your child's visual routines.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
            error?.let { ErrorBanner(it) { error = null } }

            OutlinedTextField(fullName, { fullName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Full name") }, singleLine = true, shape = RoundedCornerShape(16.dp))
            OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(confirm, { confirm = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Confirm password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(16.dp))

            Spacer(Modifier.height(6.dp))
            PrimaryButton(
                text = if (loading) "Creating account…" else "Create Account",
                enabled = !loading,
                onClick = {
                    val validation = AuthValidator.validateRegistration(fullName, email, password, confirm)
                    if (validation != null) { error = validation; return@PrimaryButton }
                    loading = true
                    error = null
                }
            )

            LaunchedEffect(loading) {
                if (!loading) return@LaunchedEffect
                val result = onRegister(fullName, email, password)
                loading = false
                result.onSuccess { onRegistered() }.onFailure { error = it.message ?: "Could not create account." }
            }

            TextButton(onClick = onGoLogin) { Text("Already have an account? Log in", color = c.primaryDark) }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onGoRegister: () -> Unit,
    onGoReset: () -> Unit,
    onBack: () -> Unit,
    onLogin: suspend (String, String) -> Result<Unit>
) {
    val c = AppTheme.colors
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    AppScaffold(title = "Welcome Back", subtitle = "Log in to your family space", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(16.dp))
            AutiroutineLogo(Modifier.align(Alignment.CenterHorizontally))
            Text("Log in", style = MaterialTheme.typography.headlineMedium, color = c.text)
            error?.let { ErrorBanner(it) { error = null } }

            OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(16.dp))
            OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(16.dp))

            TextButton(onClick = onGoReset) { Text("Forgot password?", color = c.primaryDark) }

            PrimaryButton(
                text = if (loading) "Logging in…" else "Log In",
                enabled = !loading,
                onClick = {
                    val validation = AuthValidator.validateLogin(email, password)
                    if (validation != null) { error = validation; return@PrimaryButton }
                    loading = true
                    error = null
                }
            )
            LaunchedEffect(loading) {
                if (!loading) return@LaunchedEffect
                val result = onLogin(email, password)
                loading = false
                result.onSuccess { onLoggedIn() }.onFailure { error = it.message ?: "Login failed." }
            }

            SecondaryButton("Create a Parent Account", onClick = onGoRegister, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun ResetPasswordScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    onRequestCode: suspend (String) -> Result<String>,
    onReset: suspend (String, String, String) -> Result<Unit>
) {
    val c = AppTheme.colors
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var issuedCode by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf("idle") }

    AppScaffold(title = "Reset Password", subtitle = "Recover your parent account", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(8.dp))
            error?.let { ErrorBanner(it) { error = null } }
            message?.let {
                Surface(color = c.mint, shape = RoundedCornerShape(14.dp)) {
                    Text(it, modifier = Modifier.padding(14.dp), color = c.text)
                }
            }
            Text("Enter your account email to receive a 6-digit reset code.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
            OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(16.dp))

            SecondaryButton(
                text = if (mode == "request") "Sending…" else "Get Reset Code",
                enabled = mode == "idle",
                onClick = {
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        error = "Please enter a valid email address."
                    } else {
                        error = null
                        mode = "request"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            LaunchedEffect(mode) {
                if (mode == "request") {
                    val result = onRequestCode(email)
                    mode = "idle"
                    result.onSuccess { generated ->
                        issuedCode = generated
                        message = "Your reset code is $generated (valid for 15 minutes)."
                    }.onFailure { error = it.message ?: "Could not send reset code." }
                } else if (mode == "reset") {
                    val result = onReset(email, code, newPassword)
                    mode = "idle"
                    result.onSuccess { onDone() }.onFailure { error = it.message ?: "Reset failed." }
                }
            }

            if (issuedCode != null) {
                OutlinedTextField(code, { code = it }, modifier = Modifier.fillMaxWidth(), label = { Text("6-digit code") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(16.dp))
                OutlinedTextField(newPassword, { newPassword = it }, modifier = Modifier.fillMaxWidth(), label = { Text("New password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(16.dp))
                PrimaryButton(
                    text = if (mode == "reset") "Saving…" else "Save New Password",
                    enabled = mode == "idle",
                    onClick = {
                        val pwError = HelpersPassword.validate(newPassword)
                        if (pwError != null) { error = pwError; return@PrimaryButton }
                        error = null
                        mode = "reset"
                    }
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

private object HelpersPassword {
    fun validate(password: String): String? = if (password.length < 6) "Password must be at least 6 characters." else null
}
