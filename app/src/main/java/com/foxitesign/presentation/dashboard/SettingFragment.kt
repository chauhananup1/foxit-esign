package com.foxitesign.presentation.dashboard

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.foxitesign.R
import com.foxitesign.databinding.SettingFragmentBinding
import com.foxitesign.presentation.dashboard.tmplates.OpenUrlsActivity
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment

class SettingFragment : BaseFragment<SettingFragmentBinding>() {

    private val preferenceManager: SharedPreferenceManager by inject()
    override fun getLayoutRes(): Int = R.layout.setting_fragment

    override fun activityCreated() {

    }

    override fun onFragmentAttach(context: Context) {

    }

    override fun onViewReady(savedInstanceState: Bundle?) {


        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo





        binding.supportTv!!.setOnClickListener {
            preferenceManager.setFromSettingPage(true)
            preferenceManager.setSettingType("Support")
            if (netInfo != null) {
                if (netInfo.isConnected) {
                    preferenceManager.setUrl("https://www.foxit.com/support/ticket.html?isReturn=1")
                    val intent = Intent(requireContext(),
                        OpenUrlsActivity::class.java)
                    startActivity(intent)
                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }


        }
        binding.feedBackTv!!.setOnClickListener {

            preferenceManager.setFromSettingPage(true)
            preferenceManager.setSettingType("FeedBack")

            if (netInfo != null) {
                if (netInfo.isConnected) {
                    preferenceManager.setUrl("https://www.esigngenie.com/support/")
                    val intent = Intent(requireContext(),
                        OpenUrlsActivity::class.java)
                    startActivity(intent)
                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }

        }
        binding.termsAndConditionTv!!.setOnClickListener {


            preferenceManager.setFromSettingPage(true)
            preferenceManager.setSettingType("Terms of Service")


            if (netInfo != null) {
                if (netInfo.isConnected) {
                    preferenceManager.setUrl("https://www.foxit.com/product/terms-of-service.html")
                    val intent = Intent(requireContext(),
                        OpenUrlsActivity::class.java)
                    startActivity(intent)
                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }

        }
        binding.privacyAndPolicyTv!!.setOnClickListener {


            preferenceManager.setFromSettingPage(true)
            preferenceManager.setSettingType("Privacy Policy")

            if (netInfo != null) {
                if (netInfo.isConnected) {
                    preferenceManager.setUrl("https://www.foxit.com/company/privacy-policy.html")

                    val intent = Intent(requireContext(),
                        OpenUrlsActivity::class.java)
                    startActivity(intent)
                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        }
    }

    fun showAlert(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        button.setOnClickListener {

            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }
}