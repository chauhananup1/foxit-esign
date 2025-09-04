package com.foxitesign.framework.di

import org.koin.dsl.module
import xyz.core.auth.data.AuthDataSource
import xyz.core.auth.data.AuthDataSourceEsign
import xyz.core.createdocuments.data.CreateDocumentsDataSource
import xyz.core.documents.data.GetDocumentsDataSource
import xyz.core.home.data.HomeDataSource
import xyz.core.templates.data.TemplatesDataSource
import xyz.network.dataSources.*

val dataSourceModule = module {
    single<AuthDataSource> {
        ServerAuthDataSource(get(), get())
    }
    single<AuthDataSourceEsign> {
        ServerAuthDataSourceEsign(get(), get())
    }

    single<HomeDataSource> {
        ServerHomeDataSourceEsign(get())
    }

    single<CreateDocumentsDataSource> {
        ServerAddSignerDataSource(get(), get())
    }

    single<TemplatesDataSource> {
        ServerTemplatesDataSourceEsign(get(), get())
    }

    single<GetDocumentsDataSource> {
        ServerDocumentsDataSource(get())
    }
}