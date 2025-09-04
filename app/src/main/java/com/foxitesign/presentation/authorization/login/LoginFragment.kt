package com.foxitesign.presentation.authorization.login

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import com.foxitesign.R
import com.foxitesign.databinding.LoginFragmentBinding
import xyz.googleauth.contract.GoogleContract
import xyz.googleauth.model.GoogleUser
import xyz.utils.base.BaseFragment


class LoginFragment : BaseFragment<LoginFragmentBinding>(), GoogleContract {


    override fun getLayoutRes(): Int = R.layout.login_fragment

    override fun activityCreated() {
        setListeners()

    }

    override fun onFragmentAttach(context: Context) {

    }

    override fun onViewReady(savedInstanceState: Bundle?) {
        setListeners()

    }


    private fun setListeners() {
        val bundle = Bundle()
        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        binding.loginBtn.setOnClickListener {

            if (netInfo != null) {
                if (netInfo.isConnected) {
                    bundle.putString("LoginType", "LoginButton")
                    findNavController().navigate(R.id.action_loginFragment_to_webViewLoginFragment,
                        bundle)
                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }

//            val intent = Intent(context, DashboardActivity::class.java)
//            requireContext().startActivity(intent)

        }

        binding.googleSigninBtn.setOnClickListener {


            if (netInfo != null) {
                if (netInfo.isConnected) {
                    bundle.putString("LoginType", "GoogleBtnLogin")
                    findNavController().navigate(R.id.action_loginFragment_to_webViewLoginFragment,
                        bundle)

                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }


        }

        binding.createNewAccount.setOnClickListener {
            if (netInfo != null) {
                if (netInfo.isConnected) {
                    bundle.putString("LoginType", "CreateNewAccount")
                    findNavController().navigate(R.id.action_loginFragment_to_webViewLoginFragment,
                        bundle)

                } else {
                    showAlert(resources.getString(R.string.internet_error))
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }


        }

    }


    override fun authorize(): Intent {
        TODO("Not yet implemented")
    }

    override fun handleResult(data: Intent?) {
        TODO("Not yet implemented")
    }

    override fun onAuthorizationSuccess(userDetails: GoogleUser) {
        TODO("Not yet implemented")
    }

    override fun onAuthorizationFailed(errorDetails: String) {
        TODO("Not yet implemented")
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

            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }
}