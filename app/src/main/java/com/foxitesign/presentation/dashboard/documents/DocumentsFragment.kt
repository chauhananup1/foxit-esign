package com.foxitesign.presentation.dashboard.documents

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.foxitesign.R
import com.foxitesign.databinding.DocumentsFragmentBinding
import com.foxitesign.downloadapi.DeleteFolderParams
import com.foxitesign.downloadapi.DownloadImageApiInterface
import com.foxitesign.downloadapi.DownloadImgeApiClient
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.createDocuments.CreateDocumentActivity
import com.foxitesign.presentation.dashboard.documents.adapter.DocumentsAdapter
import com.foxitesign.presentation.dashboard.tmplates.TemplatesFragment
import com.foxitesign.presentation.dashboard.tmplates.UrlActivity
import com.foxitesign.presentation.models.FilePathModel
import com.foxitesign.presentation.utils.SortbyDateFolders
import com.foxitesign.presentation.utils.SortbyNameFolders
import com.foxitesign.presentation.utils.TemPreferenceManager
import com.foxitesign.presentation.utils.hideKeyboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import xyz.core.auth.domain.AuthFailure
import xyz.core.documents.domain.AllFolder
import xyz.core.documents.domain.Documents
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.*
import java.io.*
import java.lang.NullPointerException
import java.util.*

class DocumentsFragment : BaseFragment<DocumentsFragmentBinding>(), DocumentsAdapter.Callback {
    private val documentsAdapter = DocumentsAdapter(this, this)
    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<DocumentsModel>()
    override fun getLayoutRes(): Int = R.layout.documents_fragment
    private var templatesListString: String? = ""
    private var typeOfBtnString: String? = ""
    var selectedFolderList: ArrayList<Int> = ArrayList()
    private var allDocumentList: ArrayList<AllFolder> = ArrayList()
    var path: String = ""
    private val selectedDraftDocumentList: ArrayList<String> = ArrayList()
    private var futureStudioIconFile: File? = null
    private var isShortedByAtoZ: Boolean = false
    private var isShortedByDate: Boolean = true
    private var aToZImageView: ImageView? = null
    private var dateImageView: ImageView? = null
    private var temPreferenceManager: TemPreferenceManager? = null
    private var dispatchGroup = DispatchGroup()
    override fun activityCreated() {
        //setHasOptionsMenu(true)

        viewModel.failure.observe(this) {
            when (it) {
                is Failure.ServerError -> showError(resources.getString(R.string.internet_error))
                is Failure.NetworkConnection -> showError(it.message)
                is AuthFailure.UnknownError -> showError(it.message)
                is Failure.DataBaseError -> showError(it.message)
                else -> showError(resources.getString(R.string.internet_error))
            }
        }

        viewModel.loader.observe(this) {
            //if (it) showProgressDialog() else hideProgressDialog()
        }

        viewModel.getAllDocumentsData.observe(this) {
            hideProgressDialog()
            //if (it.folders_count > 0) {
            templatesListString = ""
            templatesListString = if (it.allFolders.isEmpty()) {
                "0"
            } else {
                it.allFolders.joinToString(separator = ",")
            }

            //if (templatesListString!!.length > 20) {

            if (typeOfBtnString.equals("Waiting")) {
                showProgressDialog()
                viewModel.getAllWaitingDocumentsDetails(templatesListString!!,
                    preferenceManager.getEsignToken())
            } else if (typeOfBtnString.equals("Send")) {
                showProgressDialog()
                viewModel.getAllSendDocumentsDetails(templatesListString!!,
                    preferenceManager.getEsignToken())
            } else if (typeOfBtnString.equals("Draft")) {
                showProgressDialog()
                viewModel.getAllDraftDocumentsDetails(templatesListString!!,
                    preferenceManager.getEsignToken())
            } else if (typeOfBtnString.equals("Completed")) {
                showProgressDialog()
                viewModel.getAllExecuteDocumentsDetails(templatesListString!!,
                    preferenceManager.getEsignToken())
            } else {
                showProgressDialog()
                viewModel.getAllDocumentsDetails(templatesListString!!,
                    preferenceManager.getEsignToken())
            }
            // }
            //}
        }

        viewModel.allDocumentsDetaislData.observe(this) {
            hideProgressDialog()
            //if (it.total_folders > 0) {

            if (typeOfBtnString.equals("Waiting")) {
                allDocumentList.clear()

                allDocumentList.addAll(it.allFolders)
                // allDocumentList.reverse()

                updateAdapter(allDocumentList)
            } else if (typeOfBtnString.equals("Send")) {
                allDocumentList.clear()
                allDocumentList.addAll(it.allFolders)
                // allDocumentList.reverse()

                updateAdapter(allDocumentList)
            } else if (typeOfBtnString.equals("Draft")) {
                allDocumentList.clear()
                allDocumentList.addAll(it.allFolders)
                //allDocumentList.reverse()

                updateAdapter(allDocumentList)
            } else if (typeOfBtnString.equals("Completed")) {
                allDocumentList.clear()
                allDocumentList.addAll(it.allFolders)
                //allDocumentList.reverse()

                updateAdapter(allDocumentList)
            } else {
                allDocumentList.clear()
                allDocumentList.addAll(it.allFolders)
                //allDocumentList.reverse()

                updateAdapter(allDocumentList)
            }
            // }
        }


        viewModel.getDocumentsDraftData.observe(this) {
            //hideProgressDialog()
            if (it != null) {

                temPreferenceManager!!.saveDraftDocumentDataList(
                    it,
                    "DraftDocumentDetails"
                )
            }
        }
    }

    private fun updateAdapter(allFolders: ArrayList<AllFolder>) {

        if (allFolders.size > 0) {
            GlobalScope.launch(Dispatchers.Main) {

                if (preferenceManager.getFromHomePage().equals("Waiting")) {
                    binding.waitingRadioButton.isChecked = true
                    val rect =
                        Rect(0,
                            0,
                            binding.waitingRadioButton.width,
                            binding.waitingRadioButton.height)
                    binding.waitingRadioButton.requestRectangleOnScreen(rect, false)
                } else if (preferenceManager.getFromHomePage().equals("Send")) {
                    binding.sentRadioButton.isChecked = true
                    val rect =
                        Rect(0, 0, binding.sentRadioButton.width, binding.sentRadioButton.height)
                    binding.sentRadioButton.requestRectangleOnScreen(rect, false)
                } else if (preferenceManager.getFromHomePage().equals("Draft")) {
                    binding.draftRadioButton.isChecked = true
                    val rect =
                        Rect(0, 0, binding.draftRadioButton.width, binding.draftRadioButton.height)
                    binding.draftRadioButton.requestRectangleOnScreen(rect, false)
                } else if (preferenceManager.getFromHomePage().equals("Completed")) {
                    binding.completedRadioButton.isChecked = true
                    val rect = Rect(0,
                        0,
                        binding.completedRadioButton.width,
                        binding.completedRadioButton.height)
                    binding.completedRadioButton.requestRectangleOnScreen(rect, false)

                } else {
                    binding.allRadioButton.isChecked = true
                    val rect = Rect(0,
                        0,
                        binding.allRadioButton.width,
                        binding.allRadioButton.height)
                    binding.allRadioButton.requestRectangleOnScreen(rect, false)
                }
                documentsAdapter.setList(allFolders)

                binding.documentsRecyclerView.adapter = documentsAdapter
                //typeOfBtnString=""
                binding.checkBox.isChecked = false
            }
        } else {
            binding.documentsRecyclerView.doGone()
            binding.noTemplateMessageTv!!.doVisible()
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
        path = requireContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            .toString() + "/FoxitEsign"
        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo
        temPreferenceManager = TemPreferenceManager(requireContext())
        if (netInfo != null) {
            if (netInfo.isConnected) {
                if (!preferenceManager.getFromHomePage().isNullOrBlank()) {
                    if (preferenceManager.getFromHomePage().equals("Waiting")) {
                        activity!!.runOnUiThread {
                            typeOfBtnString = "Waiting"
                            showProgressDialog()
                            viewModel.getAllWaitingDocuments(0, preferenceManager.getEsignToken())
                        }
                    } else if (preferenceManager.getFromHomePage().equals("Send")) {
                        activity!!.runOnUiThread {
                            typeOfBtnString = "Send"
                            showProgressDialog()
                            viewModel.getAllSentDocuments(0, preferenceManager.getEsignToken())
                        }
                    } else if (preferenceManager.getFromHomePage().equals("Draft")) {
                        activity!!.runOnUiThread {
                            typeOfBtnString = "Draft"
                            showProgressDialog()
                            viewModel.getAllDraftDocuments(0, preferenceManager.getEsignToken())
                        }
                    } else if (preferenceManager.getFromHomePage().equals("Completed")) {
                        activity!!.runOnUiThread {
                            typeOfBtnString = "Completed"
                            showProgressDialog()
                            viewModel.getAllExecuteDocuments(0, preferenceManager.getEsignToken())
                        }
                    }
                } else {
                    activity!!.runOnUiThread {
                        showProgressDialog()
                        viewModel.getAllDocuments(0, preferenceManager.getEsignToken())
                    }
                }
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            showAlert(resources.getString(R.string.internet_error))
        }
//        layoutManager = LinearLayoutManager(requireContext())
//        binding.documentsRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
//            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
//                super.onScrolled(recyclerView, dx, dy)
//
//                if (layoutManager.findLastCompletelyVisibleItemPosition() == allDocumentList.size - 1) {
//                    viewModel.getAllDocuments(0, preferenceManager.getEsignToken())
//                }
//            }
//        })
        setListeners()
    }

    private fun setListeners() {

        binding.searchImg!!.setOnClickListener {
            binding.searchIconLayout!!.doGone()
            binding.searchLayout!!.doVisible()
        }

        binding.clearSearchImg!!.setOnClickListener {
            binding.searchIconLayout!!.doVisible()
            binding.searchLayout!!.doGone()
            binding.enterSearchEt!!.clearFocus()
            binding.enterSearchEt!!.setText("")
            binding.enterSearchEt!!.hint = getString(R.string.search_with_file_name_or_date)
            hideKeyboard(binding.enterSearchEt!!)
        }
        binding.enterSearchEt!!.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    filter(s.toString())
                } else {
                    documentsAdapter.setList(allDocumentList)
                }
            }

            override fun afterTextChanged(editable: Editable?) {
            }
        })

        binding.checkBox.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {
                documentsAdapter.selectAll()
            } else {
                documentsAdapter.unSelectAll()
            }
        }
        binding.allRadioButton.setOnClickListener {


            clearSearchBar()
            binding.checkBox.isChecked = false
            documentsAdapter.unSelectAll()
            typeOfBtnString = "All"
            preferenceManager.setFromHomePage(typeOfBtnString!!)
            viewModel.getAllDocuments(0, preferenceManager.getEsignToken())
        }

        binding.waitingRadioButton.setOnClickListener {
            clearSearchBar()
            documentsAdapter.unSelectAll()
            activity!!.runOnUiThread {
                binding.checkBox.isChecked = false

                typeOfBtnString = "Waiting"
                preferenceManager.setFromHomePage(typeOfBtnString!!)
                viewModel.getAllWaitingDocuments(0, preferenceManager.getEsignToken())
            }
        }

        binding.sentRadioButton.setOnClickListener {
            clearSearchBar()
            documentsAdapter.unSelectAll()
            activity!!.runOnUiThread {
                binding.checkBox.isChecked = false

                typeOfBtnString = "Send"
                preferenceManager.setFromHomePage(typeOfBtnString!!)
                viewModel.getAllSentDocuments(0, preferenceManager.getEsignToken())
            }
        }

        binding.draftRadioButton.setOnClickListener {
            clearSearchBar()
            documentsAdapter.unSelectAll()
            activity!!.runOnUiThread {
                binding.checkBox.isChecked = false

                typeOfBtnString = "Draft"
                preferenceManager.setFromHomePage(typeOfBtnString!!)
                viewModel.getAllDraftDocuments(0, preferenceManager.getEsignToken())
            }
        }

        binding.completedRadioButton.setOnClickListener {
            clearSearchBar()
            documentsAdapter.unSelectAll()
            activity!!.runOnUiThread {
                binding.checkBox.isChecked = false

                typeOfBtnString = "Completed"
                preferenceManager.setFromHomePage(typeOfBtnString!!)
                viewModel.getAllExecuteDocuments(0, preferenceManager.getEsignToken())
            }
        }


        binding.filterImg.setOnClickListener {
            val inflater: LayoutInflater =
                requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

            val pw = PopupWindow(
                inflater.inflate(R.layout.filter_popup_layout, null, false),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
            )
            aToZImageView = pw.contentView.findViewById(R.id.aToZImageView)
            dateImageView = pw.contentView.findViewById(R.id.dateImageView)
            val dateModifiTv: TextView = pw.contentView.findViewById(R.id.dateModifiTv)
            val alphabeticallyTv: TextView = pw.contentView.findViewById(R.id.alphabeticallyTv)
            changeImageAccordingToNameShorting()
            changeImageAccordingToDateShorting()
            alphabeticallyTv.setOnClickListener {

                Collections.sort(allDocumentList, SortbyNameFolders(!isShortedByAtoZ))
                isShortedByAtoZ = !isShortedByAtoZ

                documentsAdapter.setList(allDocumentList)
                documentsAdapter.notifyDataSetChanged()
                pw.dismiss()
            }

            dateModifiTv.setOnClickListener {

                Collections.sort(allDocumentList, SortbyDateFolders(!isShortedByDate))
                isShortedByDate = !isShortedByDate

                documentsAdapter.setList(allDocumentList)
                documentsAdapter.notifyDataSetChanged()
                pw.dismiss()
            }


            pw.showAsDropDown(
                binding.filterImg,
                (binding.filterImg.x - binding.filterImg.width).toInt(), 0
            )
        }

        binding.menuMoreImg.setOnClickListener {

            if (selectedFolderList.size > 0) {
                val inflater: LayoutInflater =
                    requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

                val pw = PopupWindow(
                    inflater.inflate(R.layout.documents_option_popup_layout, null, false),
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true
                )
                val selectedDocumentsTv: TextView =
                    pw.contentView.findViewById(R.id.sendSelectedTemplatesTv)
                val imageIcon: ImageView = pw.contentView.findViewById(R.id.imageIcon)

                imageIcon.setBackgroundResource(R.drawable.ic_delete)
                selectedDocumentsTv.text = getString(R.string.delete)

                selectedDocumentsTv.setOnClickListener {
                    deleteFolder()
                    pw.dismiss()
                }

                pw.showAsDropDown(
                    binding.menuMoreImg,
                    (binding.menuMoreImg.x - binding.menuMoreImg.width).toInt(), 0
                )
            } else {
                showAlert(getString(R.string.select_one_document_alert))

            }

        }
    }

    private fun clearSearchBar() {
        binding.searchIconLayout!!.doVisible()
        binding.searchLayout!!.doGone()
        binding.enterSearchEt!!.clearFocus()
        binding.enterSearchEt!!.setText("")
        binding.enterSearchEt!!.hint = getString(R.string.search_with_file_name_or_date)
        hideKeyboard(binding.enterSearchEt!!)

    }

    private fun changeImageAccordingToNameShorting() {

        if (isShortedByAtoZ) {
            aToZImageView!!.setImageResource(R.drawable.ic_alphabet_z_a)
        } else {
            aToZImageView!!.setImageResource(R.drawable.ic_alphabet_a_z)
        }

    }

    private fun changeImageAccordingToDateShorting() {

        if (isShortedByDate) {
            dateImageView!!.setImageResource(R.drawable.ic_date_new_first)
        } else {
            dateImageView!!.setImageResource(R.drawable.ic_date_old_first)
        }

    }

    private fun filter(text: String) {
        val filteredlist: ArrayList<AllFolder> = ArrayList()

        for (item in allDocumentList) {
            if (item.folderName.lowercase().contains(text.lowercase(Locale.getDefault()))

                || getShortDate(item.folderCreationDate).lowercase()
                    .contains(text.lowercase(Locale.getDefault()))

                || getShortDate(item.folderCreationDate).lowercase()
                    .contains(text.lowercase(Locale.getDefault()))
            ) {

                filteredlist.add(item)
            }
        }
        if (filteredlist.isEmpty()) {
            // showToast("No Data Found..")
            documentsAdapter.filterList(filteredlist)
        } else {

            documentsAdapter.filterList(filteredlist)
        }
    }

    private fun getShortDate(ts: Long?): String {
        if (ts == null) return ""
        val calendar = Calendar.getInstance(Locale.getDefault())
        calendar.timeInMillis = ts
        return android.text.format.DateFormat.format("MMMM dd, yyyy", calendar).toString()
    }

//    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
//        inflater.inflate(R.menu.search_menu, menu)
//        super.onCreateOptionsMenu(menu, inflater)
//    }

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
                //preferenceManager.setLoggedIn(false)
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

    override fun onSelectTemplateClick(folderId: Int, isChecked: Boolean) {
        if (isChecked) {
            if (!selectedFolderList.contains(folderId)) {
                selectedFolderList.add(folderId)
            }
        } else {
            if (selectedFolderList.contains(folderId))
                selectedFolderList.remove(folderId)
        }
    }

    override fun onItemClickOpenUrl(
        folderAccessURL: String,
        envelopeOriginatorId: Int,
        folderId: Int,
        documentsList: List<Documents>,
        folderStatus: String,
    ) {
        if (folderStatus == "DRAFT") {
            selectedDraftDocumentList.clear()
            preferenceManager.setForDraft(true)
            showProgressDialog()
            for (i in documentsList.indices) {
                dispatchGroup.enter()
                futureStudioIconFile=null
                downloadDocumentPdf(folderId,
                    i + 1,
                    documentsList[i].contractVersionName,
                    true)
            }

            dispatchGroup.notify {
                hideProgressDialog()
                val bundle = Bundle()
                temPreferenceManager!!.saveMyDownloadsArrayList(
                    selectedDraftDocumentList,
                    "draftDocumentList"
                )
                val intent = Intent(requireContext(), CreateDocumentActivity::class.java)
                bundle.putString("filePath", path)
                intent.putExtras(bundle)
                startActivity(intent)
            }

        } else {
            preferenceManager.setSettingType("FromDocumentPage")
            val newUrl = folderAccessURL.split("partyId=")
            preferenceManager.setUrl("${newUrl[0]}${"partyId="}${envelopeOriginatorId}")
            val intent = Intent(requireContext(),
                UrlActivity::class.java)
            startActivity(intent)
        }
    }

    override fun downloadDocuments(folderId: Int, folderName: String) {
        downloadDocumentPdf(folderId, 1, folderName, false)
    }

    private fun downloadDocumentPdf(
        folderId: Int,
        docNumber: Int,
        folderName: String,
        isDraft: Boolean,
    ) {
        if (!isDraft) {
            showProgressDialog()
        }

        var isFolderData = false
        val call: Call<ResponseBody> = DownloadImgeApiClient.getClient().create(
            DownloadImageApiInterface::class.java)
            .downloadDocumentPdf("${"Bearer"} ${preferenceManager.getEsignToken()}",
                if (isDraft) docNumber else 1,
                folderId,
                true)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {

                try {
                    if (!isDraft) {
                        hideProgressDialog()
                    }
                    if (response.isSuccessful) {
                        val result =
                            writeResponseBodyToDisk(response.body()!!,
                                folderName,
                                folderId,
                                isDraft)
                        if (result && !isDraft) {
                            showAlert("$folderName ${"Download Successfully"}")
                        } else if (result && isDraft) {

                            if (!isFolderData) {
                                isFolderData = true
                                //showProgressDialog()
                                viewModel.getDraftDocumentDetails(folderId,
                                    preferenceManager.getEsignToken())
                            }

                        }
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                    if (!isDraft) {
                        hideProgressDialog()
                    }
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                showToast(t.message!!)
                if (!isDraft) {
                    hideProgressDialog()
                }
            }
        })
    }

    private fun deleteFolder(
    ) {
        showProgressDialog()
        val deleteFolderParams = DeleteFolderParams(
            selectedFolderList

        )
        val call: Call<ResponseBody> = DownloadImgeApiClient.getClient().create(
            DownloadImageApiInterface::class.java)
            .deleteFolder(getHeaderMap(), deleteFolderParams)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {

                try {
                    hideProgressDialog()

                    if (response.isSuccessful) {

                        for (selectedFolderId in selectedFolderList) {
                            val folder: AllFolder? =
                                allDocumentList.find { it.envelopeId == selectedFolderId }
                            allDocumentList.remove(folder)
                        }
                        updateAdapter(allDocumentList)
                        selectedFolderList.clear()
                    }

                } catch (e: IOException) {
                    e.printStackTrace()
                    hideProgressDialog()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                showToast(t.message!!)
                hideProgressDialog()
            }
        })
    }

    private fun stripExtension(s: String?): String? {
        return if (s != null && s.lastIndexOf(".") > 0) s.substring(0, s.lastIndexOf(".")) else s
    }

    private fun writeResponseBodyToDisk(
        body: ResponseBody,
        name: String,
        folderId: Int,
        isDraft: Boolean,
    ): Boolean {
        return try {
            val dir = File(path)
            if (!dir.exists()) dir.mkdirs()

            if (name.contains(".pdf")) {
                val finalFileName = stripExtension(name)
                val fileName = "${finalFileName}${"_"}${folderId}"
                futureStudioIconFile = File(path, "$fileName.pdf")
            } else {
                val fileName = "${name}${"_"}${folderId}"
                futureStudioIconFile = File(path, "$fileName.pdf")
            }


            //am saving pdf file
            if (futureStudioIconFile!!.exists()) futureStudioIconFile!!.delete()
            futureStudioIconFile!!.createNewFile()
            var inputStream: InputStream? = null
            var outputStream: OutputStream? = null
            try {
                val fileReader = ByteArray(4096)

                var fileSizeDownloaded: Long = 0
                inputStream = body.byteStream()
                outputStream = FileOutputStream(futureStudioIconFile)
                while (true) {
                    val read = inputStream.read(fileReader)
                    if (read == -1) {
                        break
                    }
                    outputStream.write(fileReader, 0, read)
                    fileSizeDownloaded += read.toLong()
                }
                outputStream.flush()

                if (isDraft) {
//                    preferenceManager.setUri(futureStudioIconFile!!.absolutePath)
                    preferenceManager.setFilePath("")
                    selectedDraftDocumentList.add(futureStudioIconFile!!.absolutePath)
                    dispatchGroup.leave()

                }
                true
            } catch (e: IOException) {
                e.printStackTrace()
                false
            } finally {
                inputStream?.close()
                outputStream?.close()
            }
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    private fun getHeaderMap(): Map<String, String> {
        val headerMap = mutableMapOf<String, String>()
        headerMap["Content-Type"] = "application/json"
        headerMap["Authorization"] = "Bearer ${preferenceManager.getEsignToken()}"
        return headerMap
    }

    class DispatchGroup {
        private var count = 0
        private var runnable: (() -> Unit)? = null

        init {
            count = 0
        }

        @Synchronized
        fun enter() {
            count++
        }

        @Synchronized
        fun leave() {
            count--
            notifyGroup()
        }

        fun notify(r: () -> Unit) {
            runnable = r
            notifyGroup()
        }

        private fun notifyGroup() {
            if (count <= 0 && runnable != null) {
                runnable!!()
            }
        }
    }

}