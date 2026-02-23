package com.example.proyecto_spellwalker.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_spellwalker.models.DatabaseManager
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _loginResult = MutableLiveData<Boolean>()
    val loginResult: LiveData<Boolean> = _loginResult

    private val _isButtonEnabled = MutableLiveData<Boolean>()
    val isButtonEnabled: LiveData<Boolean> = _isButtonEnabled

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun validateInput(usuario: String, contrasenia: String) {
        val isValid = usuario.isNotEmpty() && contrasenia.length >= 4
        _isButtonEnabled.value = isValid
    }

    fun validateLogin(usuario: String, contrasenia: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val esValido = DatabaseManager.validateLogin(usuario.trim(), contrasenia)
            _isLoading.value = false
            _loginResult.value = esValido
        }
    }
}
