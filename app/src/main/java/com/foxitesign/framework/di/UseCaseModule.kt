package com.foxitesign.framework.di

import org.koin.dsl.module
import xyz.core.auth.interactors.AuthTokenUseCase
import xyz.core.auth.interactors.EsignAuthTokenUseCase
import xyz.core.createdocuments.interactors.*
import xyz.core.documents.interactors.*
import xyz.core.home.interactors.HomeDraftUseCase
import xyz.core.home.interactors.HomeExecutedUseCase
import xyz.core.home.interactors.HomeSentUseCase
import xyz.core.home.interactors.HomeWatingUseCase
import xyz.core.templates.interactors.*

val useCaseModule = module {

    single {
        AuthTokenUseCase(get())
    }
    single {
        EsignAuthTokenUseCase(get())
    }
    single {
        HomeWatingUseCase(get())
    }
    single {
        HomeSentUseCase(get())
    }
    single {
        HomeDraftUseCase(get())
    }
    single {
        HomeExecutedUseCase(get())
    }
    single {
        GetAllPartyEmailsUseCase(get())
    }
    single {
        GetAllRecipientUseCase(get())
    }

    single {
        GetTokenInfoUseCase(get())
    }
    single {
        GetAllEmailsGroupUseCase(get())
    }
    single {
        CreateNewPartyUseCase(get())
    }
    single {
        GetEmailTemplateUseCase(get())
    }
    single {
        CreateFolderUseCase(get())
    }

    single {
        TemplatesListUseCase(get())
    }
    single {
        MyTemplatesUseCase(get())
    }
    single {
        GetTemplateImageUseCase(get())
    }
    single {
        CreateTemplateUseCase(get())
    }
    single {
        ValidateSignFieldUseCase(get())
    }

    single {
        GetAllDocumentsUseCase(get())
    }
    single {
        GetAllDocumentsDetailsUseCase(get())
    }

    single {
        AllWaitingDocumentsUseCase(get())
    }

    single {
        AllWaitngDocumentsDetailsUseCase(get())
    }

    single {
        AllSendDocumentsUseCase(get())
    }

    single {
        AllSendDocumentsDetailsUseCase(get())
    }

    single {
        AllDraftDocumentsUseCase(get())
    }

    single {
        AllDraftDocumentsDetailsUseCase(get())
    }
    single {
        AllExecutedDocumentsUseCase(get())
    }

    single {
        AllExecutedDocumentsDetailsUseCase(get())
    }
    single {
        GetDraftDocumentsUseCase(get())
    }
}