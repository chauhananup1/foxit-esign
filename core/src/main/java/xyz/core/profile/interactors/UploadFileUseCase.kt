package xyz.core.profile.interactors

import xyz.core.profile.data.ProfileRepository

class UploadFileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(path: String, id: String) = repository.uploadFile(path, id)
}

