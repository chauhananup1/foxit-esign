package com.foxitesign.presentation.authorization

import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.foxitesign.R
import com.foxitesign.databinding.ActivityAuthorizationBinding
import xyz.utils.base.BaseActivity

class AuthorizationActivity : BaseActivity<ActivityAuthorizationBinding>() {

    override fun getLayoutRes(): Int = R.layout.activity_authorization

    override fun onViewReady(savedInstanceState: Bundle?) {
        val navController = findNavController(R.id.nav_host_fragment_dashboard)
        val appBarConfiguration = AppBarConfiguration(navController.graph)
        findViewById<Toolbar>(R.id.toolbar)
            .setupWithNavController(navController, appBarConfiguration)
    }
}