package com.foxitesign.presentation.authorization.login.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.foxitesign.R
import com.foxitesign.databinding.AlertDialogBinding


class FingerPrintDialog(context: Context, private val callback: Callback) :
    Dialog(context, R.style.Theme_Custom_Dialog) {
    private lateinit var binding: AlertDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(
                context
            ), R.layout.alert_dialog, null, false
        )
        setContentView(binding.root)
        binding.imageView.setOnClickListener {
            callback.onFingerprintSuccess()
        }
        binding.button.setOnClickListener {
            callback.onCancelClick()
        }

    }

    interface Callback {
        fun onCancelClick()
        fun onFingerprintSuccess()
    }
}