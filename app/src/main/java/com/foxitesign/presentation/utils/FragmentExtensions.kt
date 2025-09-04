package com.foxitesign.presentation.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Point
import android.os.Build
import android.os.Handler
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.foxitesign.R
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.mydownloads.MyDownloadsActivity
import xyz.utils.extensions.editTextValidator
import xyz.utils.extensions.getString
import xyz.utils.extensions.hideKeyboard
import xyz.utils.extensions.showToast
import xyz.utils.validator.ValidatorBuilder


interface CameraResultCallback {
    fun cameraFilePath(path: String)
}

interface ChangeEnvelopeNameCallback {
    fun envelopeName(path: String)
}


fun getDateFormatArray(): Array<String> {

    return arrayOf("MM YY",
        "MM YYYY",
        "MMM YYYY",
        "MMMM YYYY",
        "MM-YY",
        "MM-YYYY",
        "MMM-YYYY",
        "MMMM-YYYY",
        "MM/YY",
        "MM/YYYY",
        "MMM/YYYY",
        "MMMM/YYYY",
        "MM DD YYYY",
        "MMM DD YYYY",
        "MMMM DD YYYY",
        "DD MM YYYY",
        "DD MMM YYYY",
        "DD MMMM YYYY",
        "MM-DD-YYYY",
        "MMM-DD-YYYY",
        "MMMM-DD-YYYY",
        "DD-MM-YYYY",
        "DD-MMM-YYYY",
        "DD-MMMM-YYYY",
        "MM/DD/YYYY",
        "MMM/DD/YYYY",
        "MMMM/DD/YYYY",
        "DD/MM/YYYY",
        "DD/MMM/YYYY",
        "DD/MMMM/YYYY",
        "MM DD YY",
        "MMM DD YY",
        "MMMM DD YY",
        "DD MM YY",
        "DD MMM YY",
        "DD MMMM YY",
        "MM-DD-YY",
        "MMM-DD-YY",
        "MMMM-DD-YY",
        "DD-MM-YY",
        "DD-MM-YY",
        "MM/DD/YY",
        "MMM/DD/YY",
        "MMMM/DD/YY",
        "DD/MM/YY",
        "DD/MMM/YY",
        "DD/MMMM/YY",
        "MM DD YYYY HH:mm",
        "MMM DD YYYY HH:mm",
        "MMMM DD YYYY HH:mm",
        "DD MM YYYY HH:mm",
        "DD:MMM YYYY HH:mm",
        "DD MMMM YYYY HH:mm",
        "MM-DD-YYYY HH:mm",
        "MMM-DD-YYYY HH:mm",
        "MMMM-DD-YYYY HH:mm",
        "DD-MM-YYYY HH:mm",
        "DD-MMM-YYYY HH:mm",
        "DD-MMMM-YYYY HH:mm",
        "MM/DD/YYYY HH:mm",
        "MMM/DD/YYYY HH:mm",
        "MMMM/DD/YYYY HH:mm",
        "DD/MM/YYYY HH:mm",
        "DD/MMM/YYYY HH:mm",
        "DD/MMMM/YYYY HH:mm",
        "MM DD YY HH:mm",
        "MMM DD YY HH:mm",
        "MMMM DD YY HH:mm",
        "DD MM YY HH:mm",
        "DD MMM YY HH:mm",
        "DD MMMM YY HH:mm",
        "MM-DD-YY HH:mm",
        "MMM-DD-YY HH:mm",
        "MMMM-DD-YY HH:mm",
        "DD-MM-YY HH:mm",
        "DD-MMM-YY HH:mm",
        "DD-MMMM-YY HH:mm",
        "MM/DD/YY HH:mm",
        "MMM/DD/YY HH:mm",
        "MMMM/DD/YY HH:mm",
        "DD/MM/YY HH:mm",
        "DD/MMM/YY HH:mm",
        "DD/MMMM/YY HH:mm")
}

fun getFontArray(): Array<String> {

    return arrayOf("6",
        "7",
        "8",
        "9",
        "10",
        "11",
        "12",
        "14",
        "16",
        "18",
        "20",
        "22",
        "24",
        "26",
        "28",
        "36",
        "48",
        "72")
}

fun getColorArray(): Array<String> {

    return arrayOf("Black",
        "Dark Red",
        "Red",
        "Orange",
        "Yellow",
        "Light Green",
        "Green",
        "Light Blue",
        "Blue",
        "Dark Blue",
        "Purple",
        "Gold",
        "Light Gray",
        "Gray",
        "Dark Gray",
        "White")
}

fun getTypeNumberArray(): Array<String> {

    return arrayOf("None", "Letters", "Numbers")
}

fun getCheckUncheckArray(): Array<String> {

    return arrayOf("Checked", "Unchecked")
}

fun getDependentTypeArray(): Array<String> {

    return arrayOf("No Parent Selected", "CheckBox", "Text")
}

fun getColorFromColorName(colorName: String): String {
    var color = ""

    when (colorName) {
        "Black" -> {
            color = "#000000"
        }
        "Dark Red" -> {
            color = "#8b0000"
        }
        "Red" -> {
            color = "#FF0000"
        }
        "Orange" -> {
            color = "#FFA500"
        }
        "Yellow" -> {
            color = "#FFFF00"
        }
        "Light Green" -> {
            color = "#90ee90"
        }
        "Green" -> {
            color = "#a4c639"
        }
        "Light Blue" -> {
            color = "#ADD8E6"
        }
        "Blue" -> {
            color = "#0000FF"
        }
        "Dark Blue" -> {
            color = "#00008b"
        }
        "Purple" -> {
            color = "#800080"
        }
        "Gold" -> {
            color = "#FFD700"
        }
        "Light Gray" -> {
            color = "#d3d3d3"
        }
        "Gray" -> {
            color = "#808080"
        }
        "Dark Gray" -> {
            color = "#a9a9a9"
        }
        "White" -> {
            color = "#FFFFFF"
        }
    }

    return color
}

fun getAuthenticationLevel(authLevel: String): String {
    var authenticationLevel = "NO"

    when (authLevel) {
        "No Authentication" -> {
            authenticationLevel = "NO"
        }
        "SMS Document Link" -> {
            authenticationLevel = "SMS LINK"
        }
        "Email Two-Factor Authentication" -> {
            authenticationLevel = "Email Access Code"
        }
        "Mobile Two-Factor Authentication" -> {
            authenticationLevel = "SMS Access Code"
        }
        "Phone Two-Factor Authentication" -> {
            authenticationLevel = "Voice Access Code"
        }
        "Knowledge Based Authentication" -> {
            authenticationLevel = "KBA"
        }

    }

    return authenticationLevel
}

fun getAuthenticationLevelValue(authLevel: String): String {
    var authenticationLevel = "NO"

    when (authLevel) {
        "NO" -> {
            authenticationLevel = "No Authentication"
        }

        "SMS LINK" -> {
            authenticationLevel = "SMS Document Link"
        }

        "Email Access Code" -> {
            authenticationLevel = "Email Two-Factor Authentication"
        }

        "SMS Access Code" -> {
            authenticationLevel = "Mobile Two-Factor Authentication"
        }
        "Voice Access Code" -> {
            authenticationLevel = "Phone Two-Factor Authentication"

        }
        "KBA" -> {
            authenticationLevel = "Knowledge Based Authentication"
        }

    }
    return authenticationLevel
}


fun getPermissionLevel(permission: String): String {
    var permissionLevel = "FILL_FIELDS_AND_SIGN"

    when (permission) {
        "Fill Out Fields and Sign" -> {
            permissionLevel = "FILL_FIELDS_AND_SIGN"
        }
        "Fill Out Fields Only" -> {
            permissionLevel = "FILL_FIELDS_ONLY"
        }
        "CC/View Only" -> {
            permissionLevel = "VIEW_ONLY"
        }
        "Edit and Sign" -> {
            permissionLevel = "EDIT_FILL_FIELDS_AND_SIGN"
        }
    }

    return permissionLevel
}

fun getPermissionLevelValue(permission: String): String {
    var permissionLevel = "Fill Out Fields and Sign"

    when (permission) {
        "FILL_FIELDS_AND_SIGN" -> {
            permissionLevel = " Fill Out Fields and Sign"

        }
        "FILL_FIELDS_ONLY" -> {
            permissionLevel = "Fill Out Fields Only"

        }

        "VIEW_ONLY" -> {
            permissionLevel = "CC/View Only"
        }

        "EDIT_FILL_FIELDS_AND_SIGN" -> {
            permissionLevel = "Edit and Sign"
        }
    }

    return permissionLevel
}

fun getEditTextChangeValue(editText: EditText): String {
    var value = ""

    editText.addTextChangedListener(object : TextWatcher {
        override fun onTextChanged(
            s: CharSequence?,
            start: Int,
            before: Int,
            count: Int,
        ) {
        }

        override fun beforeTextChanged(
            s: CharSequence?,
            start: Int,
            count: Int,
            after: Int,
        ) {
        }

        override fun afterTextChanged(s: Editable) {
            value = s.toString()

        }
    })
    return value
}

fun View.getLocationOnScreen(): Point {
    val location = IntArray(2)
    this.getLocationOnScreen(location)
    return Point(location[0], location[1])
}

fun Fragment.getFileName(filePath: String): String {

    return filePath.substring(filePath.lastIndexOf("/")).removePrefix("/")
}

fun Fragment.creteTemplateDialoge(callback: CameraResultCallback) {
    val bottomDialog = Dialog(requireContext(), R.style.BottomDialog)
    val contentView: View =
        LayoutInflater.from(context).inflate(R.layout.create_document_popup_layout, null)
    bottomDialog.setContentView(contentView)
    val newDocumentTxt: TextView = contentView.findViewById(R.id.newDocumentTxt)
    val reusableTemplateTxt: TextView = contentView.findViewById(R.id.reusableTemplateTxt)

    newDocumentTxt.setOnClickListener {
        bottomDialog.dismiss()
        uploadDocumentDialog(callback)

    }
    reusableTemplateTxt.setOnClickListener {
        bottomDialog.dismiss()
        uploadDocumentDialog(callback)

    }

    val layoutParams = contentView.layoutParams
    layoutParams.width = requireContext().resources.displayMetrics.widthPixels
    contentView.layoutParams = layoutParams
    bottomDialog.window!!.setGravity(Gravity.BOTTOM)
    bottomDialog.setCanceledOnTouchOutside(true)
    bottomDialog.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
    bottomDialog.show()
}

fun Fragment.uploadDocumentDialog(callback: CameraResultCallback) {
    val bottomDialog = Dialog(requireContext(), R.style.BottomDialog)
    val contentView: View =
        LayoutInflater.from(context).inflate(R.layout.upload_menu_popup_layout, null)
    bottomDialog.setContentView(contentView)

    val cameraTv: TextView = contentView.findViewById(R.id.cameraTv)
    val galleryTv: TextView = contentView.findViewById(R.id.galleryTv)
    val fileTv: TextView = contentView.findViewById(R.id.fileTv)
    val myDownloadsTv: TextView = contentView.findViewById(R.id.myDownloadsTv)



    myDownloadsTv.setOnClickListener {
        val intent = Intent(requireContext(),
            MyDownloadsActivity::class.java).putExtra("isFrom", false)
        startActivity(intent)
        bottomDialog.dismiss()
    }
    cameraTv.setOnClickListener {
        openCamera(callback)
        bottomDialog.dismiss()
    }
    galleryTv.setOnClickListener {
        bottomDialog.dismiss()
        openGallery()

    }
    fileTv.setOnClickListener {
        val intent = Intent()
        intent.action = Intent.ACTION_GET_CONTENT
        intent.type = "application/pdf"
        startActivityForResult(intent, DashboardActivity.REQUEST_FILE)
        bottomDialog.dismiss()
    }

    val layoutParams = contentView.layoutParams
    layoutParams.width = requireContext().resources.displayMetrics.widthPixels
    contentView.layoutParams = layoutParams
    bottomDialog.window!!.setGravity(Gravity.BOTTOM)
    bottomDialog.setCanceledOnTouchOutside(true)
    bottomDialog.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
    bottomDialog.show()
}

fun Fragment.showCameraGalleryDialog(callback: CameraResultCallback) {
    val bottomDialog = Dialog(requireContext(), R.style.BottomDialog)
    val contentView: View =
        LayoutInflater.from(context).inflate(R.layout.camera_gallery_popup_layout, null)
    bottomDialog.setContentView(contentView)

    val cameraTv: TextView = contentView.findViewById(R.id.cameraTv)
    val galleryTv: TextView = contentView.findViewById(R.id.galleryTv)

    cameraTv.setOnClickListener {
        openCamera(callback)
        bottomDialog.dismiss()
    }
    galleryTv.setOnClickListener {
        bottomDialog.dismiss()
        openGallery()

    }


    val layoutParams = contentView.layoutParams
    layoutParams.width = requireContext().resources.displayMetrics.widthPixels
    contentView.layoutParams = layoutParams
    bottomDialog.window!!.setGravity(Gravity.BOTTOM)
    bottomDialog.setCanceledOnTouchOutside(true)
    bottomDialog.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
    bottomDialog.show()
}

fun Fragment.changeEnvelopeName(callback: ChangeEnvelopeNameCallback) {
    lateinit var validator: ValidatorBuilder
    val bottomDialog = Dialog(requireContext(), R.style.BottomDialog)
    val contentView: View =
        LayoutInflater.from(context).inflate(R.layout.change_envolope_name_layout, null)
    bottomDialog.setContentView(contentView)
    val editTextEnterEnvelopeName: EditText =
        contentView.findViewById(R.id.editTextEnterEnvelopeName)
    val changeBtn: Button = contentView.findViewById(R.id.changeBtn)
    changeBtn.setOnClickListener {
        if (validator.validate()) {
            callback.envelopeName(editTextEnterEnvelopeName.getString())
            bottomDialog.dismiss()
            Handler().postDelayed({
                hideKeyboard(editTextEnterEnvelopeName)
                editTextEnterEnvelopeName.setText("")
            }, 200)

        }
    }
    validator = ValidatorBuilder()
        .addField(
            editTextEnterEnvelopeName,
            { s -> s.editTextValidator() },
            getString(R.string.please_enter_text)
        )

    val layoutParams = contentView.layoutParams
    layoutParams.width = requireContext().resources.displayMetrics.widthPixels
    contentView.layoutParams = layoutParams
    bottomDialog.window!!.setGravity(Gravity.BOTTOM)
    bottomDialog.setCanceledOnTouchOutside(true)
    bottomDialog.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
    bottomDialog.show()
}

fun Fragment.hideKeyboard(view: View) {
    val inputMethodManager =
        requireContext().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
}

private fun Fragment.openGallery() {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_DENIED
        ) {
            val permissions = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            ActivityCompat.requestPermissions(
                context as Activity,
                permissions,
                DashboardActivity.PERMISSION_CODE
            )
        } else {
            chooseImageGallery()

        }
    } else {
        chooseImageGallery()

    }
}

private fun Fragment.chooseImageGallery() {
    val intent = Intent(Intent.ACTION_PICK)
    intent.type = "image/*"
    startActivityForResult(
        intent,
        DashboardActivity.REQUEST_CODE_GALLERY,
        null
    )
}

@SuppressLint("QueryPermissionsNeeded")
fun Fragment.openCamera(callback: CameraResultCallback) {

    val takePhotoIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    val filePhoto = getPhotoFile(
        requireContext(), DashboardActivity.FILE_NAME
    )
    val providerFile =
        FileProvider.getUriForFile(
            requireContext(),
            "com.foxitesign.androidcamera.fileprovider",
            filePhoto
        )
    callback.cameraFilePath(filePhoto.absolutePath)

    takePhotoIntent.putExtra(MediaStore.EXTRA_OUTPUT, providerFile)
    takePhotoIntent.putExtra("FilePath", filePhoto.absolutePath)
    if (takePhotoIntent.resolveActivity(requireContext().packageManager) != null) {
        startActivityForResult(
            takePhotoIntent,
            DashboardActivity.REQUEST_CODE,
        )
    } else {
        Toast.makeText(context, "Camera could not open", Toast.LENGTH_SHORT).show()
    }

    fun EditText.afterTextChanged(afterTextChanged: (String) -> Unit) {
        this.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(editable: Editable?) {
                afterTextChanged.invoke(editable.toString())
            }
        })
    }
}

