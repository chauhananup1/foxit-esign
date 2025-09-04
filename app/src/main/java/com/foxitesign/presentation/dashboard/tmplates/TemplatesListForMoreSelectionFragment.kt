package com.foxitesign.presentation.dashboard.tmplates

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import com.foxitesign.R
import com.foxitesign.databinding.TemplatesListFoMoreFragmentBinding
import com.foxitesign.downloadapi.DownloadImageApiInterface
import com.foxitesign.downloadapi.DownloadImgeApiClient
import com.foxitesign.presentation.createDocuments.selectfiles.AddDocumentFragment
import com.foxitesign.presentation.dashboard.tmplates.adapter.TemplatesMoreSelectionAdapter
import com.foxitesign.presentation.models.DownloadedTemplateModel
import com.foxitesign.presentation.utils.SortbyDate
import com.foxitesign.presentation.utils.SortbyName
import com.foxitesign.presentation.utils.TemPreferenceManager
import com.foxitesign.presentation.utils.hideKeyboard
import okhttp3.ResponseBody
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import xyz.core.auth.domain.AuthFailure
import xyz.core.domain.Failure
import xyz.core.templates.domain.TemplatePartyPermission
import xyz.core.templates.domain.Templates
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.*
import java.io.*
import java.util.*


class TemplatesListForMoreSelectionFragment : BaseFragment<TemplatesListFoMoreFragmentBinding>(),
    TemplatesMoreSelectionAdapter.SelectTemplateClickListener {

    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<TemplatesViewModel>()
    override fun getLayoutRes(): Int = R.layout.templates_list_fo_more_fragment
    var selectedTemplatesList: ArrayList<Int> = ArrayList()
    private var templateList: ArrayList<Templates> = ArrayList()
    private var finalList: ArrayList<DownloadedTemplateModel> = ArrayList()
    private var partyPerMissionList: ArrayList<TemplatePartyPermission> = ArrayList()
    private val dispatchGroup = DispatchGroup()
    var path:String =""

    private var temPreferenceManager: TemPreferenceManager? = null
    private var futureStudioIconFile: File? = null
    private var downloadedTemplateList: ArrayList<DownloadedTemplateModel> = ArrayList()
    private val templatesAdapter = TemplatesMoreSelectionAdapter(this, this)
    private var isShortedByAtoZ: Boolean = false
    private var isShortedByDate: Boolean = true
    private var aToZImageView: ImageView? = null
    private var dateImageView: ImageView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        if (netInfo != null) {
            if (netInfo.isConnected) {
                viewModel.getTemplatesList(preferenceManager.getEsignToken()!!)
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            showAlert(resources.getString(R.string.internet_error))
        }


    }

    override fun activityCreated() {
        selectedTemplatesList.clear()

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
        viewModel.loader.observe(this) {
            if (it) showProgressDialog() else hideProgressDialog()
        }

        viewModel.templatesListData.observe(this) {

            //showToast(it.result)
            if (it.total_templates >= 0) {
                // showToast(it.templatesList.size.toString())
                templateList = it.templatesList
                templatesAdapter.setList(templateList, selectedTemplatesList)
                templatesAdapter.notifyDataSetChanged()
            }
        }
        viewModel.myTemplateData.observe(this) {

            val gpath: String = Environment.getExternalStorageDirectory().absolutePath
            val spath = "Download/FoxitEsign"
            val fullpath = File(gpath + File.separator + spath)
            val fileList: ArrayList<String> = imageReaderNew(fullpath)

            if (fileList.contains(it.template.templateName)) {
                val index = fileList.indexOf(it.template.templateName)
                createDownloadedFileBitmap(fileList[index],
                    it.template.templateName,
                    it.template.totalPages, it.template.templateId,
                    it.template.templatePartyPermissions)
                dispatchGroup.leave()
            } else {
                getPageImage(it.template.templateId,
                    1,
                    it.template.templateName,
                    it.template.totalPages,
                    it.template.templatePartyPermissions)
            }
        }
    }

    override fun onFragmentAttach(context: Context) {

    }

    private fun showError(message: String?) {
        if (message!!.contains("Invalid data")) {
            showSnackBar(message)
        } else {
            //showSnackBar(message)
        }
    }

    override fun onViewReady(savedInstanceState: Bundle?) {
        path=requireContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            .toString() + "/FoxitEsign"
        binding.templatesRecyclerView.adapter = templatesAdapter
        temPreferenceManager = TemPreferenceManager(requireContext())
        val list = temPreferenceManager!!.getArrayList("DownloadedTemplateList")
        finalList = list
        for (item in finalList) {
            selectedTemplatesList.add(item.templateId!!)
        }
        setListeners()

    }

    private fun setListeners() {

        binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                templatesAdapter.selectAll()
            } else {
                templatesAdapter.unSelectAll()
            }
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
                    templatesAdapter.setList(templateList)
                }
            }

            override fun afterTextChanged(editable: Editable?) {
            }
        })

        binding.backImg.setOnClickListener {
            doBack()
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
                Collections.sort(templateList, SortbyName(!isShortedByAtoZ))
                isShortedByAtoZ = !isShortedByAtoZ
                templatesAdapter.setList(templateList)
                templatesAdapter.notifyDataSetChanged()
                pw.dismiss()
            }

            dateModifiTv.setOnClickListener {
                Collections.sort(templateList, SortbyDate(!isShortedByDate))
                isShortedByDate = !isShortedByDate
                templatesAdapter.setList(templateList)
                templatesAdapter.notifyDataSetChanged()
                pw.dismiss()
            }


            pw.showAsDropDown(
                binding.filterImg,
                (binding.filterImg.x - binding.filterImg.width).toInt(), 0
            )

        }

        binding.menuMoreImg.setOnClickListener {
            val inflater: LayoutInflater =
                requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

            val pw = PopupWindow(
                inflater.inflate(R.layout.documents_option_popup_layout, null, false),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
            )

            val sendSelectedTemplatesTv: TextView =
                pw.contentView.findViewById(R.id.sendSelectedTemplatesTv)
            sendSelectedTemplatesTv.setOnClickListener {
                if (selectedTemplatesList.size > 0) {
                    viewModel.showLoader()
                    for (i in selectedTemplatesList) {

                        viewModel.getMyTemplate(preferenceManager.getEsignToken(), i)
                    }
                    dispatchGroup.notify {
                        viewModel.hideLoader()
                        val preferences: SharedPreferences =
                            requireContext().getSharedPreferences("FoxitEsignTemp",
                                Context.MODE_PRIVATE)
                        preferences.edit().clear().apply()
                        preferenceManager.setFromTemplate("TemplatesListForMoreSelectionFragment")
                        temPreferenceManager!!.saveArrayList(downloadedTemplateList,
                            "DownloadedTemplateList")
                        findNavController().navigate(
                            R.id.action_templatesListForMoreSelectionFragment_to_addDocummentFragment
                        )

                        findNavController().popBackStack(R.id.templatesListForMoreSelectionFragment,
                            true)

                        //navigateBackToAddDocumentFragment(downloadedTemplateList)


                    }

                } else {
                    showAlert(getString(R.string.select_templates_alert))
                }
            }
            pw.showAsDropDown(
                binding.menuMoreImg,
                (binding.menuMoreImg.x - binding.menuMoreImg.width).toInt(), 0
            )
        }

        binding.sendSelectedTempBtn.setOnClickListener {
            if (selectedTemplatesList.size > 0) {
                viewModel.showLoader()
                for (i in selectedTemplatesList) {
                    dispatchGroup.enter()
                    viewModel.getMyTemplate(preferenceManager.getEsignToken(), i)
                }
                dispatchGroup.notify {
                    viewModel.hideLoader()
                    val preferences: SharedPreferences =
                        requireContext().getSharedPreferences("FoxitEsignTemp",
                            Context.MODE_PRIVATE)
                    preferences.edit().clear().apply()
                    preferenceManager.setFromTemplate("TemplatesListForMoreSelectionFragment")
                    temPreferenceManager!!.saveArrayList(downloadedTemplateList,
                        "DownloadedTemplateList")
                    findNavController().navigate(
                        R.id.action_templatesListForMoreSelectionFragment_to_addDocummentFragment
                    )

                    findNavController().popBackStack(R.id.templatesListForMoreSelectionFragment,
                        true)

                    //navigateBackToAddDocumentFragment(downloadedTemplateList)


                }

            } else {
                showAlert(getString(R.string.select_templates_alert))
            }
        }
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
        val filteredlist: ArrayList<Templates> = ArrayList()

        for (item in templateList) {
            if (item.templateName.lowercase().contains(text.lowercase(Locale.getDefault()))

                || getShortDate(item.templateCreationDate).lowercase()
                    .contains(text.lowercase(Locale.getDefault()))
            ) {

                filteredlist.add(item)
            }

        }
        if (filteredlist.isEmpty()) {
            // showToast("No Data Found..")
        } else {
            //adapter.setList(filteredlist)
            templatesAdapter.filterList(filteredlist)
        }
    }

    private fun getShortDate(ts: Long?): String {
        if (ts == null) return ""
        val calendar = Calendar.getInstance(Locale.getDefault())
        calendar.timeInMillis = ts
        return android.text.format.DateFormat.format("MMMM dd, yyyy", calendar).toString()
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


    private fun getPageImage(
        templateId: Int,
        pageNumber: Int,
        templateName: String,
        totalPages: Int,
        templatePartyPermissions: List<TemplatePartyPermission>,
    ) {

        val call: Call<ResponseBody> = DownloadImgeApiClient.getClient().create(
            DownloadImageApiInterface::class.java)
            .getPageImage(preferenceManager.getEsignToken(), pageNumber, templateId)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {


                try {
                    //hideProgressDialog()

                    val result = writeResponseBodyToDisk(response.body()!!, templateName)
                    if (result) {
                        getDownloadedFile(templateName,
                            totalPages,
                            templateId,
                            templatePartyPermissions)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                    // hideProgressDialog()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                showToast(t.message!!)
                //hideProgressDialog()
            }
        })
    }

    private fun getDownloadedFile(
        templateName: String,
        totalPages: Int,
        templateId: Int,
        templatePartyPermissions: List<TemplatePartyPermission>,
    ) {


        createDownloadedFileBitmap(futureStudioIconFile!!.absolutePath,
            templateName,
            totalPages,
            templateId,
            templatePartyPermissions)


    }

    private fun createDownloadedFileBitmap(
        absolutePath: String,
        templateName: String,
        totalPages: Int,
        templateId: Int,
        templatePartyPermissions: List<TemplatePartyPermission>,
    ) {
        val localList = ArrayList<TemplatePartyPermission>()
        for (item in templatePartyPermissions) {
            val partyPermissions = TemplatePartyPermission(
                item.partyId,
                item.partySequence,
                item.templateId,
                item.templatePermissions,
                item.template_party_id
            )
            localList.add(partyPermissions)
        }
        val bmOptions: BitmapFactory.Options = BitmapFactory.Options()
        val bitmap: Bitmap = BitmapFactory.decodeFile(absolutePath, bmOptions)
        val thumbnailSize = 100
        val inWidth: Int = bitmap.width
        val inHeight: Int = bitmap.height
        val outWidth: Int = thumbnailSize
        val ratio = inWidth / thumbnailSize
        val outHeight = inHeight / ratio
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, outWidth, outHeight, false)
        val downloadedTemplate = DownloadedTemplateModel(
            templateName,
            totalPages,
            templateId,
            BitMapToString(resizedBitmap), localList
        )
        downloadedTemplateList.add(downloadedTemplate)
        dispatchGroup.leave()
        Log.e("TemplateId's Leave", templateId.toString())
    }

    private fun BitMapToString(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val b = baos.toByteArray()
        return Base64.encodeToString(b, Base64.DEFAULT)
    }


    private fun imageReaderNew(root: File): ArrayList<String> {
        val fileList: ArrayList<String> = ArrayList()
        val listAllFiles = root.listFiles()

        if (listAllFiles != null && listAllFiles.isNotEmpty()) {
            for (currentFile in listAllFiles) {
                if (currentFile.name.endsWith(".jpeg")) {

                    fileList.add(currentFile.absoluteFile.toString())
                } else if (currentFile.name.endsWith(".png")) {

                    fileList.add(currentFile.absoluteFile.toString())
                }
            }
            Log.w("fileList", "" + fileList.size)
        }
        return fileList
    }


    private fun writeResponseBodyToDisk(body: ResponseBody, name: String): Boolean {
        return try {
            val dir = File(path)
            if (!dir.exists()) dir.mkdirs()
            futureStudioIconFile = File(path, "$name.png") //am saving pdf file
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

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.search_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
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

    override fun onSelectTemplateClick(templateId: Int, isChecked: Boolean) {
        if (isChecked) {
            if (!selectedTemplatesList.contains(templateId)) {
                selectedTemplatesList.add(templateId)
            }
        } else {
            if (selectedTemplatesList.contains(templateId))
                selectedTemplatesList.remove(templateId)
        }
        //  showToast(selectedTemplatesList.size.toString())
    }

    override fun onTemplateClick(templateId: Int) {

    }

    private fun navigateBackToAddDocumentFragment(
        data: ArrayList<DownloadedTemplateModel>,
    ) {
        //Setting the result in the stateHandle of the previousBackStackEntry before navigating back to Fragment A
        //will allow Fragment A to access the result in the stateHandle of its currentBackStackEntry
        val savedStateHandle = findNavController().previousBackStackEntry?.savedStateHandle
        savedStateHandle?.set(AddDocumentFragment.RESULT_FROM_FRAGMENT_ADD_MORE_TEMP, data)
        findNavController().navigateUp()
        preferenceManager.setIsAddContactSheetOpen(true)
    }
}