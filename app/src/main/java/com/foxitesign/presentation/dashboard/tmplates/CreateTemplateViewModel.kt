package com.foxitesign.presentation.dashboard.tmplates

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.domain.Failure
import xyz.core.templates.domain.CreateTemplateData
import xyz.core.templates.interactors.CreateTemplateUseCase

class CreateTemplateViewModel(

    private val createTemplateUseCase: CreateTemplateUseCase,
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure

    private val _createTemplateData: MutableLiveData<CreateTemplateData> = MutableLiveData()
    val createTemplateData: LiveData<CreateTemplateData> = _createTemplateData


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun createTemplate(data: String, docList: ArrayList<String>) {
        _loader.value = true
        viewModelScope.launch {
            createTemplateUseCase(data, docList).fold(::handleFailure, ::handleCreateTemplateData)
        }
    }


    private fun handleCreateTemplateData(createTemplateData: CreateTemplateData) {
        _loader.value = false
        _createTemplateData.value = createTemplateData
    }


    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure
    }
}