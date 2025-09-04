package com.foxitesign.presentation.authorization.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.auth.domain.EsignAccessTokenData
import xyz.core.auth.interactors.EsignAuthTokenUseCase
import xyz.core.domain.Failure

class LoginViewModelEsign(
    private val esignAuthTokenUseCase: EsignAuthTokenUseCase
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure


    private val _loginEsignUser: MutableLiveData<EsignAccessTokenData> = MutableLiveData()
    val loginEsignUser: LiveData<EsignAccessTokenData> = _loginEsignUser


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun getEsignToken(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            esignAuthTokenUseCase(foxitToken).fold(::handleFailure, ::handleEsignLogin)
        }
    }


    private fun handleEsignLogin(loginEsignUser: EsignAccessTokenData) {
        _loader.value = false
        _loginEsignUser.value = loginEsignUser
    }


    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure
    }
}