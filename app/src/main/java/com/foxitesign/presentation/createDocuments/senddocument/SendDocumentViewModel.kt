package com.foxitesign.presentation.createDocuments.senddocument

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.createdocuments.domain.CreateFolderData
import xyz.core.createdocuments.domain.GetEmailTemplateData
import xyz.core.createdocuments.interactors.CreateFolderUseCase
import xyz.core.createdocuments.interactors.GetEmailTemplateUseCase
import xyz.core.domain.Failure

class SendDocumentViewModel(

    private val getEmailTemplateUseCase: GetEmailTemplateUseCase,
    private val createFolderUseCase: CreateFolderUseCase,
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure


    private val _allEmailTemplate: MutableLiveData<GetEmailTemplateData> = MutableLiveData()
    val allEmailTemplate: LiveData<GetEmailTemplateData> = _allEmailTemplate

    private val _createFolderData: MutableLiveData<CreateFolderData> = MutableLiveData()
    val createFolderData: LiveData<CreateFolderData> = _createFolderData


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun getEmailTemplate(token: String) {
        _loader.value = true
        viewModelScope.launch {
            getEmailTemplateUseCase(token).fold(::handleFailure, ::handleEmailTemplate)
        }
    }

    fun createFolder(data: String, docList: ArrayList<String>) {
        _loader.value = true
        viewModelScope.launch {
            createFolderUseCase(data, docList).fold(::handleFailure, ::handleCreateFolderData)
        }
    }


    private fun handleEmailTemplate(getEmailTemplateData: GetEmailTemplateData) {
        _loader.value = false
        _allEmailTemplate.value = getEmailTemplateData
    }

    private fun handleCreateFolderData(createFolderData: CreateFolderData) {
        _loader.value = false
        _createFolderData.value = createFolderData
    }


    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure
    }
}