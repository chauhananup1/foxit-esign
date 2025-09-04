package xyz.core.createdocuments.interactors

import xyz.core.createdocuments.data.CreateDocumentsRepository

class CreateFolderUseCase(private val repository: CreateDocumentsRepository) {
    suspend operator fun invoke(data: String, docList: ArrayList<String>) = repository.createFolder(data, docList)
}

