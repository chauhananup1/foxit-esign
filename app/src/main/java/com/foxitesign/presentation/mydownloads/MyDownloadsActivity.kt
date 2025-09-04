package com.foxitesign.presentation.mydownloads

import android.content.Context
import android.content.Intent
import android.os.*
import android.print.*
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.foxitesign.R
import com.foxitesign.databinding.ActivityMyDownloadsBinding
import com.foxitesign.presentation.createDocuments.CreateDocumentActivity
import com.foxitesign.presentation.utils.TemPreferenceManager
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseActivity
import xyz.utils.extensions.doGone
import xyz.utils.extensions.doVisible
import xyz.utils.extensions.hideKeyboard
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.*

class MyDownloadsActivity : BaseActivity<ActivityMyDownloadsBinding>(),
    MyDownloadsAdapter.MyDownloadsCallback {
    override fun getLayoutRes(): Int = R.layout.activity_my_downloads
    private val preferenceManager: SharedPreferenceManager by inject()
    private var temPreferenceManager: TemPreferenceManager? = null
    private val myDownloadsAdapter = MyDownloadsAdapter(this, preferenceManager)
    private var isFrom: Boolean = false
    var fileList = ArrayList<String>()
    var selectedDownloadFileList: ArrayList<String> = ArrayList()
    override fun onViewReady(savedInstanceState: Bundle?) {
        isFrom = intent.extras!!.get("isFrom") as Boolean
        temPreferenceManager = TemPreferenceManager(this)
        getDownloadedFileList()
        setListener()
        binding.recyclerView.adapter = myDownloadsAdapter
        binding.recyclerView.setHasFixedSize(true)
    }

    private fun getDownloadedFileList() {


        val gpath: String = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            .toString()
        val spath = "/FoxitEsign"
        val fullpath = File(gpath + File.separator + spath)
        fileList = imageReaderNew(fullpath)

        if (fileList.size > 0) {
            myDownloadsAdapter.setList(fileList, isFrom)
            myDownloadsAdapter.notifyDataSetChanged()
        } else {
            binding.myDownloadAddBtn.doGone()
        }
    }

    private fun setListener() {
        if (isFrom) {
            binding.myDownloadAddBtn.doGone()
        }
        binding.backImg.setOnClickListener {
            onBackPressed()
        }

        binding.searchImg.setOnClickListener {
            binding.searchIconLayout.doGone()
            binding.searchLayout.doVisible()
        }

        binding.clearSearchImg.setOnClickListener {
            binding.searchIconLayout.doVisible()
            binding.searchLayout.doGone()
            binding.enterSearchEt.clearFocus()
            binding.enterSearchEt.setText("")
            hideKeyboard(binding.enterSearchEt)
            binding.enterSearchEt.hint = getString(R.string.search_with_file_name_or_date)
        }
        binding.enterSearchEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    filter(s.toString())
                } else {
                    myDownloadsAdapter.setList(fileList, isFrom)
                }
            }

            override fun afterTextChanged(editable: Editable?) {
            }
        })
        binding.myDownloadAddBtn.setOnClickListener {
            if (selectedDownloadFileList.size > 0) {
                if (preferenceManager.getDocumentType().equals("ReusableTemplate")) {
                    createDocument(preferenceManager.getDocumentType()!!,
                        selectedDownloadFileList[0])
                } else {
                    preferenceManager.setDocumentFromMyDownload("MyDownload")
                    temPreferenceManager!!.saveMyDownloadsArrayList(
                        selectedDownloadFileList,
                        "MyDownloadsArrayList"
                    )
                    preferenceManager.setFilePath("")
                    preferenceManager.setDocumentType("")
                    val bundle = Bundle()
                    val intent = Intent(this, CreateDocumentActivity::class.java)
                    bundle.putString("filePath", "")
                    intent.putExtras(bundle)
                    startActivity(intent)
                }
            } else {
                showAlert("Select atleast one file for more action")
            }
        }
    }

    private fun filter(text: String) {
        val filteredlist: ArrayList<String> = ArrayList()

        for (item in fileList) {
            if (item.lowercase().contains(text.lowercase(Locale.getDefault()))

            ) {

                filteredlist.add(item)
            }

        }
        if (filteredlist.isEmpty()) {
            // showToast("No Data Found..")
        } else {
            //adapter.setList(filteredlist)
            myDownloadsAdapter.filterList(filteredlist)
        }
    }

    private fun imageReaderNew(root: File): ArrayList<String> {
        val fileList: ArrayList<String> = ArrayList()
        val listAllFiles = root.listFiles()
        if (listAllFiles != null && listAllFiles.isNotEmpty()) {
            for (currentFile in listAllFiles) {
                if (currentFile.name.endsWith(".pdf")) {
                    fileList.add(currentFile.absoluteFile.toString())
                }
            }
        }
        return fileList
    }

    override fun onMyDownloadsClick(fileName: String) {
        if (preferenceManager.getDocumentType().equals("ReusableTemplate")) {
            createDocument("ReusableTemplate", fileName)
        } else {
            createDocument("", fileName)
        }
    }

    override fun onSelectDownloadsClick(fileName: String, isChecked: Boolean) {
        if (isChecked) {
            if (preferenceManager.getDocumentType().equals("ReusableTemplate")) {
                selectedDownloadFileList.clear()
                selectedDownloadFileList.add(fileName)
            } else {
                if (!selectedDownloadFileList.contains(fileName)) {
                    selectedDownloadFileList.add(fileName)
                }
            }
        } else {
            if (selectedDownloadFileList.contains(fileName))
                selectedDownloadFileList.remove(fileName)
        }
        Log.e("", "")
    }

    override fun onMoreOptionImageClick(fileName: String, moreOptionImgBtn: ImageView) {
        val inflater: LayoutInflater =
            getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val pw = PopupWindow(
            inflater.inflate(R.layout.mydownload_more_option_popup_layout, null, false),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        val newdocumentTv: TextView = pw.contentView.findViewById(R.id.newdocumentTv)
        val reusableTemplateTv: TextView = pw.contentView.findViewById(R.id.reusableTemplateTv)
        val printPdfTv: TextView = pw.contentView.findViewById(R.id.printPdfTv)
        val deleteDownloadTv: TextView = pw.contentView.findViewById(R.id.deleteDownloadTv)
        newdocumentTv.setOnClickListener {
            pw.dismiss()
            createDocument("", fileName)

        }
        deleteDownloadTv.setOnClickListener {
            pw.dismiss()
            val myFile = File(fileName)
            if (fileList.size > 0) {
                if (myFile.exists()) {
                    myFile.delete()

                    Handler(Looper.getMainLooper()).post {
                        fileList.remove(fileName)
                        binding.recyclerView.adapter = myDownloadsAdapter
                        myDownloadsAdapter.setList(fileList, isFrom)
                        myDownloadsAdapter.notifyDataSetChanged()
                    }
                }

            }
        }
        reusableTemplateTv.setOnClickListener {
            pw.dismiss()
            createDocument("ReusableTemplate", fileName)
        }

        printPdfTv.setOnClickListener {
            pw.dismiss()
            val printManager: PrintManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
            try {
                val printAdapter = PdfDocumentAdapter(fileName)
                printManager.print("Document", printAdapter, PrintAttributes.Builder().build())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        pw.showAsDropDown(
            moreOptionImgBtn,
            (moreOptionImgBtn.x - moreOptionImgBtn.width).toInt(), 0
        )
    }


    class PdfDocumentAdapter(private val pathName: String) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            bundle: Bundle,
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            } else {
                val builder = PrintDocumentInfo.Builder(" file name")
                builder.setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()

                callback.onLayoutFinished(builder.build(), newAttributes == oldAttributes)
            }
        }

        override fun onWrite(
            pageRanges: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback,
        ) {
            try {
                // copy file from the input stream to the output stream
                FileInputStream(File(pathName)).use { inStream ->
                    FileOutputStream(destination.fileDescriptor).use { outStream ->
                        inStream.copyTo(outStream)
                    }
                }

                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                } else {
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }

            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            }
        }
    }

    private fun createDocument(stringName: String, filePath: String) {
        preferenceManager.setDocumentType(stringName)
        preferenceManager.setFilePath(filePath)
        preferenceManager.setUrl(filePath)
        val bundle = Bundle()
        val intent = Intent(this, CreateDocumentActivity::class.java)
        bundle.putString("filePath", "")
        intent.putExtras(bundle)
        startActivity(intent)
    }

    private fun showAlert(message: String) {
        val builder = AlertDialog.Builder(this, R.style.Theme_Custom_Dialog)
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