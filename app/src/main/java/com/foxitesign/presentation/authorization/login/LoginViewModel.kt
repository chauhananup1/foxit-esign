package com.foxitesign.presentation.authorization.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.auth.domain.AccessTokenData
import xyz.core.auth.domain.EsignAccessTokenData
import xyz.core.auth.interactors.AuthTokenUseCase
import xyz.core.domain.Failure

class LoginViewModel(
    private val authTokenUseCase: AuthTokenUseCase,
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure

    private val _loginUser: MutableLiveData<AccessTokenData> = MutableLiveData()
    val loginUser: LiveData<AccessTokenData> = _loginUser

    private val _loginEsignUser: MutableLiveData<EsignAccessTokenData> = MutableLiveData()
    val loginEsignUser: LiveData<EsignAccessTokenData> = _loginEsignUser


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader

    fun getToken(code: String) {
        _loader.value = true
        viewModelScope.launch {
            authTokenUseCase(code).fold(::handleFailure, ::handleLogin)
        }
    }



    private fun handleLogin(loginUser: AccessTokenData) {
        _loader.value = false
        _loginUser.value = loginUser
    }

    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure

    }

}