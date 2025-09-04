package com.foxitesign.presentation.createDocuments

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.foxitesign.R
import com.foxitesign.databinding.ActivityCreateDocumentBinding
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.utils.getPath
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Image
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseActivity
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.*


class CreateDocumentActivity : BaseActivity<ActivityCreateDocumentBinding>() {
    private var navController: NavController? = null

    private val preferenceManager: SharedPreferenceManager by inject()
    override fun getLayoutRes(): Int = R.layout.activity_create_document

    @SuppressLint("Range")
    override fun onViewReady(savedInstanceState: Bundle?) {
        navController = findNavController(R.id.nav_host_fragment_create_document)
        val bundle = Bundle()
        val filePath: String?
        if (intent.extras != null) {
            filePath = "filePath"
            bundle.putString("filePath", filePath)
        }
        navController!!.setGraph(navController!!.graph, bundle)
        val appBarConfiguration = AppBarConfiguration(navController!!.graph)
        binding.toolbar.setupWithNavController(navController!!, appBarConfiguration)
        setListener()
    }

    private fun setListener() {
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {

        if (requestCode == DashboardActivity.REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val bundle = data!!.extras
            var filePath: String? = null
            filePath = bundle!!.getString("FilePath", "")
            val takenPhoto = BitmapFactory.decodeFile(bundle.getString("FilePath", ""))
            //createPdf(filePath)
        } else if (requestCode == DashboardActivity.REQUEST_CODE_GALLERY && resultCode == Activity.RESULT_OK) {
            val selectedImageUri: Uri? = data?.data

            val picturePath = getPath(
                this,
                selectedImageUri!!
            )
            preferenceManager.setUri(picturePath)

            createPdf(picturePath)
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun createPdf(takenPhoto: String) {
        val randomString = UUID.randomUUID().toString().substring(0, 15)

        val pdfPath = File(
            getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                .toString() + "/$randomString.pdf"
        )
        val pdfWriter = PdfWriter(pdfPath.absolutePath)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)
        val steam = ByteArrayOutputStream()
        val photo = BitmapFactory.decodeFile(takenPhoto)
        photo.compress(Bitmap.CompressFormat.PNG, 100, steam)
        val bitmapData = steam.toByteArray()
        val imageData = ImageDataFactory.create(bitmapData)
        val image = Image(imageData)
        document.add(image)
        document.close()
        preferenceManager.setUri(pdfPath.absolutePath)
        preferenceManager.setFilePath(pdfPath.absolutePath)
    }


}
