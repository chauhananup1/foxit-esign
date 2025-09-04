package xyz.core.documents.domain

data class GetAllDocumentsData(
    val allFolders: List<Int>,
    val folders_count: Int,
    val total_folders: Int
)