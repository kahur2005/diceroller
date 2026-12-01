package com.example.diceroller.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.diceroller.history.AccountRepository
import com.example.diceroller.history.PlayerAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AccountSessionViewModel(private val repository: AccountRepository) : ViewModel() {
    private val _account = MutableStateFlow<PlayerAccount?>(null)
    val account: StateFlow<PlayerAccount?> = _account.asStateFlow()

    fun setAccount(account: PlayerAccount) {
        _account.value = account
    }

    fun logout() {
        _account.value = null
    }
}

class AccountSessionViewModelFactory(
    private val repository: AccountRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AccountSessionViewModel::class.java)) {
            return AccountSessionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
