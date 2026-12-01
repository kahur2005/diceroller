package com.example.diceroller.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.diceroller.history.AccountResult
import com.example.diceroller.history.AccountRepository
import com.example.diceroller.history.PlayerAccount
import com.example.diceroller.history.validateCredentials
import com.example.diceroller.ui.theme.GoBright
import com.example.diceroller.ui.theme.Ink
import com.example.diceroller.ui.theme.Muted
import com.example.diceroller.ui.theme.Paper
import com.example.diceroller.ui.theme.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AuthScreen(
    repository: AccountRepository,
    onAuthenticated: (PlayerAccount) -> Unit
) {
    var createMode by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(Screen).padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("CROSSING", color = Paper, fontSize = 30.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            if (createMode) "Create your player account" else "Log in to keep your chips",
            color = Muted,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it; message = null },
            label = { Text("Username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("auth_username")
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; message = null },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("auth_password")
        )
        if (createMode) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirmation,
                onValueChange = { confirmation = it; message = null },
                label = { Text("Confirm password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("auth_confirmation")
            )
        }
        message?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = GoBright, fontSize = 14.sp)
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                val validation = if (createMode) {
                    validateCredentials(username, password, confirmation)
                } else if (username.isBlank() || password.isBlank()) {
                    "Enter your username and password"
                } else {
                    null
                }
                if (validation != null) {
                    message = validation
                } else {
                    val enteredUsername = username
                    val enteredPassword = password
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            if (createMode) repository.create(enteredUsername, enteredPassword)
                            else repository.authenticate(enteredUsername, enteredPassword)
                        }
                        when (result) {
                            is AccountResult.Success -> onAuthenticated(result.account)
                            is AccountResult.Failure -> message = result.message
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = GoBright, contentColor = Ink),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("auth_submit")
        ) {
            Text(if (createMode) "Create account" else "Log in", fontSize = 17.sp)
        }
        TextButton(
            onClick = { createMode = !createMode; message = null },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_mode_toggle")
        ) {
            Text(
                if (createMode) "Already have an account? Log in" else "New player? Create an account",
                color = Paper
            )
        }
    }
}
