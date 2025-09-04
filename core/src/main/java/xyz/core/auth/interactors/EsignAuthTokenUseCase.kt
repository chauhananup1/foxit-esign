package xyz.core.auth.interactors

import xyz.core.auth.data.AuthRepositoryEsign

class EsignAuthTokenUseCase(private val repository: AuthRepositoryEsign) {
    suspend operator fun invoke(foxitToken: String) = repository.getEsignToken(
        foxitToken
    )

}