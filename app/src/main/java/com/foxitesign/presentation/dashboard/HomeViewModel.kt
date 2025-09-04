package com.foxitesign.presentation.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.createdocuments.domain.GetAllRecipientsData
import xyz.core.createdocuments.domain.GetTokenInfoData
import xyz.core.createdocuments.interactors.GetAllRecipientUseCase
import xyz.core.createdocuments.interactors.GetTokenInfoUseCase
import xyz.core.domain.Failure
import xyz.core.home.domain.HomeData
import xyz.core.home.interactors.HomeDraftUseCase
import xyz.core.home.interactors.HomeExecutedUseCase
import xyz.core.home.interactors.HomeSentUseCase
import xyz.core.home.interactors.HomeWatingUseCase
import xyz.network.modals.ErrorModel

class HomeViewModel(
    private val homeUseCase: HomeWatingUseCase,
    private val homeSentUseCase: HomeSentUseCase,
    private val homeDraftUseCase: HomeDraftUseCase,
    private val homeExecutedUseCase: HomeExecutedUseCase,
    private val getTokenInfoUseCase: GetTokenInfoUseCase,
    private val getAllRecipientUseCase: GetAllRecipientUseCase,
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure

    private val _errorDetails: MutableLiveData<ErrorModel> = MutableLiveData()
    val errorDetails: LiveData<ErrorModel> = _errorDetails


    private val _homeWaitingData: MutableLiveData<HomeData> = MutableLiveData()
    val homeWaitingData: LiveData<HomeData> = _homeWaitingData

    private val _homeSentData: MutableLiveData<HomeData> = MutableLiveData()
    val homeSentData: LiveData<HomeData> = _homeSentData

    private val _homeDraftData: MutableLiveData<HomeData> = MutableLiveData()
    val homeDraftData: LiveData<HomeData> = _homeDraftData

    private val _homeExecutedData: MutableLiveData<HomeData> = MutableLiveData()
    val homeExecutedData: LiveData<HomeData> = _homeExecutedData

    private val _getTokenInfoData: MutableLiveData<GetTokenInfoData> = MutableLiveData()
    val getTokenInfoData: LiveData<GetTokenInfoData> = _getTokenInfoData

    private val _getAllRecipientsData: MutableLiveData<GetAllRecipientsData> = MutableLiveData()
    val getAllRecipientsData: LiveData<GetAllRecipientsData> = _getAllRecipientsData

    fun getTokenInfo(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            getTokenInfoUseCase(foxitToken).fold(::handleFailure, ::handleTokenInfo)
        }
    }

    fun getAllRecipients(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            getAllRecipientUseCase(foxitToken).fold(::handleFailure, ::handleAllRecipientsSuccess)
        }
    }
    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun getWaitingForMySignature(esignToken: String?) {
        _loader.value = true
        viewModelScope.launch {
            homeUseCase.invoke(esignToken!!).fold(::handleFailure, ::getHomeWatingData)
        }
    }

    fun getWaitingForOtherSignature(esignToken: String?) {
        _loader.value = true
        viewModelScope.launch {
            homeSentUseCase.invoke(esignToken!!).fold(::handleFailure, ::getHomeSentData)
        }
    }

    fun getDraft(esignToken: String?) {
        _loader.value = true
        viewModelScope.launch {
            homeDraftUseCase.invoke(esignToken!!).fold(::handleFailure, ::getHomeDraftData)
        }
    }

    fun getExecuted(esignToken: String?) {
        _loader.value = true
        viewModelScope.launch {
            homeExecutedUseCase.invoke(esignToken!!).fold(::handleFailure, ::getHomeExecutedData)
        }
    }

    private fun handleTokenInfo(getTokenInfoData: GetTokenInfoData) {
        _loader.value = false
        _getTokenInfoData.value = getTokenInfoData
    }
    private fun getHomeWatingData(homeData: HomeData) {
        _loader.value = false
        _homeWaitingData.value = homeData
    }

    private fun getHomeSentData(homeData: HomeData) {
        _loader.value = false
        _homeSentData.value = homeData
    }

    private fun getHomeDraftData(homeData: HomeData) {
        _loader.value = false
        _homeDraftData.value = homeData
    }

    private fun getHomeExecutedData(homeData: HomeData) {
        _loader.value = false
        _homeExecutedData.value = homeData
    }


    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure
    }

    private fun handleAllRecipientsSuccess(getAllRecipientsData: GetAllRecipientsData) {
        _loader.value = false
        _getAllRecipientsData.value = getAllRecipientsData
    }
}