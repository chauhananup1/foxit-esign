package xyz.core.profile.interactors

import xyz.core.profile.data.ProfileRepository
import xyz.core.profile.domain.UpdateAnonymousProfileParams

class UpdateAnonymousProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(userId: String, params: UpdateAnonymousProfileParams) =
        repository.updateAnonymousUserProfile(userId, params)
}