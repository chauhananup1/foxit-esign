package com.foxitesign.framework.di

import org.koin.dsl.module
import xyz.core.auth.data.AuthRepository
import xyz.core.auth.data.AuthRepositoryEsign
import xyz.core.createdocuments.data.CreateDocumentsRepository
import xyz.core.documents.data.GetDocumentsRepository
import xyz.core.home.data.HomeRepository
import xyz.core.templates.data.TemplatesRepository

val repositoryModule = module {
    single {
        AuthRepository(get())
    }
    single {
        AuthRepositoryEsign(get())
    }
    single {
        HomeRepository(get())
    }

    single {
        CreateDocumentsRepository(get())
    }

    single {
        GetDocumentsRepository(get())
    }

    single {
        TemplatesRepository(get())
    }

}

