package com.foxitesign.framework.di

import com.foxitesign.presentation.authorization.login.LoginViewModel
import com.foxitesign.presentation.authorization.login.LoginViewModelEsign
import com.foxitesign.presentation.createDocuments.addsigner.AddSignerViewModel
import com.foxitesign.presentation.createDocuments.senddocument.SendDocumentViewModel
import com.foxitesign.presentation.dashboard.HomeViewModel
import com.foxitesign.presentation.dashboard.documents.DocumentsModel
import com.foxitesign.presentation.dashboard.tmplates.CreateTemplateViewModel
import com.foxitesign.presentation.dashboard.tmplates.TemplatesViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {

    viewModel() {
        LoginViewModel(get())
    }
    viewModel() {
        LoginViewModelEsign(get())
    }
    viewModel() {
        HomeViewModel(get(), get(), get(), get(), get(), get())
    }
    viewModel() {
        AddSignerViewModel(get(), get(), get(), get(), get())
    }

    viewModel() {
        SendDocumentViewModel(get(), get())
    }

    viewModel() {
        TemplatesViewModel(get(), get(), get())
    }
    viewModel() {
        CreateTemplateViewModel(get())
    }
    viewModel() {
        DocumentsModel(get(), get(), get(), get(), get(),
            get(), get(), get(), get(), get(), get())
    }

}