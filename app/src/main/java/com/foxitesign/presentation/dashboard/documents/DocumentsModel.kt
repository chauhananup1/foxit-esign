package com.foxitesign.presentation.dashboard.documents

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import xyz.core.documents.domain.DocumentsDetailsData
import xyz.core.documents.domain.GetAllDocumentsData
import xyz.core.documents.domain.GetDocumentsDraftData
import xyz.core.documents.interactors.*
import xyz.core.domain.Failure

class DocumentsModel(
    private val allDocumentsUseCase: GetAllDocumentsUseCase,
    private val allDocumentsDetailsUseCase: GetAllDocumentsDetailsUseCase,
    private val allWaitingDocumentsUseCase: AllWaitingDocumentsUseCase,
    private val allWaitngDocumentsDetailsUseCase: AllWaitngDocumentsDetailsUseCase,
    private val allDraftDocumentsUseCase: AllDraftDocumentsUseCase,
    private val allDraftDocumentsDetailsUseCase: AllDraftDocumentsDetailsUseCase,
    private val allExecutedDocumentsUseCase: AllExecutedDocumentsUseCase,
    private val allExecutedDocumentsDetailsUseCase: AllExecutedDocumentsDetailsUseCase,
    private val getDraftDocumentsUseCase: GetDraftDocumentsUseCase,

    private val allSendDocumentsUseCase: AllSendDocumentsUseCase,
    private val allSendDocumentsDetailsUseCase: AllSendDocumentsDetailsUseCase,
) : ViewModel() {

    private val _failure: MutableLiveData<Failure> = MutableLiveData()
    val failure: LiveData<Failure> = _failure


    private val _getAllDocumentsData: MutableLiveData<GetAllDocumentsData> = MutableLiveData()
    val getAllDocumentsData: LiveData<GetAllDocumentsData> = _getAllDocumentsData

    private val _getDocumentsDraftData: MutableLiveData<GetDocumentsDraftData> = MutableLiveData()
    val getDocumentsDraftData: LiveData<GetDocumentsDraftData> = _getDocumentsDraftData

    private val _allDocumentsDetaislData: MutableLiveData<DocumentsDetailsData> = MutableLiveData()
    val allDocumentsDetaislData: LiveData<DocumentsDetailsData> = _allDocumentsDetaislData


    private val _allWaitingDocumentsData: MutableLiveData<GetAllDocumentsData> = MutableLiveData()
    val allWaitingDocumentsData: LiveData<GetAllDocumentsData> = _allWaitingDocumentsData

    private val _allWaitingDocumentsDetaislData: MutableLiveData<DocumentsDetailsData> =
        MutableLiveData()
    val allWaitingDocumentsDetaislData: LiveData<DocumentsDetailsData> =
        _allWaitingDocumentsDetaislData


    private val _loader: MutableLiveData<Boolean> = MutableLiveData()
    val loader: LiveData<Boolean> = _loader


    fun getAllDocuments(startIndex: Int, esignToken: String?) {
        //_loader.value = true
        viewModelScope.launch {
            allDocumentsUseCase.invoke(startIndex, esignToken!!)
                .fold(::handleFailure, ::allDocumentsData)
        }
    }

    fun getAllDocumentsDetails(folderids: String, esignToken: String?) {
       // _loader.value = true
        viewModelScope.launch {
            allDocumentsDetailsUseCase.invoke(folderids, esignToken!!)
                .fold(::handleFailure, ::allDocumentsDetailsData)
        }
    }


    fun getAllWaitingDocuments(startIndex: Int, esignToken: String?) {
        //_loader.value = true
        viewModelScope.launch {
            allWaitingDocumentsUseCase.invoke(startIndex, esignToken!!)
                .fold(::handleFailure, ::allDocumentsData)
        }
    }

    fun getAllWaitingDocumentsDetails(folderids: String, esignToken: String?) {
        //_loader.value = true
        viewModelScope.launch {
            allWaitngDocumentsDetailsUseCase.invoke(folderids, esignToken!!)
                .fold(::handleFailure, ::allDocumentsDetailsData)
        }
    }

    fun getAllSentDocuments(startIndex: Int, esignToken: String?) {
       // _loader.value = true
        viewModelScope.launch {
            allSendDocumentsUseCase.invoke(startIndex, esignToken!!)
                .fold(::handleFailure, ::allDocumentsData)
        }
    }

    fun getAllSendDocumentsDetails(folderids: String, esignToken: String?) {
        //_loader.value = true
        viewModelScope.launch {
            allSendDocumentsDetailsUseCase.invoke(folderids, esignToken!!)
                .fold(::handleFailure, ::allDocumentsDetailsData)
        }
    }

    fun getAllDraftDocuments(startIndex: Int, esignToken: String?) {
       // _loader.value = true
        viewModelScope.launch {
            allDraftDocumentsUseCase.invoke(startIndex, esignToken!!)
                .fold(::handleFailure, ::allDocumentsData)
        }
    }

    fun getAllDraftDocumentsDetails(folderids: String, esignToken: String?) {
       // _loader.value = true
        viewModelScope.launch {
            allDraftDocumentsDetailsUseCase.invoke(folderids, esignToken!!)
                .fold(::handleFailure, ::allDocumentsDetailsData)
        }
    }


    fun getAllExecuteDocuments(startIndex: Int, esignToken: String?) {
       // _loader.value = true
        viewModelScope.launch {
            allExecutedDocumentsUseCase.invoke(startIndex, esignToken!!)
                .fold(::handleFailure, ::allDocumentsData)
        }
    }

    fun getAllExecuteDocumentsDetails(folderids: String, esignToken: String?) {
        //_loader.value = true
        viewModelScope.launch {
            allExecutedDocumentsDetailsUseCase.invoke(folderids, esignToken!!)
                .fold(::handleFailure, ::allDocumentsDetailsData)
        }
    }

    fun getDraftDocumentDetails(folderid: Int, esignToken: String?) {
       // _loader.value = true
        viewModelScope.launch {
            getDraftDocumentsUseCase.invoke(folderid, esignToken!!)
                .fold(::handleFailure, ::getDraftDocumentDetailsData)
        }
    }

    fun showLoader() {
        _loader.value = true
    }

    fun hideLoader() {
        _loader.value = false
    }

    private fun getDraftDocumentDetailsData(getDocumentsDraftData: GetDocumentsDraftData) {
       // _loader.value = false
        _getDocumentsDraftData.value = getDocumentsDraftData
    }

    private fun allDocumentsData(getAllDocumentsData: GetAllDocumentsData) {
        //_loader.value = false
        _getAllDocumentsData.value = getAllDocumentsData
    }

    private fun allDocumentsDetailsData(documentsDetailsData: DocumentsDetailsData) {
        //_loader.value = false
        _allDocumentsDetaislData.value = documentsDetailsData
    }

    private fun allWaitingDocumentsData(getAllDocumentsData: GetAllDocumentsData) {
        //_loader.value = false
        _allWaitingDocumentsData.value = getAllDocumentsData
    }

    private fun allWaitingDocumentsDetailsData(documentsDetailsData: DocumentsDetailsData) {
        //_loader.value = false
        _allWaitingDocumentsDetaislData.value = documentsDetailsData
    }


    private fun handleFailure(failure: Failure) {
       // _loader.value = false
        _failure.value = failure
    }
}