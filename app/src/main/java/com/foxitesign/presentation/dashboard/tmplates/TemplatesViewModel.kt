package com.foxitesign.presentation.dashboard.tmplates

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.domain.Failure
import xyz.core.templates.domain.*
import xyz.core.templates.interactors.MyTemplatesUseCase
import xyz.core.templates.interactors.TemplatesListUseCase
import xyz.core.templates.interactors.ValidateSignFieldUseCase

class TemplatesViewModel(
    private val templatesUseCase: TemplatesListUseCase,
    private val myTemplatesUseCase: MyTemplatesUseCase,
    private val validateSignFieldUseCase: ValidateSignFieldUseCase
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure


    private val _templatesListData: MutableLiveData<TemplatesListData> = MutableLiveData()
    val templatesListData: LiveData<TemplatesListData> = _templatesListData

    private val _objects: MutableLiveData<ValidateSignFieldData> = MutableLiveData()
    val objects: LiveData<ValidateSignFieldData> = _objects

    private val _myTemplateData: MutableLiveData<MyTemplateData> = MutableLiveData()
    val myTemplateData: LiveData<MyTemplateData> = _myTemplateData


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun getTemplatesList(esignToken: String?) {
        _loader.value = true
        viewModelScope.launch {
            templatesUseCase.invoke(esignToken!!).fold(::handleFailure, ::getTemplatesListData)
        }

    }

    fun getMyTemplate(esignToken: String?, templateId: Int) {
        viewModelScope.launch {
            myTemplatesUseCase.invoke(esignToken!!, templateId)
                .fold(::handleFailure, ::getMyTemplatesData)
        }
        Log.e("Anup MyTemplate", "MyTemplate")
    }

    fun showLoader() {
        _loader.value = true
    }

    fun hideLoader() {
        _loader.value = false
    }

    fun validateSignField(parties: ArrayList<Parties>, arrayTemplateIds: ArrayList<Int>) {
        _loader.value = true
        viewModelScope.launch {
            validateSignFieldUseCase(
                ValidateSignFieldParams(
                    arrayTemplateIds, parties
                )
            ).fold(
                ::handleFailure,
                ::getVaidateData
            )
        }
    }

//    fun sendTemplate(
//        parties: ArrayList<FinalAddPartyModel>,
//        arrayTemplateIds: ArrayList<Int>,
//        folderName: String,
//        emailDataList: ArrayList<TemplateLocalModel>,
//        email: String,
//    ) {
//        _loader.value = true
//        viewModelScope.launch {
//            sendTemplateUseCase(
//                SendTemplateParams(
//                    emailDataList,
//                    folderName,
//                    false,
//                    parties,
//                    true,
//                    email,
//                    false,
//                    emailDataList,
//                )
//            ).fold(
//                ::handleFailure,
//                ::getVaidateData
//            )
//        }
//    }


    private fun getVaidateData(objects: ValidateSignFieldData) {
        _loader.value = false
        _objects.value = objects
    }

    private fun getTemplatesListData(templatesListData: TemplatesListData) {
        _loader.value = false
        _templatesListData.value = templatesListData
    }


    private fun getMyTemplatesData(myTemplateData: MyTemplateData) {
        _myTemplateData.value = myTemplateData
    }

    private fun handleFailure(failure: Failure) {
        _loader.value = false
        _failure.value = failure
    }
}