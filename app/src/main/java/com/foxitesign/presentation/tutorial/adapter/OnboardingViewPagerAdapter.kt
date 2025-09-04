package com.foxitesign.presentation.tutorial.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.foxitesign.presentation.tutorial.fragment.OnboardingFragment
import com.foxitesign.presentation.tutorial.fragment.OnboardingFragment1
import com.foxitesign.presentation.tutorial.fragment.OnboardingFragment2
import com.foxitesign.presentation.tutorial.fragment.OnboardingFragment3


class OnboardingViewPagerAdapter(fragmentActivity: FragmentActivity) :
    FragmentStateAdapter(fragmentActivity) {

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OnboardingFragment()

            1 -> OnboardingFragment1()
            2 -> OnboardingFragment2()
            else -> OnboardingFragment3()
        }
    }

    override fun getItemCount(): Int {
        return 4
    }
}