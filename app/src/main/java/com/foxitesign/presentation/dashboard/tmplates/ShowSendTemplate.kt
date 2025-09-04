package com.foxitesign.presentation.dashboard.tmplates

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.foxitesign.presentation.authorization.AuthorizationActivity

class ShowSendTemplate : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, AuthorizationActivity::class.java))
        finish()
    }
}