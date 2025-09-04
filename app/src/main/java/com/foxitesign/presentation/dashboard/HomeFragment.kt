package com.foxitesign.presentation.dashboard

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.foxitesign.R
import com.foxitesign.databinding.HomeFragmentBinding
import com.foxitesign.presentation.authorization.AuthorizationActivity
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import xyz.core.auth.domain.AuthFailure
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.hideProgressDialog
import xyz.utils.extensions.showProgressDialog
import xyz.utils.extensions.showSnackBar

class HomeFragment : BaseFragment<HomeFragmentBinding>() {

    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<HomeViewModel>()
    override fun getLayoutRes(): Int = R.layout.home_fragment

    override fun activityCreated() {
        setHasOptionsMenu(true)
        viewModel.failure.observe(this) {
            when (it) {
                is Failure.ServerError -> showError(resources.getString(R.string.internet_error))
                is Failure.NetworkConnection -> showError(it.message)
                is AuthFailure.UnknownError -> showError(it.message)
                is Failure.DataBaseError -> showError(it.message)
                else -> showError(resources.getString(R.string.internet_error))
            }
        }
//        viewModel.errorDetails.observe(this) {
//            if (it != null) {
//                showToast(it.error_description!!)
//            }
//        }
        viewModel.loader.observe(this) {
            //if (it) showProgressDialog() else hideProgressDialog()
        }

        viewModel.homeWaitingData.observe(this) {
            // hideProgressDialog()
            // if (it.folders_count > 0) {
            binding.waitingTextValue!!.visibility = View.VISIBLE
            binding.waitingTextValue!!.text = it.folders_count.toString()
            //showProgressDialog()
            viewModel.getWaitingForOtherSignature(preferenceManager.getEsignToken())
            //}
        }
        viewModel.homeSentData.observe(this) {
            // hideProgressDialog()
//            if (it.folders_count > 0) {
            binding.sentTextValue!!.visibility = View.VISIBLE
            binding.sentTextValue!!.text = it.folders_count.toString()
            //showProgressDialog()
            viewModel.getDraft(preferenceManager.getEsignToken())
//            }
        }
        viewModel.homeDraftData.observe(this) {
            //hideProgressDialog()
            // if (it.folders_count > 0) {
            binding.draftTextValue!!.visibility = View.VISIBLE
            binding.draftTextValue!!.text = it.folders_count.toString()
            //showProgressDialog()
            viewModel.getExecuted(preferenceManager.getEsignToken())
            //}
        }

        viewModel.homeExecutedData.observe(this) {
            hideProgressDialog()
            //if (it.folders_count > 0) {
            binding.completedTextValue!!.visibility = View.VISIBLE
            binding.completedTextValue!!.text = it.folders_count.toString()

            // }
        }

    }

    private fun showError(message: String?) {
        if (message == null) {
            showAlert(getString(R.string.access_token_revoked_error))
        } else {
            showSnackBar(message)
        }

    }

    override fun onFragmentAttach(context: Context) {
    }

    override fun onViewReady(savedInstanceState: Bundle?) {
        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        if (netInfo != null) {
            if (netInfo.isConnected) {
                showProgressDialog()
                viewModel.getWaitingForMySignature(preferenceManager.getEsignToken())
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            showAlert(resources.getString(R.string.internet_error))
        }

        setListeners()
    }

    private fun setListeners() {
        preferenceManager.setFromHomePage("")
        binding.cardViewWaiting.setOnClickListener {

            preferenceManager.setFromHomePage("Waiting")
            DashboardActivity.bottomNavigationView!!.selectedItemId = R.id.documentsFragment

        }

        binding.cardViewSent.setOnClickListener {
            preferenceManager.setFromHomePage("Send")
            DashboardActivity.bottomNavigationView!!.selectedItemId = R.id.documentsFragment

        }

        binding.cardViewDraft.setOnClickListener {
            preferenceManager.setFromHomePage("Draft")
            DashboardActivity.bottomNavigationView!!.selectedItemId = R.id.documentsFragment

        }

        binding.cardViewComplete.setOnClickListener {
            preferenceManager.setFromHomePage("Completed")
            DashboardActivity.bottomNavigationView!!.selectedItemId = R.id.documentsFragment
        }
    }

    private fun showAlert(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        button.setOnClickListener {
            if (message.contains(getString(R.string.access_token_revoked_error))) {
                preferenceManager.setFromTemplate("")
                preferenceManager.setUrl("")
                preferenceManager.setDocumentType("")
                preferenceManager.setTemplateId(0)
                preferenceManager.setSettingType("")

                preferenceManager.setUserId(0)
                preferenceManager.setLoggedIn(false)
                preferenceManager.setFromSettingPage(false)
                val intent = Intent(requireContext(), AuthorizationActivity::class.java)
                startActivity(intent)
                activity!!.finishAffinity()

            }
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }


}