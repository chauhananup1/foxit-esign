package com.foxitesign.presentation.createDocuments.addsigner

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.createdocuments.domain.*
import xyz.core.createdocuments.interactors.*
import xyz.core.domain.Failure

class AddSignerViewModel(
    private val getAllPartyEmailsUseCase: GetAllPartyEmailsUseCase,
    private val getAllRecipientUseCase: GetAllRecipientUseCase,
    private val getTokenInfoUseCase: GetTokenInfoUseCase,
    private val getAllEmailsGroupUseCase: GetAllEmailsGroupUseCase,
    private val createNewPartyUseCase: CreateNewPartyUseCase
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure


    private val _getAllPartyEmailData: MutableLiveData<GetAllPartyEmailData> = MutableLiveData()
    val getAllPartyEmailData: LiveData<GetAllPartyEmailData> = _getAllPartyEmailData

    private val _getAllRecipientsData: MutableLiveData<GetAllRecipientsData> = MutableLiveData()
    val getAllRecipientsData: LiveData<GetAllRecipientsData> = _getAllRecipientsData

    private val _getTokenInfoData: MutableLiveData<GetTokenInfoData> = MutableLiveData()
    val getTokenInfoData: LiveData<GetTokenInfoData> = _getTokenInfoData

    private val _getAllEmailGroupsData: MutableLiveData<GetAllEmailGroupsData> = MutableLiveData()
    val getAllEmailGroupsData: LiveData<GetAllEmailGroupsData> = _getAllEmailGroupsData

    private val _createNewPartyData: MutableLiveData<CreateNewPartyData> = MutableLiveData()
    val createNewPartyData: LiveData<CreateNewPartyData> = _createNewPartyData


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun getAllPartyEmails(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            getAllPartyEmailsUseCase(foxitToken).fold(::handleFailure, ::handleSuccess)
        }
    }

    fun getAllRecipients(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            getAllRecipientUseCase(foxitToken).fold(::handleFailure, ::handleAllRecipientsSuccess)
        }
    }

    fun getTokenInfo(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            getTokenInfoUseCase(foxitToken).fold(::handleFailure, ::handleTokenInfo)
        }
    }

    fun getAllEmailsGroups(foxitToken: String) {
        _loader.value = true
        viewModelScope.launch {
            getAllEmailsGroupUseCase(foxitToken).fold(::handleFailure, ::handleEmailsGroup)
        }
    }

    fun createNewPartyId(
        allowAdvancedEmailValidation: Boolean,
        inPersonEnable: Boolean,
        selectedCountryCode: String,
        firstName: String,
        lastName: String,
        hostEmailId: String,
        partyEmailId: String,
        mobileNumber: String
    ) {
        val number: Long = if (mobileNumber.isNotEmpty()) {
            mobileNumber.toLong()
        } else {
            0
        }
        _loader.value = true
        viewModelScope.launch {
            createNewPartyUseCase(
                CreateNewPartyParams(
                    allowAdvancedEmailValidation,
                    inPersonEnable,
                    selectedCountryCode,
                    firstName,
                    lastName,
                    hostEmailId,
                    partyEmailId,
                    number
                )
            ).fold(::handleFailure, ::handleCreateNewParty)
        }
    }


    private fun handleSuccess(getAllPartyEmailData: GetAllPartyEmailData) {
        _loader.value = false
        _getAllPartyEmailData.value = getAllPartyEmailData
    }

    private fun handleAllRecipientsSuccess(getAllRecipientsData: GetAllRecipientsData) {
        _loader.value = false
        _getAllRecipientsData.value = getAllRecipientsData
    }

    private fun handleTokenInfo(getTokenInfoData: GetTokenInfoData) {
        _loader.value = false
        _getTokenInfoData.value = getTokenInfoData
    }

    private fun handleEmailsGroup(getAllEmailGroupsData: GetAllEmailGroupsData) {
        _loader.value = false
        _getAllEmailGroupsData.value = getAllEmailGroupsData
    }

    private fun handleCreateNewParty(createNewPartyData: CreateNewPartyData) {
        _loader.value = false
        _createNewPartyData.value = createNewPartyData
    }


    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure
    }
}