package com.foxitesign.presentation.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat.requestPermissions
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.core.content.ContextCompat.checkSelfPermission
import androidx.core.content.FileProvider
import com.foxitesign.R
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.mydownloads.MyDownloadsActivity
import xyz.database.SharedPreferenceManager
import java.io.File

interface ActivityCameraResultCallback {
    fun cameraFilePath(path: String)
}


fun showFirstBottomDialog(
    context: Context,
    preferenceManager: SharedPreferenceManager,
    callback: ActivityCameraResultCallback,
) {
    val bottomDialog = Dialog(context, R.style.BottomDialog)
    val contentView: View =
        LayoutInflater.from(context).inflate(R.layout.create_document_popup_layout, null)
    bottomDialog.setContentView(contentView)
    val newDocumentTxt: TextView = contentView.findViewById(R.id.newDocumentTxt)
    val reusableTemplateTxt: TextView = contentView.findViewById(R.id.reusableTemplateTxt)

    newDocumentTxt.setOnClickListener {
        if (preferenceManager.isRemainingFolder() && !preferenceManager.isSetDateExperied()) {
            preferenceManager.setDocumentType("")
            showSecondBottomDialog(context, callback)
        } else {
            ShowDashbordAlert(false, context, preferenceManager)
        }
        bottomDialog.dismiss()
    }
    reusableTemplateTxt.setOnClickListener {
        if (preferenceManager.isRemainingTemplate() && !preferenceManager.isSetDateExperied()) {
            preferenceManager.setDocumentType("ReusableTemplate")
            showSecondBottomDialog(context, callback)
        } else {
            ShowDashbordAlert(true, context, preferenceManager)
        }
        bottomDialog.dismiss()
    }

    val layoutParams = contentView.layoutParams
    layoutParams.width = context.resources.displayMetrics.widthPixels
    contentView.layoutParams = layoutParams
    bottomDialog.window!!.setGravity(Gravity.BOTTOM)
    bottomDialog.setCanceledOnTouchOutside(true)
    bottomDialog.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
    bottomDialog.show()
}

private fun ShowDashbordAlert(
    isTemplate: Boolean,
    context: Context,
    preferenceManager: SharedPreferenceManager,
) {
    var popupMessage = ""

    if (preferenceManager.isSetDateExperied()) {
        if (preferenceManager.getAccountType() == "Trial") {
            showAlert("The free trial period for this account has expired.", context)
        } else {
            showAlert("Please update your payment information to continue sending documents",
                context)
        }

        return
    }
    var total_Document = preferenceManager.getTotalFolder()
    var remaining_Document = preferenceManager.getRemainingFolder()
    var str_Type: String = ""
    if (isTemplate) {
        total_Document = preferenceManager.getTotalTemplate()
        remaining_Document = preferenceManager.getRemainingTemplate()
        str_Type = "template(s)"
    } else {
        if (preferenceManager.getQuotaType() == "Folder") {
            str_Type = "folder(s)"
        } else {
            str_Type = "document(s)"
        }
    }

    if (preferenceManager.getAccountType() == "Trial") {
        popupMessage =
            "${"You have no"} ${str_Type} ${"remaining. Please upgrade your plan to continue, or contact support."}"

        // "You have no $(Type_Of_Document) remaining. Please upgrade your plan to continue, or contact support."

    } else {
        popupMessage =
            "${"You have already added"} ${remaining_Document}  ${str_Type} ${"during current cycle and your current plan allows"} ${total_Document} ${str_Type} ${"per cycle. Please upgrade your plan to continue, or contact support."}"


    }
    showAlert(popupMessage, context)
    // showToast(popupMessage, context)
}

private fun showAlert(message: String, context: Context) {
    val builder = AlertDialog.Builder(context, R.style.Theme_Custom_Dialog)
        .create()

    val view: View =
        LayoutInflater.from(context).inflate(R.layout.alert_dialog, null)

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

private fun showSecondBottomDialog(context: Context, callback: ActivityCameraResultCallback) {
    val bottomDialog = Dialog(context, R.style.BottomDialog)
    val contentView: View =
        LayoutInflater.from(context).inflate(R.layout.upload_menu_popup_layout, null)
    bottomDialog.setContentView(contentView)

    val cameraTv: TextView = contentView.findViewById(R.id.cameraTv)
    val galleryTv: TextView = contentView.findViewById(R.id.galleryTv)
    val fileTv: TextView = contentView.findViewById(R.id.fileTv)
    val myDownloadsTv: TextView = contentView.findViewById(R.id.myDownloadsTv)


    myDownloadsTv.setOnClickListener {
        val intent = Intent(context,
            MyDownloadsActivity::class.java).putExtra("isFrom", false)
        context.startActivity(intent)
        bottomDialog.dismiss()
    }
    cameraTv.setOnClickListener {
        bottomDialog.dismiss()
        openCamera(context, callback)

    }
    galleryTv.setOnClickListener {
        bottomDialog.dismiss()
        openGallery(context)

    }
    fileTv.setOnClickListener {
        val intent = Intent()
        intent.action = Intent.ACTION_GET_CONTENT
        intent.type = "application/pdf"
        startActivityForResult(
            context as Activity,
            intent,
            DashboardActivity.REQUEST_FILE,
            null
        )
        bottomDialog.dismiss()
        bottomDialog.dismiss()
    }

    val layoutParams = contentView.layoutParams
    layoutParams.width = context.resources.displayMetrics.widthPixels
    contentView.layoutParams = layoutParams
    bottomDialog.window!!.setGravity(Gravity.BOTTOM)
    bottomDialog.setCanceledOnTouchOutside(true)
    bottomDialog.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
    bottomDialog.show()
}

private fun openGallery(context: Context) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        if (checkSelfPermission(context,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_DENIED
        ) {
            val permissions = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
            requestPermissions(context as Activity, permissions, DashboardActivity.PERMISSION_CODE)
        } else {
            chooseImageGallery(context)

        }
    } else {
        chooseImageGallery(context)

    }
}

fun chooseImageGallery(context: Context) {
    val intent = Intent(Intent.ACTION_PICK)
    intent.type = "image/*"
    startActivityForResult(
        context as Activity,
        intent,
        DashboardActivity.REQUEST_CODE_GALLERY,
        null
    )
}


@SuppressLint("QueryPermissionsNeeded")
private fun openCamera(context: Context, callback: ActivityCameraResultCallback) {

    val takePhotoIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
    val filePhoto = getPhotoFile(
        context, DashboardActivity.FILE_NAME
    )
    val providerFile =
        FileProvider.getUriForFile(
            context,
            "com.foxitesign.androidcamera.fileprovider",
            filePhoto
        )
    callback.cameraFilePath(filePhoto.absolutePath)

    takePhotoIntent.putExtra(MediaStore.EXTRA_OUTPUT, providerFile)
    takePhotoIntent.putExtra("FilePath", filePhoto.absolutePath)
    if (takePhotoIntent.resolveActivity(context.packageManager) != null) {
        startActivityForResult(
            context as Activity,
            takePhotoIntent,
            DashboardActivity.REQUEST_CODE,
            null
        )
    } else {
        Toast.makeText(context, "Camera could not open", Toast.LENGTH_SHORT).show()
    }
}

fun getPhotoFile(context: Context, fileName: String): File {
    val directoryStorage = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    return File.createTempFile(fileName, ".jpg", directoryStorage)
}

fun getPath(context: Context, uri: Uri): String {
    var result: String? = null
    val proj = arrayOf(MediaStore.Images.Media.DATA)
    val cursor: Cursor? = context.contentResolver.query(uri, proj, null, null, null)
    if (cursor != null) {
        if (cursor.moveToFirst()) {
            val column_index: Int = cursor.getColumnIndexOrThrow(proj[0])
            result = cursor.getString(column_index)
        }
        cursor.close()
    }
    if (result == null) {
        result = "Not found"
    }
    return result
}









