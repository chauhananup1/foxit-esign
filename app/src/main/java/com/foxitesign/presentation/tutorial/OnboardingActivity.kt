package com.foxitesign.presentation.tutorial

import android.content.Intent
import android.os.Bundle
import com.foxitesign.R
import com.foxitesign.databinding.ActivityOnboardingBinding
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.tutorial.adapter.OnboardingViewPagerAdapter
import com.google.android.material.tabs.TabLayoutMediator
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseActivity

class OnboardingActivity : BaseActivity<ActivityOnboardingBinding>() {
    private val preferenceManager: SharedPreferenceManager by inject()
    private fun getItem(): Int {
        return binding.viewPager.currentItem
    }

    override fun getLayoutRes(): Int = R.layout.activity_onboarding

    private val adapter = OnboardingViewPagerAdapter(this)
    override fun onViewReady(savedInstanceState: Bundle?) {
        if (preferenceManager.isLoggedIn() /*&&
            preferenceManager.isTutorial()*/
        ) {
            val intent = Intent(this, DashboardActivity::class.java)
            startActivity(intent)
            finishAffinity()
        } /*else if(!(preferenceManager.isLoggedIn()) &&
            preferenceManager.isTutorial()) {
            val intent = Intent(this, AuthorizationActivity::class.java)
            startActivity(intent)
            finishAffinity()
        }*/
        binding.viewPager.adapter = adapter
        TabLayoutMediator(binding.pageIndicator, binding.viewPager) { _, _ -> }.attach()

        clickListener()
    }

    private fun clickListener() {
        binding.btnSkip.setOnClickListener {
            preferenceManager.setTutorial(true)
            finish()
            val intent = Intent(applicationContext, AuthorizationActivity::class.java)
            startActivity(intent)
        }

        binding.btnNextStep.setOnClickListener {
            if (getItem() >= adapter.itemCount - 1) {
                preferenceManager.setTutorial(true)
                finish()
                val intent = Intent(applicationContext, AuthorizationActivity::class.java)
                startActivity(intent)

            } else {
                binding.viewPager.setCurrentItem(getItem() + 1, true)
            }
        }
    }
}
