package com.foxitesign.presentation.createDocuments.senddocument

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.text.Spanned
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.text.HtmlCompat
import androidx.lifecycle.MutableLiveData
import com.foxitesign.R
import com.foxitesign.databinding.SendDocumentFragmentBinding
import com.foxitesign.downloadapi.DownloadImageApiInterface
import com.foxitesign.downloadapi.DownloadImgeApiClient
import com.foxitesign.downloadapi.SendTemplateParamsNew
import com.foxitesign.downloadapi.SendTemplateResponseData
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.dashboard.tmplates.UrlActivity
import com.foxitesign.presentation.models.*
import com.foxitesign.presentation.utils.TemPreferenceManager
import com.foxitesign.presentation.utils.getAuthenticationLevel
import com.foxitesign.presentation.utils.getFileName
import com.foxitesign.presentation.utils.getPermissionLevel
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import org.json.JSONException
import org.json.JSONObject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import xyz.core.auth.domain.AuthFailure
import xyz.core.createdocuments.domain.EmailTemplates
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.*
import java.util.*


class SendDocumentFragment : BaseFragment<SendDocumentFragmentBinding>() {


    private val templateList = mutableListOf<String>()
    private val finalFilePathList = ArrayList<String>()
    private var selectedDocList: ArrayList<FilePathModel> = ArrayList()
    private var addedFieldList: ArrayList<SignatureFieldPropertyModel> = ArrayList()
    private var selectedSignerList: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
    private var dependentFieldsList: ArrayList<DependentFieldsModel> = ArrayList()
    private var emailDataList: List<EmailTemplates> = ArrayList()
    private var arrayOfDifferentObject = ArrayList<Any>()
    private var emailTemplateList = ArrayList<TemplateLocalModel>()
    private val sendTemplateResponse: MutableLiveData<SendTemplateResponseData> = MutableLiveData()
    private var tempData: MutableLiveData<SendTemplateResponseData> = MutableLiveData()
    var array = JsonArray()
    private var finalAddedParty: ArrayList<FinalAddPartyModel> = ArrayList()
    private val viewModel by viewModel<SendDocumentViewModel>()
    private val preferenceManager: SharedPreferenceManager by inject()
    var templateJson: String? = null
    private var openFilePath: String? = null
    private var envelopeName: String? = null
    override fun getLayoutRes(): Int = R.layout.send_document_fragment
    private var gsonCreateDocument = Gson()
    private var args: Bundle? = null
    var url: String? = ""

    private var temPreferenceManager: TemPreferenceManager? = null

    private var arrayTemplateIds = ArrayList<Int>()
    private var isSaveOrNot: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        args = arguments
        if (args != null) {
            if (preferenceManager.getFromTemplate()
                    .equals("TemplatesListForMoreSelectionFragment") || preferenceManager.getFromTemplate()
                    .equals("FromTemplate")
            ) {
                selectedSignerList = args!!.getParcelableArrayList("SelectedSignerList")!!

            } else if (preferenceManager.getDocumentType().equals("TemplateCreated")
            ) {
                selectedSignerList = args!!.getParcelableArrayList("SelectedSignerList")!!

            } else {
                selectedDocList = args!!.getParcelableArrayList("SelectedFileList")!!
                addedFieldList = args!!.getParcelableArrayList("AddedFieldList")!!
                selectedSignerList = args!!.getParcelableArrayList("SelectedSignerList")!!

                if (args!!.containsKey("DependentFieldsList")) {
                    dependentFieldsList = args!!.getParcelableArrayList("DependentFieldsList")!!

                }
                openFilePath = args!!.getString("OpenFilePath")!!
                envelopeName = args!!.getString("EnvelopeName")!!
            }
        }


        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        if (netInfo != null) {
            if (netInfo.isConnected) {
                viewModel.getEmailTemplate(preferenceManager.getEsignToken()!!)
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            showAlert(resources.getString(R.string.internet_error))
        }


        Log.e("", "")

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
            if (it) showProgressDialog() else hideProgressDialog()
        }
        viewModel.allEmailTemplate.observe(this) {
            if (it != null) {
                emailDataList = it.emailTemplatesList
//                for (item in it.emailTemplatesList) {
//                    templateList.add(item.emailTemplateName)
//                }
                templateList.add(it.emailTemplatesList[0].emailTemplateName)
                setSpinnerData()
                val spanned: Spanned =
                    HtmlCompat.fromHtml(it.emailTemplatesList[0].emailTemplateHtmlBody,
                        HtmlCompat.FROM_HTML_MODE_COMPACT)
                val data = getContentData(spanned.toString())
                binding.editTextContent.text = data
                binding.selectEmailTemplateTv.text = it.emailTemplatesList[0].emailTemplateName
                binding.editTextSubject.text =
                    it.emailTemplatesList[0].emailTemplateSubject.substringBefore("$")


                val templateLocalModel =
                    TemplateLocalModel(
                        it.emailTemplatesList[0].emailTemplateHtmlBody,
                        it.emailTemplatesList[0].emailTemplateSubject
                    )
                val gson = Gson()
                emailTemplateList.add(templateLocalModel)
                templateJson = gson.toJson(templateLocalModel)
            }
        }
        viewModel.createFolderData.observe(this) {
            if (it.folder != null) {
                if (isSaveOrNot) {
                    showAlert("Envelope of document(s) successfully created", "")
                } else {
                    showAlert(it.message, it.folder.envelopePartyPermissions[0].folderAccessURL)
                }
            } else {
                showAlert("Something went wrong please try again")
            }
        }
    }

    private fun getContentData(data: String): String {
        var str = data
        var finalStr = ""
        str = str.replace("[$-&-{-}]".toRegex(), "")
        if (str.contains("rec_full_name") || str.contains("sender_full_name")
            || str.contains("sender_first_name") || str.contains("rec_first_name")
        ) {
            val recFullNameStr = str.replace("rec_full_name", preferenceManager.getName()!!)
            val userFirstName = preferenceManager.getName()!!
                .substring(0, preferenceManager.getName()!!.indexOf(" "))
            val senderFullNameStr =
                recFullNameStr.replace("sender_full_name", preferenceManager.getName()!!)
            val senderFirstNameStr = senderFullNameStr.replace("sender_first_name", userFirstName)
            val recFirstNameStr = senderFirstNameStr.replace("rec_first_name", userFirstName)

            val titleStr = recFirstNameStr.replace("document_title",
                if (openFilePath != null) openFilePath!!.substring(openFilePath!!.lastIndexOf("/"))
                    .removePrefix("/") else "")
            finalStr = titleStr

        } else {
            val replaceString = str.replace("sender_full_name", preferenceManager.getName()!!)

            finalStr = replaceString.replace("document_title",
                if (openFilePath != null) openFilePath!!.substring(openFilePath!!.lastIndexOf("/"))
                    .removePrefix("/") else "")
        }
        return finalStr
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
        temPreferenceManager = TemPreferenceManager(requireContext())
        if (preferenceManager.getFromTemplate()
                .equals("TemplatesListForMoreSelectionFragment") || preferenceManager.getFromTemplate()
                .equals("FromTemplate")
            || preferenceManager.getDocumentType().equals("TemplateCreated")

        ) {
            arrayTemplateIds.clear()
            arrayTemplateIds = temPreferenceManager!!.getTemplateIdsArrayList("arrayTemplateIds")
            binding.sendTitleTv.text = getString(R.string.review_send)
            binding.saveBtn.doGone()
        }
        setListener()
        createFinalPartyList()
        Log.e("", "")
    }

    private fun createFinalPartyList() {
        if (selectedSignerList.size > 0) {
            for (party in selectedSignerList) {
                val name = party.name
                var firstName: String
                var lastName: String
                if (name!!.contains(" ")) {
                    firstName = name.substring(0, name.indexOf(" "))
                    lastName = name.substring(name.indexOf(" ")).trim()
                } else {
                    firstName = name
                    lastName = ""
                }

                val dilCode: String =
                    if (party.dialingCode == null || party.dialingCode.equals("")) {
                        "+1"
                    } else {
                        party.dialingCode!!
                    }

                if (party.IsGroup) {
                    val addedGroupModel = AddedGroupModel(
                        party.isNameUpdate,
                        preferenceManager.isAllowOnePersonToSign(),
                        party.partyId,
                        true,
                        if (party.permission.equals("")) "FILL_FIELDS_AND_SIGN" else getPermissionLevel(
                            party.permission!!
                        ),
                        party.sequence,
                        getAuthenticationLevel(party.typeOfAuthentication!!),
                        party.sequence
                    )
                    arrayOfDifferentObject.add(addedGroupModel)
                } else {
                    val finalAddPartyModel = FinalAddPartyModel(
                        firstName,
                        if (party.permission.equals("")) "FILL_FIELDS_AND_SIGN" else getPermissionLevel(
                            party.permission!!),
                        if (party.typeOfAuthentication.equals("")) "NO" else getAuthenticationLevel(
                            party.typeOfAuthentication!!),
                        if (dilCode.contains("+")) dilCode else "${"+"}${party.dialingCode}",
                        party.isNameUpdate,
                        party.emailId,
                        party.mobileNumber,
                        party.sequence,
                        party.partyId,
                        party.sequence,
                        lastName,
                        "",
                        if (preferenceManager.isInPersonSignning()) party.inPersonSignerEmail else ""
                    )
                    arrayOfDifferentObject.add(finalAddPartyModel)
                    finalAddedParty.add(finalAddPartyModel)
                }

            }
        }
    }

    private fun setListener() {

        binding.backImg.setOnClickListener {
            doBack()
        }
        binding.selectEmailTemplateSpinner.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View, position: Int, id: Long,
            ) {
                for (item in emailDataList) {
                    if (parent.getItemAtPosition(position).toString() == item.emailTemplateName) {
                        val spanned: Spanned = HtmlCompat.fromHtml(item.emailTemplateHtmlBody,
                            HtmlCompat.FROM_HTML_MODE_COMPACT)

                        val spannedSubject: Spanned = HtmlCompat.fromHtml(item.emailTemplateSubject,
                            HtmlCompat.FROM_HTML_MODE_COMPACT)
                        val data = getContentData(spanned.toString())
                        binding.editTextContent.text = data
                        if (spannedSubject.contains("document_title")
                        ) {
                            val first = spannedSubject.toString().replace("$", "").replace("{", "")
                                .replace("}", "").replace("document_title",
                                    if (openFilePath != null) openFilePath!!.substring(openFilePath!!.lastIndexOf(
                                        "/"))
                                        .removePrefix("/") else "")
                            val last =
                                first.replace("sender_full_name", preferenceManager.getName()!!)
                            binding.editTextSubject.text = last
                        } else {
                            binding.editTextSubject.text = spannedSubject
                        }

                        val templateLocalModel =
                            TemplateLocalModel(
                                item.emailTemplateHtmlBody,
                                item.emailTemplateSubject
                            )
                        val gson = Gson()
                        emailTemplateList.add(templateLocalModel)
                        templateJson = gson.toJson(templateLocalModel)

                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }

        if (selectedDocList.size > 0) {
            finalFilePathList.clear()
            for (item in selectedDocList)
                finalFilePathList.add(item.filePath!!)
        }

        binding.sendDocumentBtn.setOnClickListener {
            if (preferenceManager.getFromTemplate()
                    .equals("TemplatesListForMoreSelectionFragment")
                || preferenceManager.getFromTemplate()
                    .equals("FromTemplate")

                || preferenceManager.getDocumentType().equals("TemplateCreated")
            ) {

                val templateClass: TemplateLocalModel =
                    Gson().fromJson(templateJson, TemplateLocalModel::class.java)
                val outputJson: String = Gson().toJson(templateClass)
                val jsonObject = JSONObject(outputJson)

                showProgressDialog()
                val sendTemplateParamsNew = SendTemplateParamsNew(
                    templateClass,
                    preferenceManager.getEnvelopeName()!!.replace("'", ""),
                    preferenceManager.isInPersonSignning(),
                    arrayOfDifferentObject,
                    true,
                    preferenceManager.getEmail()!!,
                    preferenceManager.isEnforceSigningSequence(),
                    arrayTemplateIds
                )
                val call: Call<SendTemplateResponseData> = DownloadImgeApiClient.getClient().create(
                    DownloadImageApiInterface::class.java)
                    .sendTemplate(getHeaderMap(), sendTemplateParamsNew)
                call.enqueue(object : Callback<SendTemplateResponseData> {
                    override fun onResponse(
                        call: Call<SendTemplateResponseData>,
                        response: Response<SendTemplateResponseData>,
                    ) {
                        hideProgressDialog()
                        if (response.isSuccessful) {

                            if (response.body()!!.folder != null) {
                                try {
                                    var alertMessage = ""
                                    if (finalAddedParty.size > 0) {
                                        if (finalAddedParty.size == 1) {
                                            alertMessage =
                                                "You have sent the document to ${finalAddedParty[0].firstName}" +
                                                        "${finalAddedParty[0].lastName}"
                                        } else if (finalAddedParty.size > 1) {
                                            alertMessage =
                                                "You have sent the document to ${finalAddedParty[0].firstName}" + "${
                                                    finalAddedParty[0].lastName
                                                } and ${finalAddedParty.size - 1}"
                                        }
                                    }
                                    if (response.body() != null) {
                                        sendTemplateResponse.value = response.body()
                                        tempData = sendTemplateResponse
                                        val data = tempData.value!!.folder.folderRecipientParties
                                        data.forEachIndexed { _, item ->
                                            url =
                                                if (preferenceManager.getUserId() == item.partyId) {
                                                    item.folderAccessURL
                                                } else {
                                                    data[0].folderAccessURL
                                                }
                                        }
                                        if (url!!.isNotEmpty()) {
                                            showAlert(alertMessage, url!!)
                                        }
                                    }
                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }
                            } else {
                                showAlert("Something went wrong please try again")
                            }
                        }
                    }

                    override fun onFailure(call: Call<SendTemplateResponseData>, t: Throwable) {
                        hideProgressDialog()
                    }
                })
            } else {
                gsonCreateDocument = Gson()
                val json = gsonCreateDocument.toJson(generateRequestObject(true))

                viewModel.createFolder(json, finalFilePathList)
            }

        }

        binding.saveBtn.setOnClickListener {
            isSaveOrNot = true
            gsonCreateDocument = Gson()
            val json = gsonCreateDocument.toJson(generateRequestObject(false))
            viewModel.createFolder(json, finalFilePathList)
        }
    }

    private fun getHeaderMap(): Map<String, String> {
        val headerMap = mutableMapOf<String, String>()
        headerMap["Content-Type"] = "application/json"
        headerMap["Authorization"] = "Bearer ${preferenceManager.getEsignToken()}"
        return headerMap
    }

    private fun setSpinnerData() {
        val adapterTemplateType = ArrayAdapter(
            requireContext(),
            R.layout.spinner_item, templateList
        )

        binding.selectEmailTemplateSpinner.adapter = adapterTemplateType
        if (templateList.size > 0) {
            val partyCompareValue = templateList[0]
            val partySpinnerPosition = adapterTemplateType.getPosition(partyCompareValue)
            binding.selectEmailTemplateSpinner.setSelection(partySpinnerPosition)
        }
    }

    private fun generateRequestObject(isSend: Boolean): HashMap<String, Any> {
        val req = HashMap<String, Any>()

        val templateClass: TemplateLocalModel =
            Gson().fromJson(templateJson, TemplateLocalModel::class.java)

        val jsonObject = JSONObject(templateJson!!)
        req["editEmailTemplate"] = templateClass


        req["inPersonEnable"] = preferenceManager.isInPersonSignning()
        req["signInSequence"] = preferenceManager.isEnforceSigningSequence()
        req["hideDeclineToSign"] = false

        val addedPartyGson: Gson = GsonBuilder().create()
        val jsonArrayParty: JsonArray =
            addedPartyGson.toJsonTree(arrayOfDifferentObject).asJsonArray
        req["parties"] = jsonArrayParty
        req["sendNow"] = isSend

        val addedFieldGson: Gson = GsonBuilder().create()
        val jsonArrayField: JsonArray = addedFieldGson.toJsonTree(addedFieldList).asJsonArray
        req["fields"] = jsonArrayField

        if (dependentFieldsList.size > 0) {
            val dependentFieldGson: Gson = GsonBuilder().create()
            val jsonArraydependentField: JsonArray =
                dependentFieldGson.toJsonTree(dependentFieldsList).asJsonArray
            req["dependentFields"] = jsonArraydependentField
        }
        req["authenticationLevel"] =
            getAuthenticationLevel(preferenceManager.getGlobalAuthenticationLevel()!!)
        req["hideNextRequiredFieldBtn"] = false
        req["createExecutedFolder"] = false

        req["folderName"] = if (envelopeName != null) envelopeName!! else "Test Folder"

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

            } else if (message.contains("Something went wrong please try again with different way")) {
                val intent = Intent(requireContext(), DashboardActivity::class.java)
                startActivity(intent)
                activity!!.finishAffinity()
            }
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    private fun showAlert(message: String, url: String) {
        preferenceManager.setSettingType("SendDocumentPage")
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog_send_documents, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        val alertTitle = view.findViewById<TextView>(R.id.alertTitle)
        alertTitle.text = getString(R.string.socument_has_been_send)
        val imageView = view.findViewById<ImageView>(R.id.imageView)
        imageView.setBackgroundResource(R.drawable.ic_tick_in_circle)
        messageTv.text = message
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
                if (url.isNotEmpty()) {

                    val finalUrl = if (!url.contains(preferenceManager.getUserId()
                            .toString())
                    ) {
                        val newUrl = url.split("partyId=")
                        "${newUrl[0]}${"partyId="}${preferenceManager.getUserId()}"

                    } else {
                        url
                    }
                    Log.e("", "")
//                    val browserIntent =
//                        Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))
//                    startActivity(browserIntent)
                    preferenceManager.setUrl(finalUrl)
                    val intent = Intent(requireContext(),
                        UrlActivity::class.java)
                    startActivity(intent)
                    requireActivity().finishAffinity()
                } else {
                    Log.e("", "")
                    preferenceManager.setUrl("")
                    val intent = Intent(requireContext(),
                        DashboardActivity::class.java)
                    startActivity(intent)
                    requireActivity().finishAffinity()
                }
                builder.dismiss()
                timer.cancel()
            }
        }, 500)
    }
}

