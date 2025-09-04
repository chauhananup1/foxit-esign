package xyz.core.auth.interactors

import xyz.core.auth.data.AuthRepository

class AuthTokenUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(code: String) = repository.getToken(code)

}