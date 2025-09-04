package com.foxitesign.presentation.tutorial.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.foxitesign.R
import com.foxitesign.databinding.FragmentOnboarding3Binding
import com.foxitesign.presentation.authorization.AuthorizationActivity
import xyz.utils.base.BaseFragment

class OnboardingFragment3 : BaseFragment<FragmentOnboarding3Binding>() {
    override fun getLayoutRes(): Int = R.layout.fragment_onboarding3

    override fun activityCreated() {

    }

    override fun onFragmentAttach(context: Context) {

    }

    override fun onViewReady(savedInstanceState: Bundle?) {
        binding.getStartBtn!!.setOnClickListener {

            val intent = Intent(requireContext(), AuthorizationActivity::class.java)
            startActivity(intent)
            activity!!.finish()

        }
    }

}
