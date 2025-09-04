package com.foxitesign.presentation.createDocuments.preparedocument

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.*
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.text.*
import android.util.Base64
import android.util.Log
import android.util.Size
import android.view.*
import android.webkit.URLUtil
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.MotionEventCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.PrepareDocumentFragmentBinding
import com.foxitesign.downloadapi.DownloadImageApiInterface
import com.foxitesign.downloadapi.DownloadImgeApiClient
import com.foxitesign.dragutils.MyCustomCanvas
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.createDocuments.preparedocument.adapter.*
import com.foxitesign.presentation.createDocuments.senddocument.SendDocumentViewModel
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.dashboard.tmplates.CreateTemplateViewModel
import com.foxitesign.presentation.dashboard.tmplates.TemplatesFragment
import com.foxitesign.presentation.dashboard.tmplates.TemplatesViewModel
import com.foxitesign.presentation.models.*
import com.foxitesign.presentation.models.Properties
import com.foxitesign.presentation.utils.*
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Image
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.schedulers.Schedulers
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
import xyz.core.documents.domain.AllField
import xyz.core.domain.Failure
import xyz.core.templates.domain.TemplatePartyPermission
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.callbacks.ListDialogCallback
import xyz.utils.extensions.*
import java.io.*
import java.util.*
import java.util.regex.Matcher
import java.util.regex.Pattern


class PrepareDocumentFragment : BaseFragment<PrepareDocumentFragmentBinding>(),
    OptionFieldsAdapter.Callback, SelectedPartyNameAdapter.PartyColorCallback,
    ShowPdfForEditingAdapter.ShowPdfCallback,
    AddedDropDownAdapter.DeleteAddedValueCallback,
    SelectedFileNameAdapter.ChangeLoadedDocumentCallback,
    ListDialogCallback, CheckboxAndRadioNameAdapter.GroupCallback {
    private lateinit var linearLayoutManager: LinearLayoutManager
    private val preferenceManager: SharedPreferenceManager by inject()
    private var gsonCreateTemplate = Gson()
    private val viewModel by viewModel<CreateTemplateViewModel>()
    private val sendDocumentviewModel by viewModel<SendDocumentViewModel>()
    private val templateViewModel by viewModel<TemplatesViewModel>()
    private val optionFieldsAdapter = OptionFieldsAdapter(this)
    private val selectedFileNameAdapter = SelectedFileNameAdapter(this)
    private val showPdfForEditingAdapter = ShowPdfForEditingAdapter(this, this)
    private val selectedPartyNameAdapter = SelectedPartyNameAdapter(this)

    private val addedDropDownAdapter = AddedDropDownAdapter(this)
    private var imagesList: ArrayList<Int> = ArrayList()
    private var titleList: ArrayList<String> = ArrayList()
    private var selectedDocList: ArrayList<FilePathModel> = ArrayList()
    private var selectedSignerList: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
    var commonAddedFieldList: ArrayList<SaveFieldsDataModel> = ArrayList()
    var updateFieldsData: SaveFieldsDataModel? = null
    private var renderer: PdfRenderer? = null
    private var dependentFieldsList: ArrayList<DependentFieldsModel> = ArrayList()
    private var heightWidthList: ArrayList<HeightWidthModel> = ArrayList()
    private var finalAddedParty: ArrayList<FinalAddPartyModel> = ArrayList()
    private var arrayOfDifferentObject = ArrayList<Any>()
    private val finalFilePathList = ArrayList<String>()
    private val fileNameList = mutableListOf<String>()
    private val partyNameList = mutableListOf<String>()
    private val addedDropDownValueList = mutableListOf<String>()
    private val checkBoxGroupList = mutableListOf<GroupModel>()
    private val radioBtnGroupList = mutableListOf<GroupModel>()
    private val dependentTypeArray = ArrayList<String>()
    var cacheAddedDocList = HashMap<String, ArrayList<PdfEditingItem>>()
    var canvasAddedData = ArrayList<AddedCanvasModel>()
    private lateinit var selectedFileNameRecyclerView: RecyclerView
    private lateinit var envelopeNameTv: TextView
    private lateinit var editFolderNameImg: ImageView
    private lateinit var choosePartyTv: Spinner
    private lateinit var dateFormatTv: Spinner
    private lateinit var selectedFontTv: Spinner
    private lateinit var selectColorTv: Spinner
    private lateinit var numberFormatTv: Spinner
    private var overallYScroll = 0
    private var pageCount: Int? = null
    var pageNumber: Int? = 0
    private var partyNumber: Int? = 0
    private var documentNumber: Int? = 1
    private var openFilePath: String? = null
    private var cameraFilePath: String = ""
    private var chooseImageFilePath: String = ""
    private var sourceValue: String = ""
    private var imageNameValue: String = ""
    private var envelopeName: String = ""
    private var fileName: String? = null
    private var selectedPartyName: String? = null
    private var selectedFieldPartyName: String? = null
    private var fieldType: String? = ""
    private var selectedColorString: String = ""
    private var fontSize: Int? = 0
    private var file: File? = null
    private var isFileReplace: Boolean = false
    private var multicheck: Boolean = false
    private var isImageFile: Boolean = false
    private var changeFolderPw: PopupWindow? = null
    private var bottomFieldPropertyDialog: Dialog? = null
    private var nameEmailLayout: ConstraintLayout? = null
    private var editTextPersonEmail: TextView? = null
    private var imageFileNameTv: TextView? = null
    private var clearImage: ImageView? = null
    private var chooseBtnLayout: LinearLayout? = null
    private var chooseImageLayout: RelativeLayout? = null
    private var fileNameLayout: LinearLayout? = null

    private var nameWithoutBgLayout: ConstraintLayout? = null

    private var editTextNameWithoutBg: EditText? = null
    private var editTextCheckBoxRadioBtnGroupName: EditText? = null
    private var allowOnlyOneRadioBtn: RadioButton? = null
    private var allowMultipleRadioBtn: RadioButton? = null
    private var checkBoxRadioBtnGroupNameBtnTitle: CheckBox? = null
    private var checkBoxAndRadioRecyclerview: RecyclerView? = null

    private val dispatchGroup = TemplatesFragment.DispatchGroup()
    private var futureStudioIconFile: File? = null
    private var temPreferenceManager: TemPreferenceManager? = null
    private var isIndicatorShow: Boolean = false
    private var downloadedTemplateList: ArrayList<DownloadedTemplateModel> = ArrayList()
    var path: String = ""

    private val checkboxAndRadioNameAdapter = CheckboxAndRadioNameAdapter(this)
    override fun getLayoutRes(): Int {
        return R.layout.prepare_document_fragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fileNameList.clear()
        partyNameList.clear()
        selectedDocList.clear()
        selectedSignerList.clear()
        cacheAddedDocList.clear()
        arrayOfDifferentObject.clear()
        dependentFieldsList.clear()
        commonAddedFieldList.clear()

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.pdfPageRecyclerview?.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                overallYScroll += dy
                Log.e("ScrollY", "$overallYScroll")
            }
        })
    }

    override fun activityCreated() {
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

        templateViewModel.failure.observe(this) {
            when (it) {
                is Failure.ServerError -> showError(it.message)
                is Failure.NetworkConnection -> showError(it.message)
                is AuthFailure.UnknownError -> showError(it.message)
                is Failure.DataBaseError -> showError(it.message)
                else -> showError("Server Error")
            }
        }
        templateViewModel.loader.observe(this) {
            //if (it) showProgressDialog() else hideProgressDialog()
        }

        viewModel.createTemplateData.observe(this) {
            hideProgressDialog()
            if (it != null) {

                dispatchGroup.enter()

                templateViewModel.getMyTemplate(
                    preferenceManager.getEsignToken(),
                    it.template.templateId
                )
                dispatchGroup.notify {
                    preferenceManager.setDocumentType("TemplateCreated")
                    preferenceManager.setFromTemplate("")
                    showAlertSecond(it.message)
                    temPreferenceManager!!.saveArrayList(
                        downloadedTemplateList,
                        "DownloadedTemplateList"
                    )

//                    findNavController().navigate(
//                        R.id.action_prepareDocumentFragment_to_addDocummentFragment
//                    )
                    findNavController().popBackStack(R.id.addDocummentFragment, false)


                }
            }
        }

        templateViewModel.myTemplateData.observe(this) {

            getPageImage(
                it.template.templateId,
                1,
                it.template.templateName,
                it.template.totalPages,
                it.template.templatePartyPermissions
            )

        }
        sendDocumentviewModel.createFolderData.observe(this) {
            hideProgressDialog()
            if (it != null) {
                showAlert("Envelope of document(s) successfully created")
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
        showProgressDialog()
        val call: Call<ResponseBody> = DownloadImgeApiClient.getClient().create(
            DownloadImageApiInterface::class.java
        )
            .getPageImage(preferenceManager.getEsignToken(), pageNumber, templateId)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                try {
                    hideProgressDialog()

                    val result = writeResponseBodyToDisk(response.body()!!, templateName)
                    //if (result) {
                    getDownloadedFile(
                        templateName,
                        totalPages,
                        templateId,
                        templatePartyPermissions
                    )
                    //}
                } catch (e: IOException) {
                    e.printStackTrace()
                    // hideProgressDialog()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                showToast(t.message!!)
                hideProgressDialog()
            }
        })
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

    private fun getDownloadedFile(
        templateName: String,
        totalPages: Int,
        templateId: Int,
        templatePartyPermissions: List<TemplatePartyPermission>,
    ) {


        createDownloadedFileBitmap(
            futureStudioIconFile!!.absolutePath,
            templateName,
            totalPages,
            templateId,
            templatePartyPermissions
        )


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
        val bitmap: Bitmap? = BitmapFactory.decodeFile(absolutePath, bmOptions)
        val downloadedTemplate = DownloadedTemplateModel(
            templateName,
            totalPages,
            templateId,
            bitMapToString(bitmap!!), localList
        )
        downloadedTemplateList.add(downloadedTemplate)
        dispatchGroup.leave()
    }

    private fun bitMapToString(bitmap: Bitmap): String {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val b = baos.toByteArray()
        return Base64.encodeToString(b, Base64.DEFAULT)
    }

    private fun showError(message: String?) {
        hideProgressDialog()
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
        val args = arguments
        linearLayoutManager = LinearLayoutManager(requireContext())
        temPreferenceManager = TemPreferenceManager(requireContext())



        if (args!!.containsKey("CommonAddedFieldList")) {
            commonAddedFieldList.clear()
            commonAddedFieldList = args.getParcelableArrayList("CommonAddedFieldList")!!
        }
        selectedDocList = args.getParcelableArrayList("SelectedFileList")!!
        selectedSignerList = args.getParcelableArrayList("SelectedSignerList")!!
        setupInitViews()
        prepareInitialList()
        setListener()
        binding.pdfPageRecyclerview!!.setOnDragListener(maskDragListener)
        Log.e("", "")
    }

    private fun updateIndicatorAfterPartyChange(commonAddedFieldList: ArrayList<SaveFieldsDataModel>) {
        for (fieldDetail in commonAddedFieldList) {
            val fieldDataDetail: SaveFieldsDataModel = fieldDetail
            val propertyArray = fieldDataDetail.properties as ArrayList<Properties>
            val partyIndex = getIndexTitle(propertyArray, "Party Responsible")
            val partyDetails: Properties = propertyArray[partyIndex]
            val view: MyCustomCanvas = fieldDataDetail.fieldView as MyCustomCanvas
            if (partyDetails.value == "No Party Selected") {
                view.color = "#E6E6E6"
                view.showArrow = true
            } else {
                view.color = getFieldPartyColor(partyDetails.otherInfo as Int)
            }
        }
    }

    private fun setupInitViews() {
        if (preferenceManager.getDocumentType().equals(getString(R.string.reusable_string))) {
            binding.addMoreDocumentImgBtn!!.doGone()
            binding.preparePageToolbarTitleTv!!.text = getString(R.string.template_prepare)
            binding.nextBtn!!.text = getString(R.string.send)
            createFinalPartyList()
        } else {
            createFinalPartyList()
        }

        if (commonAddedFieldList.size > 0) {
            GlobalScope.launch {
                Dispatchers.Main
                updateIndicatorAfterPartyChange(commonAddedFieldList)
            }
        }
    }

    private fun prepareInitialList() {
        dependentTypeArray.add(0, "No Parent Selected")
        if (selectedDocList.size > 0) {
            for (i in selectedDocList) {
                fileName = getFileName(i.filePath!!)
                if (!fileNameList.contains(fileName)) {
                    fileNameList.add(fileName!!)
                }
            }
            envelopeName = fileName!!
            file = File(selectedDocList[0].filePath!!)
            Observable.fromCallable {
                pdfToBitmap(file!!)
            }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe { list: ArrayList<PdfEditingItem> ->
//                    if (documentNumber == 0) {
//                        documentNumber = documentNumber!!.plus(1)
//                    }
                    if (cacheAddedDocList.contains(fileName)) {

                        val finalList = cacheAddedDocList[fileName]!!

                        showPdfForEditingAdapter.setList(finalList, fileName!!)
                        showPdfForEditingAdapter.setIndicatorText(selectedPartyName!!)
                        binding.pdfPageRecyclerview!!.layoutManager = linearLayoutManager
                        binding.pdfPageRecyclerview!!.adapter = showPdfForEditingAdapter

                    } else {
                        selectedPartyName = partyNameList[0]
                        showPdfForEditingAdapter.setList(list, fileNameList[0])
                        showPdfForEditingAdapter.setIndicatorText(partyNameList[0])
                        binding.pdfPageRecyclerview!!.layoutManager = linearLayoutManager
                        binding.pdfPageRecyclerview!!.adapter = showPdfForEditingAdapter
                    }


                }
        }
        if (selectedSignerList.size > 0) {
            partyNameList.clear()
            binding.partyNameTv!!.text = selectedSignerList[0].name
            for (i in selectedSignerList) {
                partyNameList.add(i.name!!)
            }
        }
        imagesList = getSignatureFieldImageList()
        titleList = getSignatureFieldTitleList()
        optionFieldsAdapter.setList(imagesList, titleList, "#92CAF7")
        binding.optionFieldRecyclerview.adapter = optionFieldsAdapter

        if (preferenceManager.isForDraft()) {
            val list = temPreferenceManager!!.getDraftDocumentDataList("DraftDocumentDetails")
            
            Log.e("", "")
            for (item in list.allFields) {
                var visibleItemposition = 0
                var totalheight = 0f
                for (heightWidthModel in heightWidthList) {
                    if (heightWidthModel.compressHeight != null) {
                        totalheight += heightWidthModel.compressHeight!!
                        if (totalheight > overallYScroll + 300) {
                            break
                        } else {
                            visibleItemposition++
                        }
                    }
                }
                overallYScroll
                val fieldTitle = getFieldName(item)

                Handler().postDelayed({
                    showPdfForEditingAdapter.setOnBottomFieldAdapterMethod(
                        fieldTitle,
                        "#92CAF7",
                        item.documentPageNumber-1,
                        item.coordinateYRatio.toInt(),
                        item.coordinateXRatio.toInt()
                    )
                    showPdfForEditingAdapter.notifyDataSetChanged()
                }, 500)

            }
        }

    }

    private fun getFieldName(item: AllField): String {
        var filedTitle = ""

        if (item.fieldType == "signfield") {
            filedTitle = "Signature Field"
        } else if (item.fieldType == "initialfield") {
            filedTitle = "Initials Field"
        } else if (item.fieldType == "textfield" && item.textfieldName == "Signer Name") {
            filedTitle = "Signer Name Field"
        } else if (item.fieldType == "textfield" && item.textfieldName == "Signer Email") {
            filedTitle = "Signer Email"
        } else if (item.fieldType == "datefield" && item.datefieldName == "Date Signed") {
            filedTitle = "Date Signed"
        } else if (item.fieldType == "textfield" && !item.multiLine) {
            filedTitle = "Text Field"
        } else if (item.fieldType == "textfield" && item.multiLine) {
            filedTitle = "Text Box"
        } else if (item.fieldType == "datefield" && item.datefieldName != "Date Signed") {
            filedTitle = "Date Field"
        } else if (item.fieldType == "checkboxfield" && item.displayAsRadioButton) {
            filedTitle = "Radio Button"
        } else if (item.fieldType == "checkboxfield" && !item.displayAsRadioButton) {
            filedTitle = "Checkbox Field"
        } else if (item.fieldType == "dropdownfield") {
            filedTitle = "Dropdown Field"
        } else if (item.fieldType == "attachmentfield") {
            filedTitle = "Attachment Field"
        } else if (item.fieldType == "securedfield") {
            filedTitle = "Secured Field"
        } else if (item.fieldType == "imagefield") {
            filedTitle = "Image Field"
        } else if (item.fieldType == "hyperlinkfield") {
            filedTitle = "Hyperlink Field"
        } else if (item.fieldType == "buttonfield" && item.value == "Accept") {
            filedTitle = "Accept Button"
        } else if (item.fieldType == "buttonfield" && item.value == "Decline") {
            filedTitle = "Decline Button"
        }
        return filedTitle
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setListener() {

        if (fileNameList.size > 0) {
            binding.documentNameTv.text = fileNameList[0]
            binding.showColorView!!.setBackgroundColor(Color.parseColor("#92CAF7"))
            binding.selectedPartyRecyclerView!!.adapter = selectedPartyNameAdapter
        }
        binding.backImg.setOnClickListener {
            doBack()
        }

//        showPdfForEditingAdapter.setOnBottomFieldAdapterMethod(
//            "",
//            "#92CAF7",
//       linearLayoutManager.findFirstVisibleItemPosition()
//        showPdfForEditingAdapter.notifyDataSetChanged()
//        )

        binding.signatureFieldRadioButton.setOnClickListener {
            imagesList = getSignatureFieldImageList()
            titleList = getSignatureFieldTitleList()
            optionFieldsAdapter.setList(
                imagesList,
                titleList,
                if (selectedColorString == "") "#92CAF7" else selectedColorString
            )
            optionFieldsAdapter.notifyDataSetChanged()
        }

        binding.dataEntryFieldRadioButton.setOnClickListener {
            imagesList = getDataEntryFieldImageList()
            titleList = getDataEntryFieldTitleList()
            optionFieldsAdapter.setList(
                imagesList,
                titleList,
                if (selectedColorString == "") "#92CAF7" else selectedColorString
            )
            optionFieldsAdapter.notifyDataSetChanged()
        }

        binding.advanceFieldRadioButton.setOnClickListener {
            imagesList = getAdvancedFieldImageList()
            titleList = getAdvancedFieldTitleList()
            optionFieldsAdapter.setList(
                imagesList,
                titleList,
                if (selectedColorString == "") "#92CAF7" else selectedColorString
            )
            optionFieldsAdapter.notifyDataSetChanged()
        }

        binding.changeDocumentImg!!.setOnClickListener {
            changeDocument()
        }

        binding.prepareMoreOptionImg!!.setOnClickListener {
            val inflater: LayoutInflater =
                requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val pw = PopupWindow(
                inflater.inflate(R.layout.prepare_more_option_popup_layout, null, false),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
            )
            val deleteTv: TextView = pw.contentView.findViewById(R.id.deleteTv)
            val renameTv: TextView = pw.contentView.findViewById(R.id.renameTv)
            val addDocumentsTv: TextView = pw.contentView.findViewById(R.id.addDocumentsTv)
            val downloadPdfTv: TextView = pw.contentView.findViewById(R.id.downloadPdfTv)
            val saveAndCloseTv: TextView = pw.contentView.findViewById(R.id.saveAndCloseTv)
            val displayIndicatorCheckBox: CheckBox =
                pw.contentView.findViewById(R.id.displayIndicatorCheckBox)

            deleteTv.setOnClickListener {
                showAlertInformation("${"Are you want to delete"} $envelopeName ${"Folder?"}")
                pw.dismiss()
            }
            saveAndCloseTv.setOnClickListener {
                pw.dismiss()
                val gsonCreateDocument = Gson()
                val fieldList = getFieldsRequest()
                val json =
                    gsonCreateDocument.toJson(generateRequestForCreateFolderObject(fieldList))
                showProgressDialog()
                sendDocumentviewModel.createFolder(json, finalFilePathList)

            }
            renameTv.setOnClickListener {
                changeEnvelopeName(object : ChangeEnvelopeNameCallback {
                    override fun envelopeName(path: String) {
                        //envelopeNameTv.text = path
                        binding.documentNameTv.text = path
                        envelopeName = path
                    }
                })
                pw.dismiss()
            }
            downloadPdfTv.setOnClickListener {
                showAlert("$envelopeName ${"Download Successfully"}")
                pw.dismiss()
            }
            addDocumentsTv.setOnClickListener {
                cameraFilePath = ""
                uploadDocumentDialog(object : CameraResultCallback {
                    override fun cameraFilePath(path: String) {
                        cameraFilePath = path
                    }
                })
                pw.dismiss()
            }
            if (isIndicatorShow) {
                displayIndicatorCheckBox.isChecked = isIndicatorShow
            }
            displayIndicatorCheckBox.setOnCheckedChangeListener { _, isChecked ->
                pw.dismiss()
                if (isChecked) {
                    displayOrHideNameIndicator(isChecked)
                    displayIndicatorCheckBox.isChecked = isChecked
                    isIndicatorShow = isChecked
                } else {
                    displayOrHideNameIndicator(isChecked)
                    displayIndicatorCheckBox.isChecked = isChecked
                    isIndicatorShow = isChecked
                }
            }

            pw.showAsDropDown(
                binding.prepareMoreOptionImg,
                (binding.prepareMoreOptionImg!!.x - binding.prepareMoreOptionImg!!.width).toInt(), 0
            )
        }

        binding.documentNameTv.setOnClickListener {
            changeFolderName()
        }
        binding.addMoreDocumentImgBtn!!.setOnClickListener {
            cameraFilePath = ""
            uploadDocumentDialog(object : CameraResultCallback {
                override fun cameraFilePath(path: String) {
                    cameraFilePath = path
                }
            })
        }
        binding.partyNameTv!!.setOnClickListener {

            binding.selectedPartyLayout!!.doVisible()
            binding.partyNameTv!!.doGone()
            binding.showColorView!!.doGone()
            binding.viewId!!.doVisible()
            val index: Int = partyNameList.indexOf("No Party Selected")

            if (index < partyNameList.size && index >= 0) {
                partyNameList.removeAt(index)
            }
            selectedPartyNameAdapter.setList(partyNameList)
        }
        // OnTouchListener on the Screen
        binding.viewId!!.setOnTouchListener { _, event ->
            return@setOnTouchListener when (MotionEventCompat.getActionMasked
                (event)) {
                MotionEvent.ACTION_DOWN -> {
                    binding.selectedPartyLayout!!.doGone()
                    binding.partyNameTv!!.doVisible()
                    binding.showColorView!!.doVisible()
                    binding.viewId!!.doGone()
                    true
                }
                else -> false
            }
        }
        binding.addRecipientsBtn!!.setOnClickListener {
            if (preferenceManager.getDocumentType().equals(getString(R.string.reusable_string))
            ) {
                val bundle = Bundle()
                bundle.putString("FromPrepareDoc", "FromPrepareDoc")
                bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
                bundle.putParcelableArrayList("SelectedSignerList", selectedSignerList)
                bundle.putParcelableArrayList("CommonAddedFieldList",
                    commonAddedFieldList as ArrayList<Parcelable>)
                findNavController().navigate(
                    R.id.action_prepareDocumentFragment_to_addSignerForTemplatesFragment,
                    bundle
                )
            } else {
                val bundle = Bundle()
                bundle.putString("FromPrepareDoc", "FromPrepareDoc")
                bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
                bundle.putParcelableArrayList("SelectedSignerList", selectedSignerList)
                bundle.putParcelableArrayList("CommonAddedFieldList",
                    commonAddedFieldList as ArrayList<Parcelable>)
                findNavController().navigate(
                    R.id.action_prepareDocumentFragment_to_addSignerFragment,
                    bundle
                )
            }
        }

        binding.nextBtn!!.setOnClickListener {

//            if (commonAddedFieldList.size > 0) {
            val fieldList = getFieldsRequest()
            if (!signatureValidationForCreateDocumentAndTem(fieldList))

                return@setOnClickListener

            if (preferenceManager.getDocumentType().equals(getString(R.string.reusable_string))
            ) {
                gsonCreateTemplate = Gson()

                val json = gsonCreateTemplate.toJson(generateRequestObject(fieldList))
                showProgressDialog()
                Log.e("", "")
                viewModel.createTemplate(json, finalFilePathList)
            } else {
                val bundle = Bundle()
                bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
                bundle.putParcelableArrayList("SelectedSignerList", selectedSignerList)
                bundle.putParcelableArrayList("AddedFieldList",
                    fieldList as ArrayList<Parcelable>)
                if (getMarkDependedInfo().size > 0) {
                    bundle.putParcelableArrayList("DependentFieldsList",
                        getMarkDependedInfo() as ArrayList<out Parcelable>)
                }

                bundle.putString("OpenFilePath", openFilePath)
                bundle.putString("EnvelopeName", envelopeName)

                findNavController().navigate(
                    R.id.action_prepareDocumentFragment_to_sendDocumentFragment,
                    bundle
                )
            }

//            } else {
//                val str =
//                    "${"Please assign a signature field to"} ${preferenceManager.getName()!!} ${"or change the privilege/action to CC/View Only."}"
//                //val replaceString = str.replace("Anup Chauhan", preferenceManager.getName()!!)
//                showAlert(str)
//            }
        }
    }

    private fun displayOrHideNameIndicator(checked: Boolean) {
        if (commonAddedFieldList.size > 0) {
            val canvasList: ArrayList<MyCustomCanvas> = ArrayList()
            for (canvasView in commonAddedFieldList) {
                canvasList.add(canvasView.fieldView as MyCustomCanvas)
            }
            if (checked) {
                for (view in canvasList) {
                    view.showArrow = checked
                    view.invalidate()
                }
            } else {
                for (view in canvasList) {
                    view.showArrow = checked
                    view.invalidate()
                }
            }

        }
    }


    private fun signatureValidationForCreateDocumentAndTem(fieldList: ArrayList<Any>): Boolean {
        var isValid = false

        val partySequeceList: ArrayList<Int> = ArrayList()
        for (fields in fieldList) {
            val hashmap: HashMap<String, Any> = fields as HashMap<String, Any>
            val string: String = hashmap["type"] as String
            if (string == "signature"/* || string == "initial"*/) {
                val partyId: Int = hashmap["party"] as Int
                partySequeceList.add(partyId)
                // signatureFieldList.add(fields)
            }
        }
        val partyDetailFillOutFields =
            selectedSignerList.firstOrNull { it.permission == "Fill Out Fields and Sign" }
        if (partySequeceList.size == 0 && partyDetailFillOutFields == null) {
            GlobalScope.launch(Dispatchers.Main) {
                showAlert("There is no recipient with a signing role added to the document. Please choose/add at least one signer to proceed.")
            }
            isValid = false
            return isValid
        }
        for (fields in selectedSignerList) {
            if ((partySequeceList.contains(fields.sequence)) || (fields.permission != "Fill Out Fields and Sign" && fields.permission != "Edit and Sign")) {
                isValid = true
            } else {
                GlobalScope.launch(Dispatchers.Main) {
                    showAlert("${"Please assign a signature field to"} ${fields.name} ${"or change the privilege/action to CC/View Only."}")
                }
                isValid = false
                break
            }
        }
        return isValid
    }


    private fun changeFolderName() {

        val inflater: LayoutInflater =
            requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

        changeFolderPw = PopupWindow(
            inflater.inflate(R.layout.change_folder_name_popup_layout, null, false),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        envelopeNameTv = changeFolderPw!!.contentView.findViewById(R.id.envelopeNameTv)
        editFolderNameImg = changeFolderPw!!.contentView.findViewById(R.id.editFolderNameImg)
        selectedFileNameRecyclerView =
            changeFolderPw!!.contentView.findViewById(R.id.selectedFileNameRecyclerView)

        if (envelopeName.isNotEmpty()) {
            envelopeNameTv.text = envelopeName
        } else {
            envelopeName = fileNameList[0]
            envelopeNameTv.text = envelopeName
        }
        selectedFileNameAdapter.setList(fileNameList, selectedDocList)
        selectedFileNameRecyclerView.adapter = selectedFileNameAdapter
        changeFolderPw!!.showAsDropDown(
            binding.documentNameTv, 5, 0
        )
        envelopeNameTv.setOnClickListener {
            changeEnvelopeName(object : ChangeEnvelopeNameCallback {
                override fun envelopeName(path: String) {
                    envelopeNameTv.text = path
                    binding.documentNameTv.text = path
                    envelopeName = path
                    // binding.documentNameTv.text = envelopeName
                    //fileNameList[0] = envelopeName
                    //selectedFileNameAdapter.notifyDataSetChanged()
                }
            })
            // pw.dismiss()
        }
        editFolderNameImg.setOnClickListener {
            changeEnvelopeName(object : ChangeEnvelopeNameCallback {
                override fun envelopeName(path: String) {
                    envelopeNameTv.text = path
                    binding.documentNameTv.text = path
                    envelopeName = path
                }
            })
            // pw.dismiss()
        }
    }

    private fun changeDocument() {
        val inflater: LayoutInflater =
            requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

        val pw = PopupWindow(
            inflater.inflate(R.layout.change_document_popup_layout, null, false),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        val replaceWithNewFileTv: TextView =
            pw.contentView.findViewById(R.id.replaceWithNewFileTv)
        val removeFileTv: TextView =
            pw.contentView.findViewById(R.id.removeFileTv)

        val removeFileLayout: LinearLayout =
            pw.contentView.findViewById(R.id.removeFileLayout)

        val viewId1: View =
            pw.contentView.findViewById(R.id.viewId1)

        val imageView13: ImageView =
            pw.contentView.findViewById(R.id.editFolderNameImg)

        if (preferenceManager.getDocumentType().equals(getString(R.string.reusable_string))) {
            removeFileLayout.doGone()
            viewId1.doGone()
            //imageView13.doGone()
        }

        replaceWithNewFileTv.setOnClickListener {
            cameraFilePath = ""
            isFileReplace = true
            uploadDocumentDialog(object : CameraResultCallback {
                override fun cameraFilePath(path: String) {
                    cameraFilePath = path
                }
            })
            pw.dismiss()
        }
        removeFileTv.setOnClickListener {
            if (selectedDocList.size > 1) {
                selectedDocList.remove(selectedDocList[0])
                fileNameList.removeAt(0)

//                if (cacheAddedDocList.size > 0) {
//                    if (cacheAddedDocList.contains(fileNameList[0])) {
//                        file = File(cacheAddedDocList[fileNameList[0]].toString())
//
//                    }
//                } else {
                file = File(selectedDocList[0].filePath!!)
//                }

                Observable.fromCallable {
                    pdfToBitmap(file!!)
                }
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe { list: ArrayList<PdfEditingItem> ->

                        showPdfForEditingAdapter.setList(list, fileNameList[0])

                        binding.documentNameTv.text = fileNameList[0]

                    }
                pw.dismiss()
            } else {

                showAlert("Cannot Remove the only Document from the Envelope")
                //showToast()
            }
        }

        pw.showAsDropDown(
            binding.changeDocumentImg,
            (binding.changeDocumentImg!!.x - binding.changeDocumentImg!!.width).toInt(), 0
        )
    }

    private fun getSignatureFieldImageList(): ArrayList<Int> {
        val imagesList: ArrayList<Int> = ArrayList()
        imagesList.add(R.drawable.ic_signature)
        imagesList.add(R.drawable.ic_initials)
        imagesList.add(R.drawable.ic_name_field)
        imagesList.add(R.drawable.ic_date_signed)
        imagesList.add(R.drawable.ic_signer_email)
        return imagesList
    }

    private fun getSignatureFieldTitleList(): ArrayList<String> {
        val titleList: ArrayList<String> = ArrayList()
        titleList.add("Signature Field")
        titleList.add("Initials Field")
        titleList.add("Signer Name Field")
        titleList.add("Date Signed")
        titleList.add("Signer Email")
        return titleList
    }

    private fun getAdvancedFieldImageList(): ArrayList<Int> {
        val imagesList: ArrayList<Int> = ArrayList()
        imagesList.add(R.drawable.ic_secured_field)
        imagesList.add(R.drawable.ic_image_field)
        imagesList.add(R.drawable.ic_hyperlink)
        imagesList.add(R.drawable.ic_accept_button)
        imagesList.add(R.drawable.ic_decline_button)
        return imagesList
    }

    private fun getAdvancedFieldTitleList(): ArrayList<String> {
        val titleList: ArrayList<String> = ArrayList()
        titleList.add("Secured Field")
        titleList.add("Image Field")
        titleList.add("Hyperlink Field")
        titleList.add("Accept Button")
        titleList.add("Decline Button")
        return titleList
    }

    private fun getDataEntryFieldImageList(): ArrayList<Int> {
        val imagesList: ArrayList<Int> = ArrayList()
        imagesList.add(R.drawable.ic_text_field)
        imagesList.add(R.drawable.ic_text_box)
        imagesList.add(R.drawable.ic_date_field)
        imagesList.add(R.drawable.ic_checkbox)
        imagesList.add(R.drawable.ic_radio_button)
        imagesList.add(R.drawable.ic_dropdown)
        imagesList.add(R.drawable.ic_attachment)
        return imagesList
    }

    private fun getDataEntryFieldTitleList(): ArrayList<String> {
        val titleList: ArrayList<String> = ArrayList()
        titleList.add("Text Field")
        titleList.add("Text Box")
        titleList.add("Date Field")
        titleList.add("Checkbox Field")
        titleList.add("Radio Button")
        titleList.add("Dropdown Field")
        titleList.add("Attachment Field")
        return titleList
    }

    override fun onItemClicked(title: String, bgColor: String) {
        var visibleItemposition = 0
        var totalheight = 0f
        for (heightWidthModel in heightWidthList) {
            if (heightWidthModel.compressHeight != null) {
                totalheight += heightWidthModel.compressHeight!!
                Log.e("TotalHeight", "$totalheight")
                Log.e("ItemHeight", "${heightWidthModel.compressHeight!!}")
                if (totalheight > overallYScroll + 300) {
                    break
                } else {
                    visibleItemposition++
                }
            }
        }
//        linearLayoutManager.findFirstVisibleItemPosition()
        overallYScroll
        showPdfForEditingAdapter.setOnBottomFieldAdapterMethod(
            title,
            bgColor,
            visibleItemposition,
            180,
            120
        )
        // showToast(visibleItemposition.toString())
        showPdfForEditingAdapter.notifyDataSetChanged()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == DashboardActivity.REQUEST_CODE && resultCode == Activity.RESULT_OK) {

            if (isImageFile) {
                Log.e("", "")
            } else {
                GlobalScope.launch(Dispatchers.IO) {

                    GlobalScope.launch(Dispatchers.Main) {
                        showProgressDialog()
                    }

                    createPdf(cameraFilePath)
                }
            }

            // createPdf(cameraFilePath)
        } else if (requestCode == DashboardActivity.REQUEST_CODE_GALLERY && resultCode == Activity.RESULT_OK) {
            val selectedImageUri: Uri? = data?.data

            val picturePath = getPath(
                requireContext(),
                selectedImageUri!!
            )

            if (isImageFile) {
                chooseImageFilePath = picturePath
                val file = File(picturePath)
                val strFileName = file.name
                imageNameValue = strFileName
                imageFileNameTv!!.text = strFileName
                clearImage!!.doVisible()
                chooseImageLayout!!.doGone()
                //fileNameLayout!!.doVisible()
            } else {
                cameraFilePath = picturePath
                GlobalScope.launch(Dispatchers.IO) {

                    GlobalScope.launch(Dispatchers.Main) {
                        showProgressDialog()
                    }
                    createPdf(picturePath)
                }
            }


            //createPdf(picturePath)
        } else if (requestCode == DashboardActivity.REQUEST_FILE && resultCode == Activity.RESULT_OK) {

            val uri = data!!.data
            val path = getFilePath(requireContext(), uri!!)

            if (isFileReplace) {
                file = File(path!!)
                Observable.fromCallable {
                    pdfToBitmap(file!!)
                }
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe { list: ArrayList<PdfEditingItem> ->
                        showPdfForEditingAdapter.setList(list, fileNameList[0])

                    }
                isFileReplace = false
            } else {
                val filePathModel = FilePathModel(path!!, path)
                selectedDocList.add(filePathModel)
                fileNameList.add(path.substring(path.lastIndexOf("/")).removePrefix("/"))
                selectedFileNameAdapter.setList(fileNameList, selectedDocList)
                selectedFileNameAdapter.notifyDataSetChanged()
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun getFilePath(context: Context, contentUri: Uri): String? {
        try {
            val filePathColumn = arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.TITLE,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
            )

            val returnCursor = contentUri.let {
                context.contentResolver.query(
                    it,
                    filePathColumn,
                    null,
                    null,
                    null
                )
            }
            if (returnCursor != null) {
                returnCursor.moveToFirst()
                val nameIndex = returnCursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                val name = returnCursor.getString(nameIndex)
                val file = File(context.cacheDir, name)
                val inputStream = context.contentResolver.openInputStream(contentUri)
                val outputStream = FileOutputStream(file)
                var read: Int
                val maxBufferSize = 1 * 1024 * 1024
                val bytesAvailable = inputStream!!.available()

                val bufferSize = Integer.min(bytesAvailable, maxBufferSize)
                val buffers = ByteArray(bufferSize)

                while (inputStream.read(buffers).also { read = it } != -1) {
                    outputStream.write(buffers, 0, read)
                }

                inputStream.close()
                outputStream.close()
                return file.absolutePath
            } else {
                Log.d("", "returnCursor is null")
                return null
            }
        } catch (e: Exception) {
            Log.d("", "exception caught at getFilePath(): $e")
            return null
        }
    }

    override fun onItemSelected(position: Int, item: String, dialogId: Int) {
        if (dialogId == 101) {
            binding.documentNameTv.text = item
        }
    }

    override fun onDismiss(dialogId: Int) {
    }

    private fun createPdf(takenPhoto: String) {
        val randomString = UUID.randomUUID().toString().substring(0, 15)

        val pdfPath = File(
            requireContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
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
        hideProgressDialog()
        preferenceManager.setFilePath(pdfPath.absolutePath)
        preferenceManager.setUri(pdfPath.absolutePath)
        val filePathModel = FilePathModel(pdfPath.absolutePath, cameraFilePath)
        selectedDocList.add(filePathModel)
        fileNameList.add(
            pdfPath.absolutePath.substring(pdfPath.absolutePath.lastIndexOf("/"))
                .removePrefix("/")
        )
        selectedFileNameAdapter.setList(fileNameList, selectedDocList)
        selectedFileNameAdapter.notifyDataSetChanged()
    }

    override fun onPartyClicked(colorString: String, partyName: String, adapterPosition: Int) {
        partyNumber = adapterPosition

        selectedColorString = colorString
        optionFieldsAdapter.setList(imagesList, titleList, colorString)
        optionFieldsAdapter.notifyDataSetChanged()
        selectedPartyName = partyName
        binding.partyNameTv!!.text = partyName
        showPdfForEditingAdapter.setIndicatorText(partyName)

        binding.showColorView!!.setBackgroundColor(Color.parseColor(colorString))

        binding.selectedPartyLayout!!.doGone()
        binding.partyNameTv!!.doVisible()
        binding.showColorView!!.doVisible()
        binding.viewId!!.doGone()
    }

    private fun pdfToBitmap(pdfFile: File): ArrayList<PdfEditingItem> {
        openFilePath = pdfFile.absolutePath
        val bitmaps: ArrayList<PdfEditingItem> = ArrayList()
        try {
            renderer =
                PdfRenderer(
                    ParcelFileDescriptor.open(
                        pdfFile,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                )

            var bitmap: Bitmap
            pageCount = renderer!!.pageCount
            val wm = requireContext().getSystemService(Context.WINDOW_SERVICE) as WindowManager

            val metrics: WindowMetrics = wm.currentWindowMetrics
            val windowInsets = metrics.windowInsets
            val insets: Insets =
                windowInsets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.navigationBars()
                            or WindowInsets.Type.displayCutout()
                )

            val insetsWidth: Int = insets.right + insets.left
            val insetsHeight: Int = insets.top + insets.bottom

            val bounds: Rect = metrics.bounds
            val legacySize = Size(
                bounds.width() - insetsWidth,
                bounds.height() - insetsHeight
            )
            val finalWidth = legacySize.width
            for (i in 0 until pageCount!!) {
                val page: PdfRenderer.Page = renderer!!.openPage(i)

                val actualHeight = requireContext().dpToPx(page.height).toFloat()
                val actualWidth = requireContext().dpToPx(page.width).toFloat()

                val heightRatio: Double = (((finalWidth) * page.height) / page.width).toDouble()
                bitmap = Bitmap.createBitmap(
                    finalWidth,
                    heightRatio.toInt(),
                    Bitmap.Config.ARGB_8888
                )

                //after sometime will change these values
                val compressHeight = bitmap.height.toFloat()
                val compressWidth = bitmap.width.toFloat()
                val heightWithObject =
                    HeightWidthModel(actualHeight, actualWidth, compressHeight, compressWidth)
                heightWidthList.add(heightWithObject)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmaps.add(PdfEditingItem(bitmap, ArrayList()))
                page.close()
            }
            renderer!!.close()


        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return bitmaps
    }

    override fun onCanvasItemClicked(
        addedTextView: MyCustomCanvas,
        X: Int,
        Y: Int,
        selectedTitle: String?,
    ) {

        val inflater: LayoutInflater =
            requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view = inflater.inflate(R.layout.field_properties_layout, null, false)
        val pw = PopupWindow(
            view,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        val addFieldPropertiesTxt: TextView =
            pw.contentView.findViewById(R.id.addFieldPropertiesTxt)

        val deleteTxt: TextView =
            pw.contentView.findViewById(R.id.deleteTxt)


        addFieldPropertiesTxt.setOnClickListener {
            // showFieldPropertyDialog(selectedTitle!!)
            pw.dismiss()
        }

        pw.showAsDropDown(addedTextView, -50, -(Y + 118), Gravity.TOP)

    }

    override fun addFieldPropertiesClicked(
        fieldTag: String,
    ) {

        //showFieldPropertyDialog(selectedTitle, fieldTag, addedFieldX, addedFieldY)
        editFieldPropertiesDialog(commonAddedFieldList[fieldTag.toInt()])
    }

    private fun editFieldPropertiesDialog(
        fieldsData: SaveFieldsDataModel,

        ) {
        updateFieldsData = fieldsData
        bottomFieldPropertyDialog = Dialog(requireContext(), R.style.CustomBottomSheetStyle)
        val contentView: View = LayoutInflater.from(requireContext())
            .inflate(R.layout.add_field_properties_popup_layout, null)
        bottomFieldPropertyDialog!!.setContentView(contentView)

        val crossImg: ImageView = contentView.findViewById(R.id.crossImg)
        val saveFieldData: TextView = contentView.findViewById(R.id.saveFieldData)
        choosePartyTv = contentView.findViewById(R.id.choosePartyTv)
        dateFormatTv = contentView.findViewById(R.id.dateFormatTv)
        selectedFontTv = contentView.findViewById(R.id.selectedFontTv)
        selectColorTv = contentView.findViewById(R.id.selectColorTv)
        numberFormatTv = contentView.findViewById(R.id.numberFormatTv)
        val fieldPropertyTitleTv: TextView = contentView.findViewById(R.id.fieldPropertyTitleTv)
        val typeOfEditingRecyclerview: RecyclerView =
            contentView.findViewById(R.id.typeOfEditingRecyclerview)
        val addDropDownListRecyclerview: RecyclerView =
            contentView.findViewById(R.id.addDropDownListRecyclerview)

        val valueMandatoryCheckBox: CheckBox = contentView.findViewById(R.id.valueMandatoryCheckBox)
        val viewOnlyCheckBox: CheckBox = contentView.findViewById(R.id.viewOnlyCheckBox)
        val includeFileNameCheckBox: CheckBox =
            contentView.findViewById(R.id.includeFileNameCheckBox)

        nameEmailLayout = contentView.findViewById(R.id.nameEmailLayout)
        editTextPersonEmail = contentView.findViewById(R.id.editTextPersonEmail)

        nameWithoutBgLayout =
            contentView.findViewById(R.id.nameWithoutBgLayout)

        editTextNameWithoutBg =
            contentView.findViewById(R.id.editTextNameWithoutBg)

        val tabOrderEt: EditText = contentView.findViewById(R.id.tabOrderEt)
        val editTextDefaultValue: EditText = contentView.findViewById(R.id.editTextDefaultValue)
        val editTextDescription: EditText = contentView.findViewById(R.id.editTextDescription)
        val characterLimitEt: EditText = contentView.findViewById(R.id.characterLimitEt)
        val editTextcharacterToDisplay: EditText =
            contentView.findViewById(R.id.editTextcharacterToDisplay)
        val descriptionLayout: ConstraintLayout = contentView.findViewById(R.id.descriptionLayout)
        val choosePartyLayout: ConstraintLayout = contentView.findViewById(R.id.choosePartyLayout)

        val characterToDisplayLayout: ConstraintLayout =
            contentView.findViewById(R.id.characterToDisplayLayout)
        val defaultValueLayout: ConstraintLayout = contentView.findViewById(R.id.defaultValueLayout)
        val dateFormatLayout: ConstraintLayout = contentView.findViewById(R.id.dateFormatLayout)
        val tabOrderLayout: ConstraintLayout = contentView.findViewById(R.id.tabOrderLayout)
        val dropDownLayout: LinearLayout = contentView.findViewById(R.id.dropDownLayout)
        val uploadImageLayout: RelativeLayout = contentView.findViewById(R.id.uploadImageLayout)

        val imageHeightLayout: ConstraintLayout = contentView.findViewById(R.id.imageHeightLayout)
        val imageWidthLayout: ConstraintLayout = contentView.findViewById(R.id.imageWidthLayout)
        val editTextImageWidth: EditText = contentView.findViewById(R.id.editTextImageWidth)
        val editTextImageHeight: EditText = contentView.findViewById(R.id.editTextImageHeight)
        val hyperlinkLayout: ConstraintLayout = contentView.findViewById(R.id.hyperlinkLayout)
        val openYourHyperlinkTv: TextView = contentView.findViewById(R.id.openYourHyperlinkTv)
        val editTextHyperlink: EditText = contentView.findViewById(R.id.editTextHyperlink)
        val openYourHyperlinkTvLayout: RelativeLayout =
            contentView.findViewById(R.id.openYourHyperlinkTvLayout)
        val checkBoxRadioBtnGroupLayout: LinearLayout =
            contentView.findViewById(R.id.checkBoxRadioBtnGroupLayout)
        checkBoxAndRadioRecyclerview =
            contentView.findViewById(R.id.checkBoxAndRadioRecyclerview)
        val characterLimitLayout: ConstraintLayout =
            contentView.findViewById(R.id.characterLimitLayout)
        val numberFormatLayout: ConstraintLayout = contentView.findViewById(R.id.numberFormatLayout)
        val alignmentSizeLayout: LinearLayout = contentView.findViewById(R.id.alignmentSizeLayout)
        val textLeftAlignBtn: ImageView = contentView.findViewById(R.id.textLeftAlignBtn)
        val textRightAlignBtn: ImageView = contentView.findViewById(R.id.textRightAlignBtn)
        val textCenterAlignBtn: ImageView = contentView.findViewById(R.id.textCenterAlignBtn)
        val fontColorLayout: LinearLayout = contentView.findViewById(R.id.fontColorLayout)
        val typeOfAlignment: LinearLayout = contentView.findViewById(R.id.typeOfAlignment)
        val fontSizeLayout: LinearLayout = contentView.findViewById(R.id.fontSizeLayout)
        val selectedFontTvSecond: Spinner = contentView.findViewById(R.id.selectedFontTvSecond)
        val selectedColorCard: CardView = contentView.findViewById(R.id.selectedColorCard)
        val dropDownAddTv: TextView = contentView.findViewById(R.id.dropDownAddTv)
        val editTextDropDown: EditText = contentView.findViewById(R.id.editTextDropDown)
        editTextCheckBoxRadioBtnGroupName =
            contentView.findViewById(R.id.editTextCheckBoxRadioBtnGroupName)
        val radioGroup: RadioGroup = contentView.findViewById(R.id.radioGroup)
        allowOnlyOneRadioBtn = contentView.findViewById(R.id.allowOnlyOneRadioBtn)
        allowMultipleRadioBtn = contentView.findViewById(R.id.allowMultipleRadioBtn)
        checkBoxRadioBtnGroupNameBtnTitle =
            contentView.findViewById(R.id.checkBoxRadioBtnGroupNameBtnTitle)
        val checkBoxRadioBtnGroupNameTitle: TextView =
            contentView.findViewById(R.id.checkBoxRadioBtnGroupNameTitle)


        val markDependentFieldLayout: LinearLayout =
            contentView.findViewById(R.id.markDependentFieldLayout)

        val markDependentFieldCheckBox: CheckBox =
            contentView.findViewById(R.id.markDependentFieldCheckBox)


        val selectParentFieldTvLayout: ConstraintLayout =
            contentView.findViewById(R.id.selectParentFieldTvLayout)

        val selectParentFieldTv: Spinner = contentView.findViewById(R.id.selectParentFieldTv)

        val allowBlankContainsLayout: LinearLayout =
            contentView.findViewById(R.id.allowBlankContainsLayout)
        val isBlankCheckBox: CheckBox = contentView.findViewById(R.id.isBlankCheckBox)
        val isAllowNullCheckBox: CheckBox = contentView.findViewById(R.id.isAllowNullCheckBox)
        val isContainsBox: CheckBox = contentView.findViewById(R.id.isContainsBox)

        val selectTypeCheckOrRadioFieldLayout: ConstraintLayout =
            contentView.findViewById(R.id.selectTypeCheckOrRadioFieldLayout)
        val selectTypeCheckOrRadioField: Spinner =
            contentView.findViewById(R.id.selectTypeCheckOrRadioField)

        val selectedTypeTextLayout: ConstraintLayout =
            contentView.findViewById(R.id.selectedTypeTextLayout)
        val editTextSelectedTypeTex: EditText =
            contentView.findViewById(R.id.editTextSelectedTypeTex)

        if (!partyNameList.contains("No Party Selected"))
            partyNameList.add(0, "No Party Selected")


//        val checkUncheckArray = getCheckUncheckArray()


//        val fontArray = getFontArray()
//        val adapterFont = ArrayAdapter(requireContext(), R.layout.spinner_item, fontArray)
//        selectedFontTv.adapter = adapterFont
//        val fontSpinnerPosition = adapterFont.getPosition("10")
//        selectedFontTv.setSelection(fontSpinnerPosition)


//        val adapterSelectTypeCheckOrRadio = ArrayAdapter(
//            requireContext(),
//            R.layout.spinner_item, checkUncheckArray
//        )
//        selectTypeCheckOrRadioField.adapter = adapterSelectTypeCheckOrRadio

        val adapterDependentType = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item, dependentTypeArray
        )
        selectParentFieldTv.adapter = adapterDependentType

        addDropDownListRecyclerview.adapter = addedDropDownAdapter

        val selectedTitle = fieldsData.fieldTitle
        fieldPropertyTitleTv.text = "$selectedTitle ${"Properties"}"

        val item = commonAddedFieldList.find { it.fieldTitle == selectedTitle }
        val index = commonAddedFieldList.indexOf(item)
        val partyResponsibleData: Properties =
            getFieldsTitlesDataForOtherInfo(
                fieldsData.properties,
                "Party Responsible"
            ) as Properties
        when (selectedTitle) {

            "Signature Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )

                GlobalScope.launch {
                    Dispatchers.Main
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
            "Initials Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                GlobalScope.launch {
                    Dispatchers.Main
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }

            }
            "Signer Name Field" -> {

                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameEmailLayout!!.doVisible()
                descriptionLayout.doVisible()
                defaultValueLayout.doVisible()
                alignmentSizeLayout.doVisible()
                fontColorLayout.doVisible()
                markDependentFieldLayout.doVisible()

                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextPersonEmail!!.text = getFieldsTitlesData(
                    fieldsData.properties,
                    "Name (optional)"
                ) as String
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextDefaultValue.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Default Value (optional)"
                    ) as String
                )

                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties

                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    setTextAlignment(
                        textLeftAlignBtn,
                        textRightAlignBtn,
                        textCenterAlignBtn,
                        fontData,
                        selectedFontTv
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                }

            }
            "Date Signed" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameEmailLayout!!.doVisible()
                descriptionLayout.doVisible()
                defaultValueLayout.doVisible()
                alignmentSizeLayout.doVisible()
                fontColorLayout.doVisible()
                dateFormatLayout.doVisible()
                markDependentFieldLayout.doVisible()
                //setAlignment(textLeftAlignBtn, textRightAlignBtn, textCenterAlignBtn)


                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextPersonEmail!!.text =
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextDefaultValue.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Default Value (optional)"
                    ) as String
                )
                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties



                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    setTextAlignment(
                        textLeftAlignBtn,
                        textRightAlignBtn,
                        textCenterAlignBtn,
                        fontData,
                        selectedFontTv
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateDateFormatForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Date Format"
                        ) as String
                    )
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                }
            }
            "Signer Email" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameEmailLayout!!.doVisible()
                descriptionLayout.doVisible()
                defaultValueLayout.doVisible()
                alignmentSizeLayout.doVisible()
                fontColorLayout.doVisible()
                markDependentFieldLayout.doVisible()
                //setAlignment(textLeftAlignBtn, textRightAlignBtn, textCenterAlignBtn)

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextPersonEmail!!.text =
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextDefaultValue.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Default Value (optional)"
                    ) as String
                )

                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    setTextAlignment(
                        textLeftAlignBtn,
                        textRightAlignBtn,
                        textCenterAlignBtn,
                        fontData,
                        selectedFontTv
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                }
            }
            "Text Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                viewOnlyCheckBox.doVisible()
                includeFileNameCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                defaultValueLayout.doVisible()
                alignmentSizeLayout.doVisible()
                fontColorLayout.doVisible()
                characterLimitLayout.doVisible()
                numberFormatLayout.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                viewOnlyCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "View Only") as Boolean
                includeFileNameCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Include in File Name") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextDefaultValue.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Default Value (optional)"
                    ) as String
                )

                characterLimitEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Character Limit"
                    ) as String
                )

                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    setTextAlignment(
                        textLeftAlignBtn,
                        textRightAlignBtn,
                        textCenterAlignBtn,
                        fontData,
                        selectedFontTv
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                    updateTypeNumbersArrayForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Validation"
                        ) as String
                    )
                }
            }
            "Text Box" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                viewOnlyCheckBox.doVisible()
                //includeFileNameCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                defaultValueLayout.doVisible()
                alignmentSizeLayout.doVisible()
                fontColorLayout.doVisible()
                characterLimitLayout.doVisible()
                numberFormatLayout.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                viewOnlyCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "View Only") as Boolean
//                includeFileNameCheckBox.isChecked =
//                    getFieldsTitlesData(fieldsData.properties, "Include in File Name") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextDefaultValue.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Default Value (optional)"
                    ) as String
                )

                characterLimitEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Character Limit"
                    ) as String


                )

                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    setTextAlignment(
                        textLeftAlignBtn,
                        textRightAlignBtn,
                        textCenterAlignBtn,
                        fontData,
                        selectedFontTv
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                    updateTypeNumbersArrayForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Validation"
                        ) as String


                    )
                }

            }
            "Date Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                viewOnlyCheckBox.doVisible()
                //includeFileNameCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                alignmentSizeLayout.doVisible()
                fontColorLayout.doVisible()
                dateFormatLayout.doVisible()
                markDependentFieldLayout.doVisible()

                // setAlignment(textLeftAlignBtn, textRightAlignBtn, textCenterAlignBtn)

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                viewOnlyCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "View Only") as Boolean
//                includeFileNameCheckBox.isChecked =
//                    getFieldsTitlesData(fieldsData.properties, "Include in File Name") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )

                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    setTextAlignment(
                        textLeftAlignBtn,
                        textRightAlignBtn,
                        textCenterAlignBtn,
                        fontData,
                        selectedFontTv
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateDateFormatForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Date Format"
                        ) as String
                    )
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                }
            }
            "Checkbox Field" -> {
                choosePartyLayout.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                checkBoxRadioBtnGroupLayout.doVisible()
                checkBoxRadioBtnGroupNameTitle.text = getString(R.string.checkbox_group_optional)
                checkBoxRadioBtnGroupNameBtnTitle!!.text =
                    getString(R.string.checkbox_group_mandatory)
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String

                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )

                val checkBoxData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Checkbox Group (Optional)"
                    ) as Properties

                if (checkBoxGroupList.size > 0) {
                    checkboxAndRadioNameAdapter.setList(checkBoxGroupList)
                    checkBoxAndRadioRecyclerview!!.adapter = checkboxAndRadioNameAdapter

                }
                editTextCheckBoxRadioBtnGroupName!!.setText(checkBoxData.value as String)

                editTextCheckBoxRadioBtnGroupName!!.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int,
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int,
                    ) {
                        if (s!!.isNotEmpty()) {
                            val valueMandatoryProperty =
                                getIndexProperty(
                                    fieldsData.properties,
                                    "Checkbox Group (Optional)"
                                )
                            valueMandatoryProperty.value = s.toString()
                            updateFieldsDataObject(
                                valueMandatoryProperty,
                                "Checkbox Group (Optional)"
                            )
                            if (checkBoxGroupList.size > 0) {
                                checkBoxAndRadioRecyclerview!!.doVisible()
                                filter(s.toString())
                            }

                        } else {
                            val valueMandatoryProperty =
                                getIndexProperty(fieldsData.properties, "Checkbox Group (Optional)")
                            valueMandatoryProperty.value = ""
                            updateFieldsDataObject(
                                valueMandatoryProperty,
                                "Checkbox Group (Optional)"
                            )
                            checkBoxAndRadioRecyclerview!!.doGone()
                        }
                    }

                    override fun afterTextChanged(editable: Editable?) {


                    }
                })
                allowOnlyOneRadioBtn!!.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.allowCheckingOnlyOneCheckboxValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                    } else {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.allowCheckingOnlyOneCheckboxValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    }
                }

                allowMultipleRadioBtn!!.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.allowCheckingMultipleCheckboxValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    } else {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.allowCheckingMultipleCheckboxValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    }
                }
                allowMultipleRadioBtn!!.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.allowCheckingMultipleCheckboxValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    } else {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.allowCheckingMultipleCheckboxValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    }
                }
                checkBoxRadioBtnGroupNameBtnTitle!!.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.checkboxGroupMandatoryValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    } else {
                        val updateRadioBtnOrCheckBox: Properties = checkBoxData
                        val btnData: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                        btnData.checkboxGroupMandatoryValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Checkbox Group (Optional)"
                        )
                    }
                }

                val checkBoxDataInfo: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                allowOnlyOneRadioBtn!!.isChecked =
                    checkBoxDataInfo.allowCheckingOnlyOneCheckboxValue
                allowMultipleRadioBtn!!.isChecked =
                    checkBoxDataInfo.allowCheckingMultipleCheckboxValue
                checkBoxRadioBtnGroupNameBtnTitle!!.isChecked =
                    checkBoxDataInfo.checkboxGroupMandatoryValue

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )

                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
            "Radio Button" -> {
                choosePartyLayout.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                radioGroup.doGone()
                checkBoxRadioBtnGroupLayout.doVisible()
                checkBoxRadioBtnGroupNameTitle.text =
                    getString(R.string.radio_btn_group_optional)
                checkBoxRadioBtnGroupNameBtnTitle!!.text =
                    getString(R.string.radio_group_btn_mandatory)
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                val radioBtnData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Radio Button Group (Optional)"
                    ) as Properties
                if (radioBtnGroupList.size > 0) {
                    checkboxAndRadioNameAdapter.setList(radioBtnGroupList)
                    checkBoxAndRadioRecyclerview!!.adapter = checkboxAndRadioNameAdapter

                }
                editTextCheckBoxRadioBtnGroupName!!.setText(radioBtnData.value as String)
                val checkBoxDataInfo: RadioButtonGroup = radioBtnData.otherInfo as RadioButtonGroup
                checkBoxRadioBtnGroupNameBtnTitle!!.isChecked =
                    checkBoxDataInfo.radioButtonGroupMandatoryValue
                editTextCheckBoxRadioBtnGroupName!!.addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(
                        s: CharSequence?,
                        start: Int,
                        count: Int,
                        after: Int,
                    ) {
                    }

                    override fun onTextChanged(
                        s: CharSequence?,
                        start: Int,
                        before: Int,
                        count: Int,
                    ) {
                        if (s!!.isNotEmpty()) {
                            val valueMandatoryProperty =
                                getIndexProperty(
                                    fieldsData.properties,
                                    "Radio Button Group (Optional)"
                                )
                            valueMandatoryProperty.value = s.toString()
                            updateFieldsDataObject(
                                valueMandatoryProperty,
                                "Radio Button Group (Optional)"
                            )
                            if (radioBtnGroupList.size > 0) {
                                checkBoxAndRadioRecyclerview!!.doVisible()
                                filter(s.toString())
                            }

                        } else {
                            val valueMandatoryProperty =
                                getIndexProperty(
                                    fieldsData.properties,
                                    "Radio Button Group (Optional)"
                                )
                            valueMandatoryProperty.value = ""
                            updateFieldsDataObject(
                                valueMandatoryProperty,
                                "Radio Button Group (Optional)"
                            )

                            checkBoxAndRadioRecyclerview!!.doGone()
                        }

                    }

                    override fun afterTextChanged(editable: Editable?) {

                    }
                })

                checkBoxRadioBtnGroupNameBtnTitle!!.setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        val updateRadioBtnOrCheckBox: Properties = radioBtnData
                        val btnData: RadioButtonGroup = radioBtnData.otherInfo as RadioButtonGroup
                        btnData.radioButtonGroupMandatoryValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Radio Button Group (Optional)"
                        )
                    } else {
                        val updateRadioBtnOrCheckBox: Properties = radioBtnData
                        val btnData: RadioButtonGroup = radioBtnData.otherInfo as RadioButtonGroup
                        btnData.radioButtonGroupMandatoryValue = isChecked
                        updateRadioBtnOrCheckBox.otherInfo = btnData
                        updateFieldsDataObject(
                            updateRadioBtnOrCheckBox,
                            "Radio Button Group (Optional)"
                        )
                    }
                }


                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties

                GlobalScope.launch {
                    Dispatchers.Main

                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
            "Dropdown Field" -> {
                choosePartyLayout.doVisible()
                addedDropDownValueList.clear()
                valueMandatoryCheckBox.doVisible()
                viewOnlyCheckBox.doVisible()
//                includeFileNameCheckBox.doVisible()
                addedDropDownAdapter.setList(addedDropDownValueList)
                addedDropDownAdapter.notifyDataSetChanged()
                tabOrderLayout.doVisible()
                fontColorLayout.doVisible()
                fontSizeLayout.doVisible()
                dropDownLayout.doVisible()
                descriptionLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                addDropDownListRecyclerview.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                viewOnlyCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "View Only") as Boolean
//                includeFileNameCheckBox.isChecked =
//                    getFieldsTitlesData(fieldsData.properties, "Include in File Name") as Boolean
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (optional)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )

//                    setTextAlignment(
//                        textLeftAlignBtn,
//                        textRightAlignBtn,
//                        textCenterAlignBtn,
//                        fontData,
//                        selectedFontTv
//                    )
                    updatefontSizeForSecureField(getFieldsTitlesData(
                        fieldsData.properties,
                        "Font Size"
                    ) as String, selectedFontTvSecond)
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                }

            }
            "Attachment Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
//                includeFileNameCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean

//                includeFileNameCheckBox.isChecked =
//                    getFieldsTitlesData(fieldsData.properties, "Include in File Name") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (Recommended)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
            "Secured Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                characterToDisplayLayout.doVisible()
                fontColorLayout.doVisible()
                fontSizeLayout.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (Recommended)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean

                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )


                editTextcharacterToDisplay.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Characters to Display(defaults is 0)"
                    ) as String


                )

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                    updatefontSizeForSecureField(getFieldsTitlesData(
                        fieldsData.properties,
                        "Font Size"
                    ) as String, selectedFontTvSecond)
                }
            }
            "Image Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                tabOrderLayout.doVisible()
                nameWithoutBgLayout!!.doVisible()
                descriptionLayout.doVisible()
                imageHeightLayout.doVisible()
                imageWidthLayout.doVisible()
                uploadImageLayout.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean

                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (Recommended)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextImageWidth.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Image Width (px)"
                    ) as String
                )
                editTextImageHeight.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Image Height (px)"
                    ) as String
                )
                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )

                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
            "Hyperlink Field" -> {
                choosePartyLayout.doVisible()
                valueMandatoryCheckBox.doVisible()
                viewOnlyCheckBox.doVisible()
                nameWithoutBgLayout!!.doVisible()
                defaultValueLayout.doVisible()
                hyperlinkLayout.doVisible()
                openYourHyperlinkTvLayout.doVisible()
                descriptionLayout.doVisible()
                fontSizeLayout.doVisible()
                fontColorLayout.doVisible()
                tabOrderLayout.doVisible()
                markDependentFieldLayout.doVisible()

                selectedPartyName =
                    getFieldsTitlesData(fieldsData.properties, "Party Responsible") as String
                valueMandatoryCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Value Mandatory") as Boolean
                viewOnlyCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "View Only") as Boolean
                tabOrderEt.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Tab Order"
                    ) as String
                )
                editTextNameWithoutBg!!.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Name (Recommended)"
                    ) as String
                )
                editTextDescription.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Description (optional)"
                    ) as String
                )
                editTextDefaultValue.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Default Value (optional)"
                    ) as String
                )
                editTextHyperlink.setText(
                    getFieldsTitlesData(
                        fieldsData.properties,
                        "Hyperlink URL (recommended)"
                    ) as String
                )

                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties


                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties


                GlobalScope.launch {
                    Dispatchers.Main
                    setMarkDependentData(
                        markDependentData,
                        markDependentFieldCheckBox,
                        selectParentFieldTvLayout,
                        selectParentFieldTv,
                        allowBlankContainsLayout,
                        isBlankCheckBox,
                        isAllowNullCheckBox,
                        isContainsBox,
                        selectTypeCheckOrRadioFieldLayout,
                        selectTypeCheckOrRadioField,
                        selectedTypeTextLayout,
                        editTextSelectedTypeTex
                    )
//                    setTextAlignment(
//                        textLeftAlignBtn,
//                        textRightAlignBtn,
//                        textCenterAlignBtn,
//                        fontData,
//                        selectedFontTv
//                    )
                    updatefontSizeForSecureField(getFieldsTitlesData(
                        fieldsData.properties,
                        "Font Size"
                    ) as String, selectedFontTvSecond)
                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                    updateFontColorForTheField(
                        getFieldsTitlesData(
                            fieldsData.properties,
                            "Font Color"
                        ) as String, selectedColorCard
                    )
                }
            }
            "Accept Button" -> {
                choosePartyLayout.doVisible()
                GlobalScope.launch {
                    Dispatchers.Main

                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
            "Decline Button" -> {
                choosePartyLayout.doVisible()
                GlobalScope.launch {
                    Dispatchers.Main

                    updateSelectedPartyForTheField(partyResponsibleData.otherInfo)
                }
            }
        }

        selectedFieldPartyName = selectedPartyName
        var selectedColorValue: String?
        crossImg.setOnClickListener {
            bottomFieldPropertyDialog!!.dismiss()
        }

        openYourHyperlinkTv.setOnClickListener {
            if (editTextHyperlink.text.toString().isNotEmpty()) {
                val urlString = editTextHyperlink.text.toString()
                val url = "http://www.$urlString"
                if (URLUtil.isValidUrl(url)) {
                    val uri = Uri.parse("http://www.$urlString")
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    startActivity(intent)
                } else {
                    showToast("Invalid url")
                }

            }
        }

        tabOrderEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Tab Order")
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(valueMandatoryProperty, "Tab Order")
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Tab Order")
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(valueMandatoryProperty, "Tab Order")
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })

        editTextDescription.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Description (optional)")
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(valueMandatoryProperty, "Description (optional)")
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Description (optional)")
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(valueMandatoryProperty, "Description (optional)")
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })
        editTextDefaultValue.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Default Value (optional)")
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(valueMandatoryProperty, "Default Value (optional)")
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Default Value (optional)")
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(valueMandatoryProperty, "Default Value (optional)")
                }
                if (characterLimitLayout.isVisible) {
                    activity!!.runOnUiThread {
                        validateCharcterLimit(editTextDefaultValue,
                            updateFieldsData!!)
                    }
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })

        if (selectedTitle == "Attachment Field" || selectedTitle == "Secured Field" ||
            selectedTitle == "Image Field" || selectedTitle == "Hyperlink Field"
        ) {
            editTextNameWithoutBg!!.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s!!.isNotEmpty()) {
                        val valueMandatoryProperty =
                            getIndexProperty(fieldsData.properties, "Name (Recommended)")
                        valueMandatoryProperty.value = s.toString()
                        updateFieldsDataObject(valueMandatoryProperty, "Name (Recommended)")
                    } else {
                        val valueMandatoryProperty =
                            getIndexProperty(fieldsData.properties, "Name (Recommended)")
                        valueMandatoryProperty.value = ""
                        updateFieldsDataObject(valueMandatoryProperty, "Name (Recommended)")
                    }
                }

                override fun afterTextChanged(editable: Editable?) {

                }
            })
        } else {
            editTextNameWithoutBg!!.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s!!.isNotEmpty()) {

                        val valueMandatoryProperty =
                            getIndexProperty(fieldsData.properties, "Name (optional)")
                        valueMandatoryProperty.value = s.toString()
                        updateFieldsDataObject(valueMandatoryProperty, "Name (optional)")
                    } else {
                        val valueMandatoryProperty =
                            getIndexProperty(fieldsData.properties, "Name (optional)")
                        valueMandatoryProperty.value = ""
                        updateFieldsDataObject(valueMandatoryProperty, "Name (optional)")
                    }


                }

                override fun afterTextChanged(editable: Editable?) {

                }
            })
        }

        characterLimitEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {

                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Character Limit")
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(valueMandatoryProperty, "Character Limit")
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(fieldsData.properties, "Character Limit")
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(valueMandatoryProperty, "Character Limit")
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })

        editTextcharacterToDisplay.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Characters to Display(defaults is 0)"
                        )
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Characters to Display(defaults is 0)"
                    )
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Characters to Display(defaults is 0)"
                        )
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Characters to Display(defaults is 0)"
                    )
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })

        editTextImageWidth.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Image Width (px)"
                        )
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Image Width (px)"
                    )
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Image Width (px)"
                        )
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Image Width (px)"
                    )
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })
        editTextImageHeight.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Image Height (px)"
                        )
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Image Height (px)"
                    )
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Image Height (px)"
                        )
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Image Height (px)"
                    )
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })
        editTextHyperlink.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.isNotEmpty()) {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Hyperlink URL (recommended)"
                        )
                    valueMandatoryProperty.value = s.toString()
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Hyperlink URL (recommended)"
                    )
                } else {
                    val valueMandatoryProperty =
                        getIndexProperty(
                            fieldsData.properties,
                            "Hyperlink URL (recommended)"
                        )
                    valueMandatoryProperty.value = ""
                    updateFieldsDataObject(
                        valueMandatoryProperty,
                        "Hyperlink URL (recommended)"
                    )
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })

        valueMandatoryCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {

                val valueMandatoryProperty =
                    getIndexProperty(fieldsData.properties, "Value Mandatory")
                valueMandatoryProperty.value = isChecked
                updateFieldsDataObject(valueMandatoryProperty, "Value Mandatory")

            } else {
                val valueMandatoryProperty =
                    getIndexProperty(fieldsData.properties, "Value Mandatory")
                valueMandatoryProperty.value = isChecked
                updateFieldsDataObject(
                    valueMandatoryProperty,
                    "Value Mandatory"
                )

            }
        }

        viewOnlyCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {

                val valueMandatoryProperty =
                    getIndexProperty(fieldsData.properties, "View Only")
                valueMandatoryProperty.value = isChecked
                updateFieldsDataObject(valueMandatoryProperty, "View Only")

            } else {
                val valueMandatoryProperty =
                    getIndexProperty(fieldsData.properties, "View Only")
                valueMandatoryProperty.value = isChecked
                updateFieldsDataObject(
                    valueMandatoryProperty,
                    "View Only"
                )


                includeFileNameCheckBox.isChecked =
                    getFieldsTitlesData(fieldsData.properties, "Include in File Name") as Boolean
            }
        }

        includeFileNameCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {

                val valueMandatoryProperty =
                    getIndexProperty(fieldsData.properties, "Include in File Name")
                valueMandatoryProperty.value = isChecked
                updateFieldsDataObject(valueMandatoryProperty, "Include in File Name")

            } else {
                val valueMandatoryProperty =
                    getIndexProperty(fieldsData.properties, "Include in File Name")
                valueMandatoryProperty.value = isChecked
                updateFieldsDataObject(
                    valueMandatoryProperty,
                    "Include in File Name"
                )

            }
        }
        saveFieldData.setOnClickListener {

//            if (markAsdepent) {
//                val dependentFieldsModel = DependentFieldsModel(
//                    if (selectedTypeTextLayout.isVisible) editTextSelectedTypeTex.text.toString() else parentFieldValue,
//                    if (nameEmailLayout!!.isVisible) editTextPersonEmail!!.text.toString() else editTextNameWithoutBg!!.text.toString(),
//                    options,
//                    parentFieldName
//                )
//                dependentFieldsList.add(dependentFieldsModel)
//            }

            if (selectedTitle == "Text Field" || selectedTitle == "Text Box" ||
                selectedTitle == "Checkbox Field" || selectedTitle == "Radio Button"
                || selectedTitle == "Dropdown Field"
            ) {
                if (nameEmailLayout!!.isVisible) {
                    if (!dependentTypeArray.contains(editTextPersonEmail!!.text.toString()))
                        dependentTypeArray.add(editTextPersonEmail!!.text.toString())
                } else if (checkBoxRadioBtnGroupLayout.isVisible) {
                    if (!dependentTypeArray.contains(editTextNameWithoutBg!!.text.toString() + "(CheckBox)"))
                        dependentTypeArray.add(editTextNameWithoutBg!!.text.toString() + "(CheckBox)")
                } else {
                    if (!dependentTypeArray.contains(editTextNameWithoutBg!!.text.toString()))
                        dependentTypeArray.add(editTextNameWithoutBg!!.text.toString())
                }
            }

            if (updateFieldsData!!.fieldTitle == "Checkbox Field") {
                val checkBoxData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        updateFieldsData!!.properties,
                        "Checkbox Group (Optional)"
                    ) as Properties
                val checkBoxDataInfo: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
                updateGroupInfo(checkBoxData.value as String,
                    checkBoxDataInfo.allowCheckingMultipleCheckboxValue,
                    true, checkBoxDataInfo.checkboxGroupMandatoryValue)
            }
            if (updateFieldsData!!.fieldTitle == "Radio Button") {
                val radioBoxData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        updateFieldsData!!.properties,
                        "Radio Button Group (Optional)"
                    ) as Properties
                val checkBoxDataInfo: RadioButtonGroup = radioBoxData.otherInfo as RadioButtonGroup
                updateGroupInfo(radioBoxData.value as String,
                    true,
                    false,
                    checkBoxDataInfo.radioButtonGroupMandatoryValue)
            }

            commonAddedFieldList[fieldsData.index!!] = updateFieldsData!!

            updatePartyIndicator(fontColorLayout,
                alignmentSizeLayout,
                nameWithoutBgLayout!!,
                defaultValueLayout,
                commonAddedFieldList,
                dropDownLayout,
                fontSizeLayout,
                imageHeightLayout, updateFieldsData!!)

            bottomFieldPropertyDialog!!.dismiss()
            updateFieldsData = null
        }

        dropDownAddTv.setOnClickListener {
            addedDropDownValueList.add(editTextDropDown.getString())
            addedDropDownAdapter.setList(addedDropDownValueList)
            addedDropDownAdapter.notifyDataSetChanged()
            editTextDropDown.setText("")
        }


        choosePartyTv.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {
                val partyResponsibleProperty =
                    getIndexProperty(fieldsData.properties, "Party Responsible")
                partyResponsibleProperty.value = parent.getItemAtPosition(position).toString()
                partyResponsibleProperty.otherInfo = position - 1
                updateFieldsDataObject(
                    partyResponsibleProperty,
                    "Party Responsible"
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }
        dateFormatTv.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {

                val partyResponsibleProperty =
                    getIndexProperty(fieldsData.properties, "Date Format")
                partyResponsibleProperty.value = parent.getItemAtPosition(position).toString()
                updateFieldsDataObject(
                    partyResponsibleProperty,
                    "Date Format"
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }

        selectedFontTv.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {
                //showToast(parent.getItemAtPosition(position).toString())
                fontSize = parent.getItemAtPosition(position).toString().toInt()
                val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                    fieldsData.properties,
                    "Text Alignment (optional)"
                ) as Properties
                val updateAlignmentAndFont: Properties = fontData
                val fontSizeData: TextAlignmentAndSize = fontData.otherInfo as TextAlignmentAndSize
                fontSizeData.fontSizeValue = parent.getItemAtPosition(position).toString()
                updateAlignmentAndFont.otherInfo = fontSizeData
                updateFieldsDataObject(updateAlignmentAndFont, "Text Alignment (optional)")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }

        selectedFontTvSecond.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {
                val partyResponsibleProperty =
                    getIndexProperty(fieldsData.properties, "Font Size")
                partyResponsibleProperty.value = parent.getItemAtPosition(position).toString()
                updateFieldsDataObject(
                    partyResponsibleProperty,
                    "Font Size"
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }

        selectColorTv.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {

                selectedColorValue =
                    getColorFromColorName(parent.getItemAtPosition(position).toString())
                selectedColorCard.setCardBackgroundColor(Color.parseColor(selectedColorValue))
                val partyResponsibleProperty = getIndexProperty(fieldsData.properties, "Font Color")
                partyResponsibleProperty.value = parent.getItemAtPosition(position).toString()
                updateFieldsDataObject(
                    partyResponsibleProperty,
                    "Font Color"
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }

        numberFormatTv.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {
                val partyResponsibleProperty =
                    getIndexProperty(fieldsData.properties, "Validation")
                partyResponsibleProperty.value = parent.getItemAtPosition(position).toString()
                updateFieldsDataObject(
                    partyResponsibleProperty,
                    "Validation"
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }


        isAllowNullCheckBox.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {
                isBlankCheckBox.isChecked = false
                isContainsBox.isChecked = false
                isAllowNullCheckBox.isChecked = true

                selectedTypeTextLayout.doGone()

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties
                val parentData: Properties = markDependentData
                val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                btnData.containsValue = "allownull"
                markDependentData.otherInfo = btnData
                updateFieldsDataObject(
                    parentData,
                    "Mark it as Dependent Field"
                )
            }

        }

        isBlankCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                isAllowNullCheckBox.isChecked = false
                isContainsBox.isChecked = false
                isBlankCheckBox.isChecked = true

                selectedTypeTextLayout.doGone()

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties
                val parentData: Properties = markDependentData
                val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                btnData.containsValue = "isblank"
                markDependentData.otherInfo = btnData
                updateFieldsDataObject(
                    parentData,
                    "Mark it as Dependent Field"
                )
            }

        }
        isContainsBox.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {
                isAllowNullCheckBox.isChecked = false
                isBlankCheckBox.isChecked = false
                isContainsBox.isChecked = true

                selectedTypeTextLayout.doVisible()

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties
                val parentData: Properties = markDependentData
                val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                btnData.containsValue = "contains"
                markDependentData.otherInfo = btnData
                updateFieldsDataObject(
                    parentData,
                    "Mark it as Dependent Field"
                )
            }
        }

        editTextSelectedTypeTex.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int,
            ) {

                if (s!!.isNotEmpty()) {
                    val markDependentData: Properties =
                        getFieldsTitlesDataForOtherInfo(
                            fieldsData.properties,
                            "Mark it as Dependent Field"
                        ) as Properties
                    val parentData: Properties = markDependentData
                    val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                    btnData.selectNameOfParentFieldValue = s.toString()
                    markDependentData.otherInfo = btnData
                    updateFieldsDataObject(
                        parentData,
                        "Mark it as Dependent Field"
                    )
                } else {
                    val markDependentData: Properties =
                        getFieldsTitlesDataForOtherInfo(
                            fieldsData.properties,
                            "Mark it as Dependent Field"
                        ) as Properties
                    val parentData: Properties = markDependentData
                    val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                    btnData.selectNameOfParentFieldValue = s.toString()
                    markDependentData.otherInfo = btnData
                    updateFieldsDataObject(
                        parentData,
                        "Mark it as Dependent Field"
                    )
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })
        radioGroup.setOnCheckedChangeListener { _, optionId ->
            run {
                when (optionId) {
                    R.id.allowOnlyOneRadioBtn -> {
                        multicheck = false
                    }
                    R.id.allowMultipleRadioBtn -> {
                        multicheck = true
                    }
                }
            }
        }


        markDependentFieldCheckBox.setOnCheckedChangeListener { _, isChecked ->

            if (isChecked) {
                if (editTextPersonEmail!!.getString()
                        .isNotEmpty() && editTextPersonEmail!!.getString().length > 1
                ) {
                    selectParentFieldTvLayout.doVisible()
                } else if (editTextNameWithoutBg!!.getString()
                        .isNotEmpty() && editTextNameWithoutBg!!.getString().length > 1
                ) {
                    selectParentFieldTvLayout.doVisible()
                } else {
                    markDependentFieldCheckBox.isChecked = false
                    showAlert(getString(R.string.please_fill_name_of_the_field))
                }
                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties
                val parentData: Properties = markDependentData
                parentData.value = isChecked
//                val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
//                btnData.radioButtonGroupMandatoryValue = isChecked
//                updateRadioBtnOrCheckBox.otherInfo = btnData
                updateFieldsDataObject(
                    parentData,
                    "Mark it as Dependent Field"
                )

            } else {
                selectParentFieldTvLayout.doGone()
                selectedTypeTextLayout.doGone()
                allowBlankContainsLayout.doGone()
                selectTypeCheckOrRadioFieldLayout.doGone()
                isContainsBox.isChecked = false
                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties
                val parentData: Properties = markDependentData

                parentData.value = isChecked
//                val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
//                btnData.radioButtonGroupMandatoryValue = isChecked
//                updateRadioBtnOrCheckBox.otherInfo = btnData
                updateFieldsDataObject(
                    parentData,
                    "Mark it as Dependent Field"
                )
            }
        }

        selectTypeCheckOrRadioField.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {

                val markDependentData: Properties =
                    getFieldsTitlesDataForOtherInfo(
                        fieldsData.properties,
                        "Mark it as Dependent Field"
                    ) as Properties
                val parentData: Properties = markDependentData
                val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField

                btnData.selectNameOfParentFieldValue = parent.getItemAtPosition(position).toString()
                if (parent.getItemAtPosition(position).toString() == "Checked") {
                    btnData.containsValue = "true"
                } else {
                    btnData.containsValue = "false"
                }

                markDependentData.otherInfo = btnData

                updateFieldsDataObject(
                    parentData,
                    "Mark it as Dependent Field"
                )
                //showToast(parent.getItemAtPosition(position).toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }
        val checkUncheckArray = getCheckUncheckArray()
        val adapterSelectTypeCheckOrRadio = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item, checkUncheckArray
        )
        selectTypeCheckOrRadioField.adapter = adapterSelectTypeCheckOrRadio
        selectParentFieldTv.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {

            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {
                if (parent.getItemAtPosition(position)
                        .toString().contains("CheckBox") || parent.getItemAtPosition(position)
                        .toString().contains("Radio")
                ) {
                    selectTypeCheckOrRadioFieldLayout.doVisible()
                    selectedTypeTextLayout.doGone()
                    allowBlankContainsLayout.doGone()
                    isContainsBox.isChecked = false


                    val markDependentData: Properties =
                        getFieldsTitlesDataForOtherInfo(
                            fieldsData.properties,
                            "Mark it as Dependent Field"
                        ) as Properties
                    val parentData: Properties = markDependentData

                    val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                    btnData.selectNameOfParentField = parent.getItemAtPosition(position).toString()
                    btnData.selectNameOfParentFieldValue =
                        parent.getItemAtPosition(position).toString()
                    markDependentData.otherInfo = btnData
                    updateFieldsDataObject(
                        parentData,
                        "Mark it as Dependent Field"
                    )

                } else if (parent.getItemAtPosition(position).toString() == "No Parent Selected") {
                    selectedTypeTextLayout.doGone()
                    allowBlankContainsLayout.doGone()
                    selectTypeCheckOrRadioFieldLayout.doGone()
                    isContainsBox.isChecked = false

                    val markDependentData: Properties =
                        getFieldsTitlesDataForOtherInfo(
                            fieldsData.properties,
                            "Mark it as Dependent Field"
                        ) as Properties
                    val parentData: Properties = markDependentData
                    val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                    btnData.selectNameOfParentFieldValue =
                        parent.getItemAtPosition(position).toString()
                    markDependentData.otherInfo = btnData
                    updateFieldsDataObject(
                        parentData,
                        "Mark it as Dependent Field"
                    )
                } else {
                    selectedTypeTextLayout.doVisible()
                    allowBlankContainsLayout.doVisible()
                    selectTypeCheckOrRadioFieldLayout.doGone()
                    isContainsBox.isChecked = true
                    val markDependentData: Properties =
                        getFieldsTitlesDataForOtherInfo(
                            fieldsData.properties,
                            "Mark it as Dependent Field"
                        ) as Properties
                    val parentData: Properties = markDependentData
                    val btnData: MarkDependentField = parentData.otherInfo as MarkDependentField
                    btnData.selectNameOfParentField = parent.getItemAtPosition(position).toString()
                    markDependentData.otherInfo = btnData
                    updateFieldsDataObject(
                        parentData,
                        "Mark it as Dependent Field"
                    )
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }


        }
        uploadImageLayout.setOnClickListener {
            showChooseImage()
        }


        val layoutParams = contentView.layoutParams
        layoutParams.width = requireContext().resources.displayMetrics.widthPixels
        contentView.layoutParams = layoutParams
        bottomFieldPropertyDialog!!.window!!.setGravity(Gravity.BOTTOM)
        bottomFieldPropertyDialog!!.setCanceledOnTouchOutside(true)
        bottomFieldPropertyDialog!!.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
        bottomFieldPropertyDialog!!.show()
    }

    private fun updatefontSizeForSecureField(
        fontSize: String,
        selectedFontTvSecond: Spinner,
    ) {
        val fontArray = getFontArray()
        val adapterFont = ArrayAdapter(requireContext(), R.layout.spinner_item, fontArray)
        selectedFontTvSecond.adapter = adapterFont
        val fontSpinnerPosition = adapterFont.getPosition(fontSize)
        selectedFontTvSecond.setSelection(fontSpinnerPosition)
    }

    private fun validateCharcterLimit(
        editTextDefaultValue: EditText,
        fieldsData: SaveFieldsDataModel,
    ) {
        val validationType = getFieldsTitlesData(
            fieldsData.properties,
            "Validation"
        ) as String

        val characterLimit = getFieldsTitlesData(
            fieldsData.properties,
            "Character Limit"
        ) as String

        editTextDefaultValue.filters = arrayOf<InputFilter>()


        when (validationType) {
            "None" -> {
                editTextDefaultValue.filters =
                    arrayOf(getEditTextFilter("^[a-zA-Z0-9!@#\$&()\\\\-`.+,/\\\" ]*\$"))
            }
            "Letters" -> {
                editTextDefaultValue.filters = arrayOf(getEditTextFilter("^[a-zA-Z ]+\$"))

            }
            "Numbers" -> {
                editTextDefaultValue.filters = arrayOf(getEditTextFilter("^(0|[1-9][0-9]*)\$"))
            }
        }
        if (characterLimit.getString().isNotEmpty()) {

            editTextDefaultValue.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(
                characterLimit.getString().toInt()))
        }
    }

    private fun validateCharcterLimitForSecureFiled(
        editTextDefaultValue: EditText,
        fieldsData: SaveFieldsDataModel,
    ) {
        val validationType = getFieldsTitlesData(
            fieldsData.properties,
            "Validation"
        ) as String

        val characterLimit = getFieldsTitlesData(
            fieldsData.properties,
            "Character Limit"
        ) as String

        editTextDefaultValue.filters = arrayOf<InputFilter>()


        when (validationType) {
            "None" -> {
                editTextDefaultValue.filters =
                    arrayOf(getEditTextFilter("^[a-zA-Z0-9!@#\$&()\\\\-`.+,/\\\"]*\$"))
            }
            "Letters" -> {
                editTextDefaultValue.filters = arrayOf(getEditTextFilter("^[a-zA-Z ]+\$"))

            }
            "Numbers" -> {
                editTextDefaultValue.filters = arrayOf(getEditTextFilter("^(0|[1-9][0-9]*)\$"))
            }
        }
        if (characterLimit.getString().isNotEmpty()) {

            editTextDefaultValue.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(
                characterLimit.getString().toInt()))
        }
    }

    private fun updatePartyIndicator(
        fontColorLayout: LinearLayout,
        alignmentSizeLayout: LinearLayout,
        nameWithoutBgLayout: ConstraintLayout,
        defaultValueLayout: ConstraintLayout,
        commonAddedFieldList: ArrayList<SaveFieldsDataModel>,
        dropDownLayout: LinearLayout,
        fontSizeLayout: LinearLayout,
        imageHeightLayout: ConstraintLayout,
        updateFieldsData: SaveFieldsDataModel,
    ) {
        val propertyArray = this.updateFieldsData!!.properties as ArrayList<Properties>
        val partyIndex = getIndexTitle(propertyArray, "Party Responsible")

        val partyDetails: Properties = propertyArray[partyIndex]
        val view: MyCustomCanvas = this.updateFieldsData!!.fieldView as MyCustomCanvas


        if (partyDetails.value == "No Party Selected") {
            view.color = "#E6E6E6"
            view.showArrow = true

        } else {
            view.color = getFieldPartyColor(partyDetails.otherInfo as Int)
        }


        view.userName = getPartyIndicatorName(partyDetails.value as String)

        if (fontColorLayout.isVisible) {
            val fontColor = getFieldsTitlesData(
                this.updateFieldsData!!.properties,
                "Font Color"
            ) as String


            view.colorMainText = getColorFromColorName(fontColor)

        }
        if (alignmentSizeLayout.isVisible) {
            val fontData: Properties = getFieldsTitlesDataForOtherInfo(
                this.updateFieldsData!!.properties,
                "Text Alignment (optional)"
            ) as Properties
            val fontSizeData: TextAlignmentAndSize = fontData.otherInfo as TextAlignmentAndSize

            val spSize = requireContext().fontSize(fontSizeData.fontSizeValue.toFloat())

            view.mainTextAlignString = fontData.value as String
            view.mainTextSize = spSize

        }
        if (fontSizeLayout.isVisible) {
            val fontdata = getFieldsTitlesData(
                this.updateFieldsData!!.properties,
                "Font Size"
            ) as String
            val spSize = requireContext().fontSize(fontdata.toFloat())

            view.mainTextSize = spSize

        }
        if (imageHeightLayout.isVisible) {

            if (sourceValue != null && sourceValue.isNotEmpty()) {
                //imageData.otherInfo = sourceValue
                val base64String = getBase64ImageString(chooseImageFilePath)
                val decodedString = Base64.decode(base64String, Base64.DEFAULT)
                val decodedByte =
                    BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                view.imageBitMap = compressImage(decodedByte, 400)
            }
        }
        if (nameWithoutBgLayout.isVisible) {
            var nameOptionalValue = ""
            if (updateFieldsData.fieldTitle == "Secured Field" ||
                updateFieldsData.fieldTitle == "Hyperlink Field"

            ) {
                nameOptionalValue = getFieldsTitlesData(
                    this.updateFieldsData!!.properties,
                    "Name (Recommended)"
                ) as String

            } else {
                nameOptionalValue = getFieldsTitlesData(
                    this.updateFieldsData!!.properties,
                    "Name (optional)"
                ) as String
            }

            if (defaultValueLayout.isVisible) {
                val defaultValue = getFieldsTitlesData(
                    this.updateFieldsData!!.properties,
                    "Default Value (optional)"
                ) as String
                if (defaultValue.isNotEmpty()) {
                    view.mainTextValue = defaultValue
                } else {
                    view.mainTextValue = nameOptionalValue
                }
            } else {
                view.mainTextValue = nameOptionalValue
            }
        }

        if (dropDownLayout.isVisible) {
            val nameOptionalValue = getFieldsTitlesData(
                this.updateFieldsData!!.properties,
                "Name (optional)"
            ) as String

            view.mainTextValue = "${"--"}${nameOptionalValue}${"--"}"
        }

        GlobalScope.launch {
            Dispatchers.Main
            view.invalidate()
        }

    }

    private fun getPartyIndicatorName(selectedPartyName: String): String {
        val indicatorName: String
        val parts: Array<String> = selectedPartyName.split(" ").toTypedArray()
        indicatorName = if (selectedPartyName.contains(" ")) {
            val first = parts[0].substring(0, 1)

            if (parts[1].length > 1) {
                val second = parts[1].substring(0, 1)
                "$first$second".uppercase()
            } else {
                val secondFirst = parts[0].substring(0, 1)
                secondFirst.uppercase()
            }

        } else if (selectedPartyName.contains("PN")) {
            val first = selectedPartyName
            first.uppercase()
        } else {
            val first = parts[0].substring(0, 1)
            first.uppercase()
        }

        return indicatorName
    }

    private fun updateSelectedPartyForTheField(selectedPartyName: Any) {

        activity!!.runOnUiThread {
            val adapter = ArrayAdapter(
                requireContext(),
                R.layout.spinner_item, partyNameList
            )
            choosePartyTv.adapter = adapter
            choosePartyTv.setSelection(selectedPartyName as Int + 1)
        }
    }

    private fun updateDateFormatForTheField(dateFormat: String) {
        val dateFormatArray = getDateFormatArray()
        val adapterDateFormat = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item, dateFormatArray
        )
        dateFormatTv.adapter = adapterDateFormat
        val dateFormatSpinnerPosition = adapterDateFormat.getPosition(dateFormat)
        dateFormatTv.setSelection(dateFormatSpinnerPosition)
    }

    private fun updateFontColorForTheField(fontColor: String, selectedColorCard: CardView) {
        val colorArray = getColorArray()
        val adapterColor = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item, colorArray
        )
        selectColorTv.adapter = adapterColor
        val dateFormatSpinnerPosition = adapterColor.getPosition(fontColor)
        selectColorTv.setSelection(dateFormatSpinnerPosition)

        val selectedColor =
            getColorFromColorName(fontColor)
        selectedColorCard.setCardBackgroundColor(Color.parseColor(selectedColor))

    }

    private fun updateTypeNumbersArrayForTheField(numberType: String) {
        val typeNumbersArray = getTypeNumberArray()
        val adapterNumberValidation = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item, typeNumbersArray
        )
        numberFormatTv.adapter = adapterNumberValidation
        val dateFormatSpinnerPosition = adapterNumberValidation.getPosition(numberType)
        numberFormatTv.setSelection(dateFormatSpinnerPosition)
    }

    private fun getIndexTitle(properties: ArrayList<Properties>, title: String?): Int {
        val item = properties.find { it.title == title }
        return properties.indexOf(item)
    }

    private fun getIndexProperty(properties: ArrayList<Any>, title: String?): Properties {
        val dataInfoList: ArrayList<Properties> = properties as ArrayList<Properties>
        val index = getIndexTitle(dataInfoList, title)
        return properties[index]
    }

    private fun updateFieldsDataObject(
        partyResponsibleProperty: Properties,
        title: String,
    ) {
        val arrUpdateFildData: ArrayList<Properties> =
            updateFieldsData!!.properties as ArrayList<Properties>
        val localIndex = getIndexTitle(arrUpdateFildData, title)
        arrUpdateFildData[localIndex] = partyResponsibleProperty
        updateFieldsData!!.properties =
            arrUpdateFildData as ArrayList<Any> /* = java.util.ArrayList<kotlin.Any> */
        Log.e("", "")
    }

    private fun setMarkDependentData(
        markDependentData: Properties,
        markDependentFieldCheckBox: CheckBox,
        selectParentFieldTvLayout: ConstraintLayout,
        selectParentFieldTv: Spinner,
        allowBlankContainsLayout: LinearLayout,
        isBlankCheckBox: CheckBox,
        isAllowNullCheckBox: CheckBox,
        isContainsBox: CheckBox,
        selectTypeCheckOrRadioFieldLayout: ConstraintLayout,
        selectTypeCheckOrRadioField: Spinner,
        selectedTypeTextLayout: ConstraintLayout,
        editTextSelectedTypeTex: EditText,
    ) {
        activity!!.runOnUiThread {
            val adapterDependentType = ArrayAdapter(
                requireContext(),
                R.layout.spinner_item, dependentTypeArray
            )
            selectParentFieldTv.adapter = adapterDependentType
            val checkUncheckArray = getCheckUncheckArray()
            markDependentFieldCheckBox.isChecked = markDependentData.value as Boolean

            val markDependentDataInfo: MarkDependentField =
                markDependentData.otherInfo as MarkDependentField

            if (markDependentData.value as Boolean) {
                selectParentFieldTvLayout.doVisible()

                if (markDependentDataInfo.selectNameOfParentFieldValue.contains("Checked") ||
                    markDependentDataInfo.selectNameOfParentFieldValue.contains(
                        "Unchecked"
                    )
                ) {
                    selectTypeCheckOrRadioFieldLayout.doVisible()
                    val adapterSelectTypeCheckOrRadio = ArrayAdapter(
                        requireContext(),
                        R.layout.spinner_item, checkUncheckArray
                    )
                    selectTypeCheckOrRadioField.adapter = adapterSelectTypeCheckOrRadio

                    val itemParentCompareValue = markDependentDataInfo.selectNameOfParentField
                    val itemParentPosition =
                        adapterDependentType.getPosition(itemParentCompareValue)
                    selectParentFieldTv.setSelection(itemParentPosition)


                    val itemCompareValue = markDependentDataInfo.selectNameOfParentFieldValue
                    val itemPosition = adapterSelectTypeCheckOrRadio.getPosition(itemCompareValue)
                    selectTypeCheckOrRadioField.setSelection(itemPosition)

                    selectedTypeTextLayout.doGone()
                    allowBlankContainsLayout.doGone()

                } else if (markDependentDataInfo.containsValue == "contains"
                    || markDependentDataInfo.containsValue == "allownull"
                    || markDependentDataInfo.containsValue == "isblank"
                ) {
                    val itemCompareValue = markDependentDataInfo.selectNameOfParentField
                    val itemPosition = adapterDependentType.getPosition(itemCompareValue)
                    selectParentFieldTv.setSelection(itemPosition)
                    editTextSelectedTypeTex.setText(markDependentDataInfo.selectNameOfParentFieldValue)
                    selectedTypeTextLayout.doGone()
                    allowBlankContainsLayout.doVisible()
                    selectTypeCheckOrRadioFieldLayout.doGone()
                    isContainsBox.isChecked = false
                    isAllowNullCheckBox.isChecked = false
                    isBlankCheckBox.isChecked = false
                    if (markDependentDataInfo.containsValue == "contains") {
                        selectedTypeTextLayout.doVisible()
                        editTextSelectedTypeTex.setText(markDependentDataInfo.selectNameOfParentFieldValue)
                        isContainsBox.isChecked = true
                    }
                    if (markDependentDataInfo.containsValue == "isblank") {
                        selectedTypeTextLayout.doGone()
                        isBlankCheckBox.isChecked = true
                    }
                    if (markDependentDataInfo.containsValue == "allownull") {
                        selectedTypeTextLayout.doGone()
                        isAllowNullCheckBox.isChecked = true
                    }

                } else {
                    selectedTypeTextLayout.doGone()
                    allowBlankContainsLayout.doGone()
                    selectTypeCheckOrRadioFieldLayout.doGone()

                }


            }
        }

    }

    private fun setTextAlignment(
        textLeftAlignBtn: ImageView,
        textRightAlignBtn: ImageView,
        textCenterAlignBtn: ImageView,
        fontData: Properties,
        selectedFontTv: Spinner,
    ) {
        textLeftAlignBtn.setImageResource(R.drawable.ic_text_left)
        textCenterAlignBtn.setImageResource(R.drawable.ic_text_center)
        textRightAlignBtn.setImageResource(R.drawable.ic_text_right)
        when (fontData.value) {

            "left" -> {
                textLeftAlignBtn.setImageResource(R.drawable.ic_selected_left_align)
            }
            "center" -> {
                textCenterAlignBtn.setImageResource(R.drawable.ic_selected_centre_align)
            }
            else -> {
                textRightAlignBtn.setImageResource(R.drawable.ic_selected_right_align)
            }
        }

        val fontSizeData: TextAlignmentAndSize = fontData.otherInfo as TextAlignmentAndSize
        val fontArray = getFontArray()
        val adapterFont = ArrayAdapter(requireContext(), R.layout.spinner_item, fontArray)
        selectedFontTv.adapter = adapterFont
        val fontCompareValue = fontSizeData.fontSizeValue
        val fontSpinnerPosition = adapterFont.getPosition(fontCompareValue)
        selectedFontTv.setSelection(fontSpinnerPosition)

        textLeftAlignBtn.setOnClickListener {

            changeClickImage(
                textLeftAlignBtn,
                textRightAlignBtn,
                textCenterAlignBtn,
                "left",
                fontData
            )

        }
        textRightAlignBtn.setOnClickListener {

            changeClickImage(
                textLeftAlignBtn,
                textRightAlignBtn,
                textCenterAlignBtn,
                "right",
                fontData
            )
        }
        textCenterAlignBtn.setOnClickListener {
            changeClickImage(
                textLeftAlignBtn,
                textRightAlignBtn,
                textCenterAlignBtn,
                "center",
                fontData
            )
        }
    }

    private fun changeClickImage(
        textLeftAlignBtn: ImageView,
        textRightAlignBtn: ImageView,
        textCenterAlignBtn: ImageView,
        alignmentType: String,
        fontData: Properties,
    ) {
        textLeftAlignBtn.setImageResource(R.drawable.ic_text_left)
        textCenterAlignBtn.setImageResource(R.drawable.ic_text_center)
        textRightAlignBtn.setImageResource(R.drawable.ic_text_right)

        when (alignmentType) {

            "left" -> {

                textLeftAlignBtn.setImageResource(R.drawable.ic_selected_left_align)
            }
            "center" -> {

                textCenterAlignBtn.setImageResource(R.drawable.ic_selected_centre_align)
            }
            else -> {

                textRightAlignBtn.setImageResource(R.drawable.ic_selected_right_align)
            }
        }
        val updateAlignmentAndFont: Properties = fontData
        updateAlignmentAndFont.value = alignmentType
        updateFieldsDataObject(
            updateAlignmentAndFont,
            "Text Alignment (optional)"
        )


    }

    override fun onDeleteButtonClicked(adapterPosition: Int) {
        if (addedDropDownValueList.size > 0) {
            addedDropDownValueList.removeAt(adapterPosition)
            addedDropDownAdapter.notifyDataSetChanged()
        }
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
            if (message.contains(getString(R.string.access_token_revoked_error))) {
                preferenceManager.setFromTemplate("")
                preferenceManager.setUrl("")
                preferenceManager.setDocumentType("")
                preferenceManager.setFromHomePage("")
                preferenceManager.setTemplateId(0)
                preferenceManager.setSettingType("")
                preferenceManager.setInPersonSignning(false)
                preferenceManager.setEnforceSigningSequence(false)
                preferenceManager.setEmailGroupAdded(false)
                preferenceManager.setDocumentFromMyDownload("")
                preferenceManager.setAllowOnePersonToSign(false)
                //preferenceManager.setLoggedIn(false)
                preferenceManager.setFromSettingPage(false)
                val intent = Intent(requireContext(), AuthorizationActivity::class.java)
                startActivity(intent)
                activity!!.finishAffinity()

            } else if (message.contains("Envelope of document(s) successfully created")) {

                preferenceManager.setFromTemplate("")
                preferenceManager.setUrl("")
                preferenceManager.setDocumentType("")
                preferenceManager.setTemplateId(0)
                preferenceManager.setSettingType("")
                preferenceManager.setDocumentFromMyDownload("")
                preferenceManager.setFromSettingPage(false)
                val intent = Intent(requireContext(), DashboardActivity::class.java)
                startActivity(intent)
                activity!!.finishAffinity()
            }
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    private fun showAlertInformation(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.information_alert_dialogl, null)
        val okButton = view.findViewById<TextView>(R.id.okButton)
        val cancelBtn = view.findViewById<TextView>(R.id.cancelBtn)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        okButton.setOnClickListener {

            val intent = Intent(requireContext(), DashboardActivity::class.java)
            startActivity(intent)
            activity!!.finishAffinity()

            builder.dismiss()
        }
        cancelBtn.setOnClickListener {

            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    private fun showChooseImage() {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.choose_image_file, null)
        chooseImageLayout = view.findViewById(R.id.chooseImageLayout)
        chooseBtnLayout = view.findViewById(R.id.chooseBtnLayout)
        fileNameLayout = view.findViewById(R.id.chooseBtnLayout)
        val uploadImageLayout = view.findViewById<RelativeLayout>(R.id.uploadImageLayout)
        imageFileNameTv = view.findViewById(R.id.fileNameTv)
        val uploadImageBtn = view.findViewById<TextView>(R.id.uploadImageBtn)
        clearImage = view.findViewById(R.id.clearImage)

        uploadImageLayout.setOnClickListener {
            isImageFile = false

            if (chooseImageFilePath != null && chooseImageFilePath.isNotEmpty()) {
                activity!!.runOnUiThread {
                    val file = File(chooseImageFilePath)
                    val bitmap = imageToBitmap(file)
                    val compressBitmap = compressImage(bitmap!!, 400)
                    sourceValue = convertBitmapBase64String(compressBitmap!!)
                    val imageData: Properties = getFieldsTitlesDataForOtherInfo(
                        updateFieldsData!!.properties,
                        "Image Height (px)"
                    ) as Properties

                    imageData.otherInfo = convertBitmapBase64String(compressBitmap)
                    Log.e("", "")

                }
            }
            builder.dismiss()
        }

        clearImage!!.setOnClickListener {
            imageFileNameTv!!.text = resources.getString(R.string.no_file_chosen)
            chooseImageLayout!!.doVisible()
            clearImage!!.doGone()
        }

        chooseImageLayout!!.setOnClickListener {
            isImageFile = true
            chooseImageFilePath = ""
            showCameraGalleryDialog(object : CameraResultCallback {
                override fun cameraFilePath(path: String) {
                    chooseImageFilePath = path
                    val file = File(path)
                    val strFileName = file.name
                    imageNameValue = strFileName
                    imageFileNameTv!!.text = strFileName
                    chooseImageLayout!!.doGone()
                    clearImage!!.doVisible()
                }
            })
        }

        builder.setView(view)
        builder.setCanceledOnTouchOutside(true)
        builder.show()
    }

    override fun onChangeLoadedDocumentItemClicked(filePath: String?, adapterPosition: Int) {
        documentNumber = 0
        binding.documentNameTv.text = getFileName(filePath!!)
        changeFolderPw!!.dismiss()
        file = File(filePath)
        documentNumber = adapterPosition + 1
        var finalList: ArrayList<PdfEditingItem>
        fileName = getFileName(filePath)
        Observable.fromCallable {
            pdfToBitmap(file!!)
        }
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe { list: ArrayList<PdfEditingItem> ->
                finalList = list
                if (cacheAddedDocList.contains(fileName)) {

                    finalList = cacheAddedDocList[fileName]!!

                    showPdfForEditingAdapter.setList(finalList, fileName!!)
                    showPdfForEditingAdapter.notifyDataSetChanged()

                } else {
                    showPdfForEditingAdapter.setList(finalList, fileName!!)
                    showPdfForEditingAdapter.notifyDataSetChanged()
                }

//                binding.pdfPageRecyclerview!!.layoutManager = linearLayoutManager
//                binding.pdfPageRecyclerview!!.adapter = showPdfForEditingAdapter
            }
    }

    fun removeAddedField(tag: String?) {
        commonAddedFieldList.removeAt(tag!!.toInt())
        commonAddedFieldList.forEachIndexed { index, element ->
            val updateFieldData: SaveFieldsDataModel = element
            updateFieldData.index = index
            val fieldView: MyCustomCanvas = updateFieldData.fieldView as MyCustomCanvas
            fieldView.tag = index
            updateFieldData.fieldView = fieldView
            commonAddedFieldList.set(index, updateFieldData)
        }
    }

    // 1
    private val maskDragListener = View.OnDragListener { _, dragEvent ->

        when (dragEvent.action) {
            DragEvent.ACTION_DRAG_ENTERED -> {}
            DragEvent.ACTION_DRAG_EXITED -> {}
            DragEvent.ACTION_DRAG_ENDED -> {}
            DragEvent.ACTION_DROP -> {
                var visibleItemposition = 0
                var totalheight = 0f
                for (heightWidthModel in heightWidthList) {
                    if (heightWidthModel.compressHeight != null) {
                        totalheight += heightWidthModel.compressHeight!!
                        Log.e("TotalHeight", "$totalheight")
                        Log.e("ItemHeight", "${heightWidthModel.compressHeight!!}")
                        if (totalheight > overallYScroll + 300) {
                            break
                        } else {
                            visibleItemposition++
                        }
                    }
                }
                val state = dragEvent.localState as DragData

                showPdfForEditingAdapter.setOnBottomFieldAdapterMethod(
                    state.selectedTitle,
                    state.bgColor,
                    visibleItemposition,
                    180,
                    120
                )
            }
            else -> {}
        }
        return@OnDragListener true
    }


    fun addDefaultFields(
        selectedTitle: String,
        rectf: RectF,
        canvasList: MyCustomCanvas,
        position: Int,
        size: Int,
    ) {
        when (selectedTitle) {
            "Signature Field" -> {
                val addedFiledData =
                    saveSignatureData(selectedTitle, rectf, canvasList, position, size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Initials Field" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Signer Name Field" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Date Signed" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Signer Email" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Text Field" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Text Box" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Date Field" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Checkbox Field" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Radio Button" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Dropdown Field" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Attachment Field" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Secured Field" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Image Field" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }

            "Hyperlink Field" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }
            "Accept Button" -> {

                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }
            "Decline Button" -> {
                val addedFiledData = saveSignatureData(selectedTitle,
                    rectf,
                    canvasList,
                    position,
                    size)
                commonAddedFieldList.add(addedFiledData)
            }
        }


        (commonAddedFieldList.size.toString())
        (canvasAddedData.size.toString())
        Log.e("", "")
    }

    private fun commonProperties(selectedTitle: String): ArrayList<Any> {
        val propertiesList: ArrayList<Any> = ArrayList()

        val descriptionValueData = Properties("Description (optional)", "", "")
        propertiesList.add(descriptionValueData)

        if (selectedTitle == "Date Signed") {
            val dateFormatValueData = Properties("Date Format", "MM DD YY", "")
            propertiesList.add(dateFormatValueData)
        }
        if (selectedTitle == "Date Field") {
            val dateFormatValueData = Properties("Date Format", "MM DD YY", "")
            propertiesList.add(dateFormatValueData)
        }

        val textAlignmentAndSize = TextAlignmentAndSize(
            "Font Size", "10"
        )

        val textAlignmentValueData =
            Properties("Text Alignment (optional)", "left", textAlignmentAndSize)
        propertiesList.add(textAlignmentValueData)

        val chekBoxData = Properties("Value Mandatory", false, "")
        propertiesList.add(chekBoxData)

        if (selectedTitle == "Date Field") {
            val viewOnlyValueData = Properties("View Only", false, "")
            propertiesList.add(viewOnlyValueData)
        }

        if (selectedTitle == "Text Field") {
            val includeFileNameValueData = Properties("Include in File Name", false, "")
            propertiesList.add(includeFileNameValueData)
            val viewOnlyValueData = Properties("View Only", false, "")
            propertiesList.add(viewOnlyValueData)
            val characterLimitValueData = Properties("Character Limit", "", "")
            propertiesList.add(characterLimitValueData)
            val validationValueData = Properties("Validation", "None", "")
            propertiesList.add(validationValueData)
        }
        if (selectedTitle == "Text Box") {
            val viewOnlyValueData = Properties("View Only", false, "")
            propertiesList.add(viewOnlyValueData)
            val characterLimitValueData = Properties("Character Limit", "", "")
            propertiesList.add(characterLimitValueData)
            val validationValueData = Properties("Validation", "None", "")
            propertiesList.add(validationValueData)
        }

        val fontColorData = Properties("Font Color", "Black", "")
        propertiesList.add(fontColorData)


        return propertiesList
    }


    private fun createFinalPartyList() {

        if (selectedSignerList.size > 0) {
            for (party in selectedSignerList) {

                var name: String
                var firstName: String
                var lastName: String
                if (party.name!!.contains("PN")) {
                    val partyAndRoleModel = PartyAndRoleModel(
                        party.sequence,
                        party.sequence,
                        ""
                    )
                    arrayOfDifferentObject.add(partyAndRoleModel)
                } else {
                    name = party.name!!
                    if (!name.contains(" ")) {
                        firstName = name
                        lastName = ""
                    } else {

                        firstName = name.substring(0, name.indexOf(" "))
                        lastName = name.substring(name.indexOf(" ")).trim()
                    }
                    val finalAddPartyModel = FinalAddPartyModel(
                        if (name.contains("PN")) "" else firstName,
                        if (party.permission.equals("")) "FILL_FIELDS_AND_SIGN" else getPermissionLevel(
                            party.permission!!
                        ),
                        if (party.typeOfAuthentication.equals("")) "NO" else getAuthenticationLevel(
                            party.typeOfAuthentication!!
                        ),
                        if (name.contains("PN")) "" else party.dialingCode,
                        if (name.contains("PN")) false else party.isNameUpdate,
                        if (name.contains("PN")) "" else party.emailId,
                        if (name.contains("PN")) "" else party.mobileNumber,
                        party.sequence,
                        party.partyId,
                        party.sequence,
                        if (name.contains("PN")) "" else lastName,
                        if (name.contains("PN")) "" else "",
                        if (preferenceManager.isInPersonSignning()) party.inPersonSignerEmail else ""

                    )
                    arrayOfDifferentObject.add(finalAddPartyModel)
                    if (!finalAddedParty.contains(finalAddPartyModel))
                        finalAddedParty.add(finalAddPartyModel)
                    //arrayOfDifferentObject.add(finalAddPartyModel)
                }
            }
            // showToast(finalAddedParty.toString())
        }
        if (selectedDocList.size > 0) {
            finalFilePathList.clear()
            for (item in selectedDocList)
                finalFilePathList.add(item.filePath!!)
        }
    }


    private fun stripExtension(s: String?): String? {
        return if (s != null && s.lastIndexOf(".") > 0) s.substring(0, s.lastIndexOf(".")) else s
    }

    private fun showAlertSecond(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog_send_documents, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        val alertTitle = view.findViewById<TextView>(R.id.alertTitle)
        alertTitle.text = getString(R.string.socument_has_been_send)
        val imageView = view.findViewById<ImageView>(R.id.imageView)
        messageTv.doInvisible()
        imageView.setBackgroundResource(R.drawable.ic_tick_in_circle)
        alertTitle.text = message
        builder.setView(view)
        button.doGone()
        button.setOnClickListener {
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()

        val timer = Timer()
        timer.schedule(object : TimerTask() {
            override fun run() {
                builder.dismiss()
                timer.cancel()
            }
        }, 1000)
    }

    private fun getEditTextFilter(inputRegex: String): InputFilter {
        return object : InputFilter {
            override fun filter(
                source: CharSequence,
                start: Int,
                end: Int,
                dest: Spanned?,
                dstart: Int,
                dend: Int,
            ): CharSequence? {
                var keepOriginal = true
                val sb = StringBuilder(end - start)
                for (i in start until end) {
                    val c = source[i]
                    if (isCharAllowed(c)) // put your condition here
                        sb.append(c) else keepOriginal = false
                }
                return if (keepOriginal) null else {
                    if (source is Spanned) {
                        val sp = SpannableString(sb)
                        TextUtils.copySpansFrom(source, start, sb.length, null, sp, 0)
                        sp
                    } else {
                        sb
                    }
                }
            }

            private fun isCharAllowed(c: Char): Boolean {
                val ps: Pattern = Pattern.compile(inputRegex)
                val ms: Matcher = ps.matcher(c.toString())
                return ms.matches()
            }
        }
    }

    private fun saveSignatureData(
        selectedTitle: String,
        rectf: RectF,
        canvasList: MyCustomCanvas,
        position: Int,
        size: Int,
    ): SaveFieldsDataModel {
        val propertiesList: ArrayList<Any> = ArrayList()

        when (selectedTitle) {
            "Signature Field", "Initials Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val chekBoxData = Properties("Value Mandatory", true, "")
                propertiesList.add(chekBoxData)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Signer Name Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData =
                    Properties("Name (optional)", "Signer Name", "")
                propertiesList.add(fieldNameData)
                val defaultValueData = Properties("Default Value (optional)", "", "")
                propertiesList.add(defaultValueData)

                val viewOnlyValueData = Properties("View Only", true, "")
                propertiesList.add(viewOnlyValueData)

                val properties = commonProperties(selectedTitle)


                propertiesList.addAll(properties)


                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)

            }
            "Date Signed" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData =
                    Properties("Name (optional)", "Date Signed", "")
                propertiesList.add(fieldNameData)
                val defaultValueData = Properties("Default Value (optional)", "", "")
                propertiesList.add(defaultValueData)

                val viewOnlyValueData = Properties("View Only", true, "")
                propertiesList.add(viewOnlyValueData)
                val properties = commonProperties(selectedTitle)
                propertiesList.addAll(properties)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Signer Email" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData =
                    Properties("Name (optional)", "Signer Email", "")
                propertiesList.add(fieldNameData)
                val defaultValueData = Properties("Default Value (optional)", "", "")
                propertiesList.add(defaultValueData)

                val viewOnlyValueData = Properties("View Only", true, "")
                propertiesList.add(viewOnlyValueData)
                val properties = commonProperties(selectedTitle)
                propertiesList.addAll(properties)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Text Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (optional)", "", "")
                propertiesList.add(fieldNameData)
                val defaultValueData = Properties("Default Value (optional)", "", "")
                propertiesList.add(defaultValueData)

                val properties = commonProperties(selectedTitle)
                propertiesList.addAll(properties)

                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)

                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Text Box" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (optional)", "", "")
                propertiesList.add(fieldNameData)
                val defaultValueData = Properties("Default Value (optional)", "", "")
                propertiesList.add(defaultValueData)
                val properties = commonProperties(selectedTitle)
                propertiesList.addAll(properties)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Date Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (optional)", "", "")
                propertiesList.add(fieldNameData)
                val properties = commonProperties(selectedTitle)
                propertiesList.addAll(properties)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Checkbox Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (optional)", "", "")
                propertiesList.add(fieldNameData)
                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)


                val checkboxGroup = CheckboxGroup(
                    "Allow checking only one checkbox in this group",
                    true,
                    "Allow checking multiple checkboxes in this group",
                    false,
                    "Checkbox Group Mandatory",
                    false
                )
                val chekBoxTitleValueData =
                    Properties("Checkbox Group (Optional)", "", checkboxGroup)

                propertiesList.add(chekBoxTitleValueData)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)


            }
            "Radio Button" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (optional)", "", "")
                propertiesList.add(fieldNameData)
                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)


                val radioButtonGroup = RadioButtonGroup(
                    "Radio Button Group Mandatory",
                    false
                )
                val radioButtonTitleValueData =
                    Properties("Radio Button Group (Optional)", "", radioButtonGroup)
                propertiesList.add(radioButtonTitleValueData)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)

            }
            "Dropdown Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (optional)", "", "")
                propertiesList.add(fieldNameData)
                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)

                val chekBoxData = Properties("Value Mandatory", false, "")
                propertiesList.add(chekBoxData)

                val viewOnlyValueData = Properties("View Only", false, "")
                propertiesList.add(viewOnlyValueData)
                val dropdownOptionsValueData = Properties("Dropdown Options", "[]", "")
                propertiesList.add(dropdownOptionsValueData)

//                val textAlignmentAndSize = TextAlignmentAndSize(
//                    "Font Size", "10"
//                )
//
//
//                val textAlignmentValueData =
//                    Properties("Text Alignment (optional)", "left", textAlignmentAndSize)
//                propertiesList.add(textAlignmentValueData)
                val fontSizeValueData = Properties("Font Size", "10", "")
                propertiesList.add(fontSizeValueData)

                val fontColorData = Properties("Font Color", "Black", "")
                propertiesList.add(fontColorData)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Attachment Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (Recommended)", "", "")
                propertiesList.add(fieldNameData)

                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)
                val viewOnlyValueData = Properties("Value Mandatory", false, "")
                propertiesList.add(viewOnlyValueData)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Secured Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val fieldNameData = Properties("Name (Recommended)", "", "")
                propertiesList.add(fieldNameData)
                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)

                val charactersToDisplayValueData =
                    Properties("Characters to Display(defaults is 0)", "0", "")
                propertiesList.add(charactersToDisplayValueData)

                val chekBoxData = Properties("Value Mandatory", false, "")
                propertiesList.add(chekBoxData)

//                val textAlignmentValueData = Properties("Text Alignment (optional)", "Left")
//                propertiesList.add(textAlignmentValueData)

                val fontSizeValueData = Properties("Font Size", "10", "")
                propertiesList.add(fontSizeValueData)

                val fontColorData = Properties("Font Color", "Black", "")
                propertiesList.add(fontColorData)

                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Image Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val chekBoxData = Properties("Value Mandatory", false, "")
                propertiesList.add(chekBoxData)
                val fieldNameData = Properties("Name (Recommended)", "", "")
                propertiesList.add(fieldNameData)
                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)
                val imageWidthValueData = Properties("Image Width (px)", "120", "")
                propertiesList.add(imageWidthValueData)
                val imageHeightValueData = Properties("Image Height (px)", "50", "")
                propertiesList.add(imageHeightValueData)
                val uploadImageValueData = Properties("UPLOAD IMAGE", "", "")
                propertiesList.add(uploadImageValueData)
                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Hyperlink Field" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
                val chekBoxData = Properties("Value Mandatory", false, "")
                propertiesList.add(chekBoxData)
                val viewOnlyValueData = Properties("View Only", false, "")
                propertiesList.add(viewOnlyValueData)
                val fieldNameData = Properties("Name (Recommended)", "", "")
                propertiesList.add(fieldNameData)
                val defaultValueData = Properties("Default Value (optional)", "", "")
                propertiesList.add(defaultValueData)
                val hyperlinkValueData = Properties("Hyperlink URL (recommended)", "", "")
                propertiesList.add(hyperlinkValueData)
                val descriptionValueData = Properties("Description (optional)", "", "")
                propertiesList.add(descriptionValueData)
//                val textAlignmentAndSize = TextAlignmentAndSize(
//                    "Font Size", "10"
//                )
//
//
//                val textAlignmentValueData =
//                    Properties("Text Alignment (optional)", "left", textAlignmentAndSize)
//                propertiesList.add(textAlignmentValueData)

                val fontSizeValueData = Properties("Font Size", "10", "")
                propertiesList.add(fontSizeValueData)

                val fontColorData = Properties("Font Color", "Black", "")
                propertiesList.add(fontColorData)

                val markDependentField = MarkDependentField(
                    "Select name of parent field",
                    "No Parent Selected",
                    "Contains",
                    "",
                    "CHECK_DOUBLE_BUTTON",
                    false
                )

                val markDependentTitle =
                    Properties("Mark it as Dependent Field", false, markDependentField)
                propertiesList.add(markDependentTitle)
                val tabOrderData = Properties("Tab Order", "", "")
                propertiesList.add(tabOrderData)
            }
            "Accept Button" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
            }
            "Decline Button" -> {
                val partyData =
                    Properties("Party Responsible", selectedPartyName!!, partyNumber as Any)
                propertiesList.add(partyData)
            }
        }
        return SaveFieldsDataModel(
            selectedTitle,
            commonAddedFieldList.size,
            rectf,
            propertiesList,
            canvasList,
            position,
            size,
            documentNumber
        )
    }

    private fun getFieldsRequest(): ArrayList<Any> {
        val fieldDetails = ArrayList<Any>()

        for (addedFieldItem in commonAddedFieldList) {
            val fieldObject = addedFieldItem.properties
            val isSystemField = isSystemField(addedFieldItem.fieldTitle!!)
            val fieldMap: HashMap<String, Any> = HashMap()
            fieldMap["type"] = getFieldType(addedFieldItem.fieldTitle!!)
            fieldMap["systemField"] = isSystemField
            fieldMap["fieldTagId"] = 0
            fieldMap["pageNumber"] = addedFieldItem.pageNumber!! + 1
            fieldMap["documentNumber"] = addedFieldItem.documentNumber!!

            fieldMap["x"] =
                addFieldXCoordinate(addedFieldItem.fieldView, addedFieldItem.pageNumber!!)
            fieldMap["y"] =
                addFieldYCoordinate(addedFieldItem.fieldView, addedFieldItem.pageNumber!!)
            fieldMap["width"] =
                addFieldWidthCoordinate(addedFieldItem.fieldView, addedFieldItem.pageNumber!!)
            fieldMap["height"] =
                addFieldHeightCoordinate(addedFieldItem.fieldView, addedFieldItem.pageNumber!!)


            //add dropdown option

            if (addedFieldItem.fieldTitle == "Dropdown Field") {
                fieldMap["options"] = addedDropDownValueList
            }

            if (addedFieldItem.fieldTitle == "Secured Field" ||
                addedFieldItem.fieldTitle == "Hyperlink Field" ||
                addedFieldItem.fieldTitle == "Dropdown Field"
            ) {
                fieldMap["textAlignment"] = "left"
            }

            //add image option
            if (addedFieldItem.fieldTitle.equals("Image Field")) {

                fieldMap["inputType"] = "base64"

                val imageData: Properties = getFieldsTitlesDataForOtherInfo(
                    addedFieldItem.properties,
                    "Image Height (px)"
                ) as Properties

                fieldMap["source"] = imageData.otherInfo

                fieldMap["imageName"] = "Attachment.png"
            }
            //add tab order

            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Tab Order"))
            ) {
                val tabOrderValue = getAssignFieldValue(addedFieldItem.properties, "Tab Order")
                if ((tabOrderValue as? String)!!.isNotEmpty()) {
                    fieldMap["tabOrder"] = tabOrderValue.toInt()
                } else {
                    fieldMap["tabOrder"] = 0
                }
            }
            //add party responsible
            if (isValidParameterValue(getAssignFieldProperty(addedFieldItem.properties,
                    "Party Responsible"))
            ) {
                val partyDetails = getAssignFieldProperty(addedFieldItem.properties,
                    "Party Responsible") as Properties

                fieldMap["party"] = (partyDetails.otherInfo as Int) + 1

            }
            //add Value Mandatory
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Value Mandatory"))
            ) {
                fieldMap["required"] = getAssignFieldValue(addedFieldItem.properties,
                    "Value Mandatory") as Boolean
            }
            //add View Only

            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "View Only"))
            ) {
                fieldMap["readOnly"] = getAssignFieldValue(addedFieldItem.properties,
                    "View Only") as Boolean
            }
//
            //add Name (optional)

            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Name (optional)"))
            ) {
                val nameOptional = getAssignFieldValue(addedFieldItem.properties,
                    "Name (optional)")


                fieldMap["name"] = nameOptional as String
                fieldMap["textfieldName"] = nameOptional
            }


            //add Name (Recommended)
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Name (Recommended)"))
            ) {
                val nameOptional = getAssignFieldValue(addedFieldItem.properties,
                    "Name (Recommended)")
                fieldMap["name"] = nameOptional as String

                fieldMap["textfieldName"] = nameOptional
            }
//            //add Font Color
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Font Color"))
            ) {
                val fontColor = getAssignFieldValue(addedFieldItem.properties,
                    "Font Color")

                fieldMap["fontColor"] = getColorFromColorName(fontColor as String)
            }

            //add Text Alignment (optional)

            if (isValidParameterValue(getAssignFieldProperty(addedFieldItem.properties,
                    "Text Alignment (optional)"))
            ) {
                val textAlignment = getAssignFieldProperty(addedFieldItem.properties,
                    "Text Alignment (optional)")
                val textAlign = textAlignment as Properties
                if (textAlign.value.toString().isNotEmpty()) {
                    fieldMap["textAlignment"] = textAlign.value
                    val fontData: TextAlignmentAndSize =
                        textAlign.otherInfo as TextAlignmentAndSize
                    if (fontData.fontSizeValue.isNotEmpty()) {
                        fieldMap["fontSize"] = fontData.fontSizeValue.toInt()
                    }
                }
            }

            //add Font Size for secure field only

            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Font Size"))
            ) {
                val defaultValue = getAssignFieldValue(addedFieldItem.properties,
                    "Font Size") as String
                fieldMap["fontSize"] = defaultValue.toInt()
            }
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Default Value (optional)"))
            ) {
                val defaultValue = getAssignFieldValue(addedFieldItem.properties,
                    "Default Value (optional)")
                fieldMap["value"] = defaultValue as String
            }

            //add Description (optional)
            if (isValidParameterValue((getAssignFieldValue(addedFieldItem.properties,
                    "Description (optional)")))
            ) {
//                fieldMap["fontColor"] = getAssignFieldPartyNumber(addedFieldItem.properties,
//                    "Description (optional)") as String
            }
////
            //add Date Format
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Date Format"))
            ) {
                val dateFormat = getAssignFieldValue(addedFieldItem.properties,
                    "Date Format")
                fieldMap["dateFormat"] = dateFormat as String
            }

            //add Hyperlink URL (recommended)
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Hyperlink URL (recommended)"))
            ) {
                val hyperLink = getAssignFieldValue(addedFieldItem.properties,
                    "Hyperlink URL (recommended)")
                fieldMap["url"] = hyperLink as String
            }

            //add Characters to Display(defaults is 0)
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Characters to Display(defaults is 0)"))
            ) {
                val charToDisplay = getAssignFieldValue(addedFieldItem.properties,
                    "Characters to Display(defaults is 0)") as String
                fieldMap["charToDisplay"] = charToDisplay.toInt()
            }
            //add Validation
            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Validation"))
            ) {
                val validationFormat = getAssignFieldValue(addedFieldItem.properties,
                    "Validation")
                fieldMap["validation"] = validationFormat as String
            }
            //add Checkbox Group (Optional)

            if (isValidParameterValue(getAssignFieldProperty(addedFieldItem.properties,
                    "Checkbox Group (Optional)"))
            ) {
                val checkBoxData = getAssignFieldProperty(addedFieldItem.properties,
                    "Checkbox Group (Optional)") as Properties
                val checkBoxDataInfo: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup

                fieldMap["group"] = checkBoxData.value as String
                fieldMap["multicheck"] =
                    checkBoxDataInfo.allowCheckingMultipleCheckboxValue
                fieldMap["required"] = checkBoxDataInfo.checkboxGroupMandatoryValue

            }
            //add Radio Button Group (Optional)

            if (isValidParameterValue(getAssignFieldProperty(addedFieldItem.properties,
                    "Radio Button Group (Optional)"))
            ) {
                val radioBtnData = getAssignFieldProperty(addedFieldItem.properties,
                    "Radio Button Group (Optional)") as Properties
                val radioBtnDataInfo: RadioButtonGroup = radioBtnData.otherInfo as RadioButtonGroup

                fieldMap["group"] = radioBtnData.value as String
                fieldMap["required"] = radioBtnDataInfo.radioButtonGroupMandatoryValue
            }

//            //add Character Limit

            if (isValidParameterValue(getAssignFieldValue(addedFieldItem.properties,
                    "Character Limit"))
            ) {
                val characterLimit = getAssignFieldValue(addedFieldItem.properties,
                    "Character Limit")
                val charLimit = charcterLimitOfField(characterLimit as String, "Character Limit")
                fieldMap["characterLimit"] = charLimit
            } else {
                fieldMap["characterLimit"] = 100
            }

            fieldDetails.add(fieldMap)
        }
        Log.e("", fieldDetails.size.toString())
        return fieldDetails

    }

    private fun getactualWidth(pageIndex: Int): Float {
        val cordinateValue: HeightWidthModel = heightWidthList.get(pageIndex) as HeightWidthModel
        return cordinateValue.actualWidth!!.toFloat()
    }

    private fun getcompressWidth(pageIndex: Int): Float {
        val cordinateValue: HeightWidthModel = heightWidthList.get(pageIndex) as HeightWidthModel
        return cordinateValue.compressWidth!!.toFloat()
    }

    private fun getactualHeight(pageIndex: Int): Float {
        val cordinateValue: HeightWidthModel = heightWidthList.get(pageIndex) as HeightWidthModel
        return cordinateValue.actualHeight!!.toFloat()
    }

    private fun getcompressHeight(pageIndex: Int): Float {
        val cordinateValue: HeightWidthModel = heightWidthList.get(pageIndex) as HeightWidthModel
        return cordinateValue.compressHeight!!.toFloat()
    }

    private fun addFieldXCoordinate(view: Any, pageIndex: Int): Int {
        val localactualWidth = getactualWidth(pageIndex)
        val localcompressWidth = getcompressWidth(pageIndex)
        val fieldView: MyCustomCanvas = view as MyCustomCanvas
        val oldx = fieldView.x + 80
        val weidthRatio = localactualWidth / localcompressWidth
        val x = oldx * weidthRatio
        val newX = (x / Resources.getSystem().displayMetrics.density)
        return newX.toInt()

    }

    private fun addFieldYCoordinate(view: Any, pageIndex: Int): Int {
        val localactualHeight = getactualHeight(pageIndex)
        val localcompressHeight = getcompressHeight(pageIndex)

        val fieldView: MyCustomCanvas = view as MyCustomCanvas
        val oldy = fieldView.y
        val heightRatio = localactualHeight / localcompressHeight
        val y = oldy * heightRatio
        val newY = (y / Resources.getSystem().displayMetrics.density)
        return newY.toInt()
    }

    private fun addFieldWidthCoordinate(view: Any, pageIndex: Int): Int {
        val localactualWidth = getactualWidth(pageIndex)
        val localcompressWidth = getcompressWidth(pageIndex)
        val fieldView: MyCustomCanvas = view as MyCustomCanvas
        val oldWidth = fieldView.width - 80
        val weidthRatio = localactualWidth / (localcompressWidth)
        val width = oldWidth * weidthRatio
        val newWidth = (width / Resources.getSystem().displayMetrics.density)
        return newWidth.toInt()
    }

    private fun addFieldHeightCoordinate(view: Any, pageIndex: Int): Int {
        val localactualHeight = getactualHeight(pageIndex)
        val localcompressHeight = getcompressHeight(pageIndex)

        val fieldView: MyCustomCanvas = view as MyCustomCanvas
        val oldHeight = fieldView.height
        val heightRatio = localactualHeight / localcompressHeight
        val height = oldHeight * heightRatio
        val newheight = (height / Resources.getSystem().displayMetrics.density)
        return newheight.toInt()
    }

    private fun isValidParameterValue(assignFieldValue: Any): Boolean {
        if (assignFieldValue is String && assignFieldValue as? String == "Exception") {
            return false
        } else if ((assignFieldValue is Properties) && (assignFieldValue as? Properties)?.title == "Exception"
        ) {
            return false
        } else {
            return true
        }
    }

    private fun charcterLimitOfField(numberOfCharcter: String, title: String): Int {
        val finalNumberOfCharLimit: Int
        if (isSystemField(title)) {
            finalNumberOfCharLimit = 100
        } else {
            if (numberOfCharcter == "") {
                finalNumberOfCharLimit = 0
            } else {
                finalNumberOfCharLimit = numberOfCharcter.toInt()
            }

        }
        return finalNumberOfCharLimit
    }

    private fun getAssignFieldValue(
        properties: ArrayList<Any>,
        fieldPropertyTitle: String,
    ): Any {
        val fieldData = getFieldsTitlesData(
            properties,
            fieldPropertyTitle
        )!!
        return fieldData
    }

    private fun getAssignFieldProperty(
        properties: ArrayList<Any>,
        fieldPropertyTitle: String,
    ): Any {
        return getFieldsTitlesDataForOtherInfo(
            properties,
            fieldPropertyTitle
        )!!
    }


    private fun isSystemField(selectedTitle: String): Boolean {

        return selectedTitle == "Signature Field" ||
                selectedTitle == "Initials Field" ||
                selectedTitle == "Date Signed" ||
                selectedTitle == "Signer Email" ||
                selectedTitle == "Signer Name Field"

    }

    private fun getFieldType(selectedTitle: String): String {
        var type = ""
        when (selectedTitle) {
            "Signature Field" -> {
                type = "signature"
            }
            "Initials Field" -> {
                type = "initial"
            }
            "Signer Name Field" -> {
                type = "text"
            }
            "Date Signed" -> {
                type = "date"
            }
            "Signer Email" -> {
                type = "text"
            }

            "Text Field" -> {
                type = "text"
            }
            "Text Box" -> {
                type = "textbox"
            }
            "Date Field" -> {
                type = "date"
            }
            "Checkbox Field" -> {
                type = "checkbox"
            }
            "Radio Button" -> {
                type = "radiobutton"
            }
            "Dropdown Field" -> {
                type = "dropdown"
            }
            "Attachment Field" -> {
                type = "attachment"
            }
            "Secured Field" -> {
                type = "secure"
            }

            "Image Field" -> {
                type = "image"
            }
            "Hyperlink Field" -> {
                type = "hyperlink"
            }
            "Accept Button" -> {
                type = "accept"
            }
            "Decline Button" -> {
                type = "decline"
            }

        }
        fieldType = type
        return fieldType!!
    }

    private fun getMarkDependedInfo(): ArrayList<Any> {
        val markDependentList = ArrayList<Any>()
        for (addedFieldItem in commonAddedFieldList) {
            var markDependentFieldValue = getAssignFieldProperty(addedFieldItem.properties,
                "Mark it as Dependent Field")
            if (isValidParameterValue(markDependentFieldValue)) {
                val markDependedMap: HashMap<String, Any> = HashMap()
                markDependentFieldValue = markDependentFieldValue as Properties
                val dependendFieldDetailinfo: MarkDependentField =
                    markDependentFieldValue.otherInfo as MarkDependentField
                if ((markDependentFieldValue.value as Boolean) && (dependendFieldDetailinfo.selectNameOfParentField != "No Parent Selected")) {
                    val dependentFieldName: String = getAssignFieldValue(addedFieldItem.properties,
                        "Name (optional)") as String
                    var parentFieldName: String = dependendFieldDetailinfo.selectNameOfParentField
                    if (parentFieldName.contains("(CheckBox)")) {
                        parentFieldName = parentFieldName.replace("(CheckBox)", "")
                    }
                    val parentFieldValue: String =
                        dependendFieldDetailinfo.selectNameOfParentFieldValue
                    val options: String = dependendFieldDetailinfo.containsValue
                    // selectNameOfParentField
                    markDependedMap["dependentFieldName"] = dependentFieldName
                    markDependedMap["parentFieldName"] = parentFieldName
                    markDependedMap["parentFieldValue"] = parentFieldValue
                    markDependedMap["options"] = options

                    markDependentList.add(markDependedMap)
                }
            }
            //
        }
        return markDependentList
    }

    private fun updateGroupInfo(
        value: String,
        isMultipalCheck: Boolean,
        isCheckBox: Boolean,
        isCheckBoxMandatoryValue: Boolean,
    ) {
        if (isCheckBox) {
            if (isGroupNotExist(checkBoxGroupList as ArrayList<GroupModel>, value)) {
                checkBoxGroupList.add(GroupModel(value, isMultipalCheck))
            }
            updateallCheckBoxinGroup(value, isMultipalCheck, isCheckBoxMandatoryValue)
        } else {
            if (isGroupNotExist(radioBtnGroupList as ArrayList<GroupModel>, value)) {
                radioBtnGroupList.add(GroupModel(value, isMultipalCheck))
            }
            updateAllRadioBoxinGroup(value, isCheckBoxMandatoryValue)
        }
    }

    private fun updateAllRadioBoxinGroup(GroupName: String, isRadioMandatoryValue: Boolean) {
        val radioBoxList: ArrayList<SaveFieldsDataModel> =
            commonAddedFieldList.filter { it.fieldTitle == "Radio Button" } as ArrayList<SaveFieldsDataModel>
        for (fieldPropertyList in radioBoxList) {
            val fieldInformation: SaveFieldsDataModel = fieldPropertyList
            val propertyList =
                fieldPropertyList.properties as kotlin.collections.ArrayList<Properties>
            val radioBoxData = getAssignFieldProperty(fieldPropertyList.properties,
                "Radio Button Group (Optional)") as Properties
            val radioBoxDataInfo: RadioButtonGroup = radioBoxData.otherInfo as RadioButtonGroup
            if (radioBoxData.value as String == GroupName) {
                radioBoxDataInfo.radioButtonGroupMandatoryValue = isRadioMandatoryValue

                radioBoxData.otherInfo = radioBoxDataInfo
                val propertyFieldIndex: Int =
                    getIndexTitle(propertyList, "Radio Button Group (Optional)")
                propertyList.set(propertyFieldIndex, radioBoxData)
                fieldInformation.properties = propertyList as ArrayList<Any>
                commonAddedFieldList.set(fieldPropertyList.index as Int, fieldInformation)
            }

        }
    }

    private fun updateallCheckBoxinGroup(
        GroupName: String,
        isMultipalCheck: Boolean,
        isCheckBoxMandatoryValue: Boolean,
    ) {
        //
        val checkBoxList: ArrayList<SaveFieldsDataModel> =
            commonAddedFieldList.filter { it.fieldTitle == "Checkbox Field" } as ArrayList<SaveFieldsDataModel>
        for (fieldPropertyList in checkBoxList) {
            val fieldInformation: SaveFieldsDataModel = fieldPropertyList
            val propertyList =
                fieldPropertyList.properties as kotlin.collections.ArrayList<Properties>
            val checkBoxData = getAssignFieldProperty(fieldPropertyList.properties,
                "Checkbox Group (Optional)") as Properties
            val checkBoxDataInfo: CheckboxGroup = checkBoxData.otherInfo as CheckboxGroup
            if (checkBoxData.value as String == GroupName) {
                checkBoxDataInfo.allowCheckingMultipleCheckboxValue = isMultipalCheck
                checkBoxDataInfo.allowCheckingOnlyOneCheckboxValue = !isMultipalCheck
                checkBoxDataInfo.checkboxGroupMandatoryValue = isCheckBoxMandatoryValue
                checkBoxData.otherInfo = checkBoxDataInfo
                val propertyFieldIndex: Int =
                    getIndexTitle(propertyList, "Checkbox Group (Optional)")
                propertyList.set(propertyFieldIndex, checkBoxData)
                fieldInformation.properties = propertyList as ArrayList<Any>
                commonAddedFieldList.set(fieldPropertyList.index as Int, fieldInformation)
            }

        }
    }

    private fun isGroupNotExist(GroupList: ArrayList<GroupModel>, value: String): Boolean {
        return GroupList.firstOrNull { it.groupName == value } == null
    }

    private fun getBase64ImageString(chooseImageFilePath: String): String {
        val inputStream: InputStream =
            FileInputStream(chooseImageFilePath) // You can get an inputStream using any I/O API

        val bytes: ByteArray
        val buffer = ByteArray(2048)
//        val buffer = ByteArray(8192)
        var bytesRead: Int
        val output = ByteArrayOutputStream()

        try {
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                output.write(buffer, 0, bytesRead)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }

        bytes = output.toByteArray()
        return Base64.encodeToString(bytes, Base64.DEFAULT)
    }

    private fun filter(text: String) {

        val filteredlist: ArrayList<GroupModel> = ArrayList()

        for (item in checkBoxGroupList) {
            if (item.groupName!!.lowercase().contains(text.lowercase())) {
                filteredlist.add(item)
            }
        }
        checkboxAndRadioNameAdapter.filterList(filteredlist)
    }

    override fun onExistingGroupClick(adapterPosition: GroupModel) {
        editTextCheckBoxRadioBtnGroupName!!.setText(adapterPosition.groupName)
        allowOnlyOneRadioBtn!!.isChecked = !adapterPosition.isMultipleCheck!!
        allowMultipleRadioBtn!!.isChecked = adapterPosition.isMultipleCheck!!
        checkBoxRadioBtnGroupNameBtnTitle!!.isChecked = adapterPosition.isMultipleCheck!!
        checkBoxAndRadioRecyclerview!!.doGone()
    }

    private fun generateRequestObject(fieldList: ArrayList<Any>): HashMap<String, Any> {
        val req = HashMap<String, Any>()

        req["inPersonEnable"] = false
        req["signInSequence"] = false
        req["hideDeclineToSign"] = false
        val distinct = arrayOfDifferentObject.toSet().toList();
        val addedPartyGson: Gson = GsonBuilder().create()
        val jsonArrayParty: JsonArray =
            addedPartyGson.toJsonTree(distinct).asJsonArray
        req["parties"] = jsonArrayParty

        req["sendNow"] = true

        val addedFieldGson: Gson = GsonBuilder().create()
        val jsonArrayField: JsonArray = addedFieldGson.toJsonTree(fieldList).asJsonArray
        req["fields"] = jsonArrayField

        if (getMarkDependedInfo().size > 0) {
            val dependentFieldGson: Gson = GsonBuilder().create()
            val jsonArraydependentField: JsonArray =
                dependentFieldGson.toJsonTree(getMarkDependedInfo()).asJsonArray
            req["dependentFields"] = jsonArraydependentField
        }


        req["authenticationLevel"] = "NO"
        req["hideNextRequiredFieldBtn"] = false
        req["createExecutedFolder"] = false

        req["folderName"] = envelopeName
        req["templateName"] = if (envelopeName.contains(".pdf")) envelopeName else
            "$envelopeName ${".pdf"}"
        req["requiredBothEmbeddedSession"] = false
        req["processAcroFields"] = true
        req["shareAll"] = false
        req["themeColor"] = "#f4e542"


        req["authorEmail"] = preferenceManager.getEmail()!!
        req["senderEmail"] = preferenceManager.getEmail()!!
        req["numberOfParties"] = finalAddedParty.size

        val addedFileNameGson: Gson = GsonBuilder().create()

        val fileNameList = ArrayList<String>()

        for (i in selectedDocList) {
            val fileName: String = getFileName(i.filePath!!)
            val finalFileName = stripExtension(fileName)
            if (!fileNameList.contains(finalFileName)) {
                fileNameList.add(finalFileName!!)
            }
        }
        val jsonArrayFileName: JsonArray = addedFileNameGson.toJsonTree(fileNameList).asJsonArray
        req["fileNames"] = jsonArrayFileName
        req["processTextTags"] = true
        return req
    }

    private fun generateRequestForCreateFolderObject(fieldList: ArrayList<Any>): HashMap<String, Any> {
        val req = HashMap<String, Any>()


        req["inPersonEnable"] = preferenceManager.isInPersonSignning()
        req["signInSequence"] = preferenceManager.isEnforceSigningSequence()
        req["hideDeclineToSign"] = false

        val addedPartyGson: Gson = GsonBuilder().create()
        val jsonArrayParty: JsonArray =
            addedPartyGson.toJsonTree(arrayOfDifferentObject).asJsonArray
        req["parties"] = jsonArrayParty
        req["sendNow"] = false

        val addedFieldGson: Gson = GsonBuilder().create()
        val jsonArrayField: JsonArray = addedFieldGson.toJsonTree(fieldList).asJsonArray
        req["fields"] = jsonArrayField

        if (getMarkDependedInfo().size > 0) {
            val dependentFieldGson: Gson = GsonBuilder().create()
            val jsonArraydependentField: JsonArray =
                dependentFieldGson.toJsonTree(getMarkDependedInfo()).asJsonArray
            req["dependentFields"] = jsonArraydependentField
        }
        req["authenticationLevel"] =
            getAuthenticationLevel(preferenceManager.getGlobalAuthenticationLevel()!!)
        req["hideNextRequiredFieldBtn"] = false
        req["createExecutedFolder"] = false

        req["folderName"] = envelopeName

        req["requiredBothEmbeddedSession"] = false
        req["emailTemplateId"] = 0
        req["senderEmail"] = preferenceManager.getEmail()!!

        val addedFileNameGson: Gson = GsonBuilder().create()
        val fileNameList = ArrayList<String>()
        for (i in selectedDocList) {
            val fileName: String = getFileName(i.filePath!!)
            if (!fileNameList.contains(fileName)) {
                fileNameList.add(fileName)
            }
        }
        val jsonArrayFileName: JsonArray = addedFileNameGson.toJsonTree(fileNameList).asJsonArray
        req["fileNames"] = jsonArrayFileName
        req["processTextTags"] = true
        return req

    }


    override fun onResume() {
        super.onResume()

        // showToast(pageNumber.toString())
    }
}