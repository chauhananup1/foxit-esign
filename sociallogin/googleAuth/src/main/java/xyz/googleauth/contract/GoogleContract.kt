package xyz.googleauth.contract

import android.content.Intent
import xyz.googleauth.model.GoogleUser

interface GoogleContract {

    fun authorize(): Intent

    fun handleResult(data: Intent?)

    fun onAuthorizationSuccess(userDetails: GoogleUser)

    fun onAuthorizationFailed(errorDetails: String)
}