package com.example.diceroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.diceroller.ui.ChickenRoadScreen
import com.example.diceroller.history.AccountRepository
import com.example.diceroller.history.HistoryDatabase
import com.example.diceroller.history.RoundHistoryRepository
import com.example.diceroller.ui.AuthScreen
import com.example.diceroller.ui.AccountSessionViewModel
import com.example.diceroller.ui.AccountSessionViewModelFactory
import com.example.diceroller.ui.theme.DiceRollerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiceRollerTheme {
                CrossingApp()
            }
        }
    }
}

@Composable
private fun CrossingApp() {
    val context = LocalContext.current.applicationContext
    val database = remember { HistoryDatabase(context) }
    val accountRepository = remember { AccountRepository(database) }
    val historyRepository = remember { RoundHistoryRepository(database) }
    val sessionViewModel: AccountSessionViewModel = viewModel(
        factory = AccountSessionViewModelFactory(accountRepository)
    )
    val account by sessionViewModel.account.collectAsStateWithLifecycle()

    if (account == null) {
        AuthScreen(accountRepository) { sessionViewModel.setAccount(it) }
    } else {
        ChickenRoadScreen(
            modifier = Modifier.fillMaxSize().systemBarsPadding(),
            account = account,
            accountRepository = accountRepository,
            historyRepositoryOverride = historyRepository,
            onLogout = { sessionViewModel.logout() }
        )
    }
}
