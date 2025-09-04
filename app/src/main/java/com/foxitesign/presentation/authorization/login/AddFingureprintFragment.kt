package com.foxitesign.presentation.authorization.login

import android.content.Context
import android.os.Bundle
import com.foxitesign.R
import com.foxitesign.databinding.LoginFragmentBinding
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.*


class AddFingureprintFragment : BaseFragment<LoginFragmentBinding>() {

//    private lateinit var validator: ValidatorBuilder
//    private val viewModel: LoginViewModel by viewModel()
//    private val preferenceManager: SharedPreferenceManager by inject()

    override fun getLayoutRes(): Int = R.layout.login_fragment

    override fun activityCreated() {

//        viewModel.failure.observe(this) {
//            when (it) {
//                is Failure.ServerError -> showError(it.message)
//                is Failure.NetworkConnection -> showError(it.message)
//                is AuthFailure.UnknownError -> showError(it.message)
//                is Failure.DataBaseError -> showError(it.message)
//                else -> showError("Server Error")
//            }
//        }
//        viewModel.loader.observe(this) {
//            if (it) showProgressDialog() else hideProgressDialog()
//        }
//        viewModel.loginUser.observe(this) {
//            showToast("User Logged In Successfully")
//            preferenceManager.setLoggedIn(true)
//            it.id?.let { it1 -> preferenceManager.setId(it1) }
//            preferenceManager.setMobile(it.mobileNo.toString())
//            preferenceManager.setMsbPin(it.msbPin.toString())
//            it.emailId?.let { it1 -> preferenceManager.setEmail(it1) }
//        }
    }

    private fun showError(message: String?) {
        if (message!!.contains("Invalid fingerprint data")) {

        } else {
            showSnackBar(message)
        }
    }

    override fun onFragmentAttach(context: Context) {

    }

    override fun onViewReady(savedInstanceState: Bundle?) {

//        validator = ValidatorBuilder()
//            .addField(
//                binding.inputLayoutEnterMobile,
//                { s -> s.phoneValidator() },
//                getString(R.string.please_enter_valid_phone)
//            )
//            .addField(
//                binding.inputLayoutMsbpin,
//                { s -> s.lengthValidator(6) },
//                "Min 6 numbers required"
//            )
        setListeners()

    }


    private fun setListeners() {


//        binding.btnLogin.setOnClickListener {
//            if (validator.validate())
//                viewModel.login(
//                    binding.inputLayoutEnterMobile.getString(),
//                    binding.inputLayoutMsbpin.getString()
//                )
//        }

    }

}