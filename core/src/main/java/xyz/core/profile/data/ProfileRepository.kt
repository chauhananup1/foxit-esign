package xyz.core.profile.data

import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.profile.domain.AnonymousProfileData
import xyz.core.profile.domain.UpdateAnonymousProfileParams
import xyz.core.profile.domain.UploadUserProfileData

class ProfileRepository(private val dataSource: ProfileDataSource) {
    suspend fun getAnonymousUserProfile(params: String): Either<Failure, AnonymousProfileData> =
        dataSource.getAnonymousUserProfile(params)

    suspend fun updateAnonymousUserProfile(
        userId: String,
        params: UpdateAnonymousProfileParams
    ): Either<Failure, AnonymousProfileData> =
        dataSource.updateAnonymousUserProfile(userId, params)

    suspend fun uploadFile(path: String,id: String): Either<Failure, UploadUserProfileData> {
        return dataSource.uploadFile(path,id)
    }
}