package com.example.bookshelf.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookshelf.R
import com.example.bookshelf.ui.theme.BookshelfTheme
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onAuthenticate: (String, String, (Exception?) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") } // Never trimmed!
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val panelColor = Color(0xFF21322A)
    val panelBorderColor = Color(0xFF354E42)
    val creamText = Color(0xFFF3EFEA)
    val warmCreamButton = Color(0xFFEFE7D8)
    val darkForestGreen = Color(0xFF234233)
    val fieldBackground = Color(0xFF19241E)

    val errorEmptyFields = stringResource(R.string.error_empty_fields)
    val errorInvalidEmail = stringResource(R.string.error_invalid_email)
    val errorIncorrectCredentials = stringResource(R.string.error_incorrect_credentials)
    val errorNetworkConnection = stringResource(R.string.error_network_connection)
    val errorAuthFailed = stringResource(R.string.error_auth_failed)

    Box(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        // Dark, atmospheric scattered-book background
        AuthBackgroundBookshelf()

        // Form panel
        Surface(
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = panelColor,
            border = BorderStroke(1.dp, panelBorderColor)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.login_title),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = creamText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.login_subtitle),
                    fontSize = 13.sp,
                    color = creamText.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMessage = null },
                    label = { Text(stringResource(R.string.email_label), color = creamText.copy(alpha = 0.7f)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = creamText,
                        unfocusedBorderColor = panelBorderColor,
                        focusedLabelColor = creamText,
                        unfocusedLabelColor = creamText.copy(alpha = 0.7f),
                        cursorColor = creamText,
                        focusedTextColor = creamText,
                        unfocusedTextColor = creamText,
                        focusedContainerColor = fieldBackground,
                        unfocusedContainerColor = fieldBackground
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMessage = null }, // Never trimmed!
                    label = { Text(stringResource(R.string.password_label), color = creamText.copy(alpha = 0.7f)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(
                                text = if (passwordVisible) stringResource(R.string.hide_password) else stringResource(R.string.show_password),
                                color = creamText,
                                fontSize = 12.sp
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = creamText,
                        unfocusedBorderColor = panelBorderColor,
                        focusedLabelColor = creamText,
                        unfocusedLabelColor = creamText.copy(alpha = 0.7f),
                        cursorColor = creamText,
                        focusedTextColor = creamText,
                        unfocusedTextColor = creamText,
                        focusedContainerColor = fieldBackground,
                        unfocusedContainerColor = fieldBackground
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFE74C3C),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val trimmedEmail = email.trim()
                        if (trimmedEmail.isEmpty() || password.isEmpty()) {
                            errorMessage = errorEmptyFields
                            return@Button
                        }
                        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                            errorMessage = errorInvalidEmail
                            return@Button
                        }

                        isLoading = true
                        errorMessage = null
                        onAuthenticate(trimmedEmail, password) { exception ->
                            isLoading = false
                            if (exception != null) {
                                errorMessage = when (exception) {
                                    is FirebaseAuthInvalidCredentialsException,
                                    is FirebaseAuthInvalidUserException -> errorIncorrectCredentials
                                    is FirebaseNetworkException -> errorNetworkConnection
                                    else -> errorAuthFailed
                                }
                            } else {
                                onLoginSuccess()
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = warmCreamButton,
                        contentColor = darkForestGreen
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = darkForestGreen,
                            modifier = Modifier.height(24.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.login_button),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onNavigateToSignUp,
                    enabled = !isLoading
                ) {
                    Text(
                        text = stringResource(R.string.no_account_prompt),
                        color = creamText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    BookshelfTheme {
        LoginScreen(
            onLoginSuccess = {},
            onNavigateToSignUp = {},
            onAuthenticate = { _, _, cb -> cb(null) }
        )
    }
}
