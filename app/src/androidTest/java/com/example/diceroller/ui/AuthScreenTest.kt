package com.example.diceroller.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.example.diceroller.history.AccountRepository
import com.example.diceroller.history.HistoryDatabase
import com.example.diceroller.ui.theme.DiceRollerTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var database: HistoryDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("crossing_history.db")
        database = HistoryDatabase(context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun createAccountSignsPlayerIn() {
        var loggedIn = ""
        compose.setContent {
            DiceRollerTheme {
                AuthScreen(AccountRepository(database)) { loggedIn = it.username }
            }
        }

        compose.onNodeWithText("New player? Create an account").performClick()
        compose.onNodeWithTag("auth_username").performTextInput("Crossy")
        compose.onNodeWithTag("auth_password").performTextInput("secret123")
        compose.onNodeWithTag("auth_confirmation").performTextInput("secret123")
        compose.onNodeWithTag("auth_submit").performClick()

        compose.waitUntil(timeoutMillis = 5_000) { loggedIn == "crossy" }
        assertEquals("crossy", loggedIn)
    }

    @Test
    fun loginShowsErrorForWrongPassword() {
        val repository = AccountRepository(database)
        repository.create("Crossy", "secret123")
        compose.setContent {
            DiceRollerTheme { AuthScreen(repository) {} }
        }

        compose.onNodeWithTag("auth_username").performTextInput("Crossy")
        compose.onNodeWithTag("auth_password").performTextInput("incorrect")
        compose.onNodeWithTag("auth_submit").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Incorrect password").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Incorrect password").assertIsDisplayed()
    }
}
