package com.foxitesign.presentation.createDocuments.addsigner

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddSignerFragmentBinding
import com.foxitesign.presentation.authorization.AuthorizationActivity
import com.foxitesign.presentation.createDocuments.addsigner.adapter.AddSignerEmailAdapter
import com.foxitesign.presentation.createDocuments.addsigner.adapter.ExistingSignerAdapter
import com.foxitesign.presentation.createDocuments.addsigner.adapter.GetAllEmailsGroupAdapter
import com.foxitesign.presentation.dashboard.tmplates.TemplatesViewModel
import com.foxitesign.presentation.models.AddPartyRecipientDetailsModel
import com.foxitesign.presentation.models.FilePathModel
import com.foxitesign.presentation.models.Properties
import com.foxitesign.presentation.models.SaveFieldsDataModel
import com.foxitesign.presentation.utils.*
import com.google.gson.internal.LinkedTreeMap
import com.hbb20.CountryCodePicker
import contacts.core.entities.Contact
import contacts.core.util.emailList
import contacts.core.util.phoneList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import xyz.core.auth.domain.AuthFailure
import xyz.core.createdocuments.domain.*
import xyz.core.documents.domain.GetDocumentsDraftData
import xyz.core.domain.Failure
import xyz.core.templates.domain.Parties
import xyz.core.templates.domain.TemplatePartyPermission
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.callbacks.ListDialogCallback
import xyz.utils.extensions.*
import xyz.utils.validator.ValidatorBuilder
import java.util.*
import kotlin.collections.HashMap

class AddSignerFragment : BaseFragment<AddSignerFragmentBinding>(),
    ListDialogCallback, AddSignerEmailAdapter.ViewClickListener,
    ExistingSignerAdapter.ExistingSignerCallback,
    GetAllEmailsGroupAdapter.GroupClickListener {
    private lateinit var validator: ValidatorBuilder
    private lateinit var validator1: ValidatorBuilder
    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<AddSignerViewModel>()
    var commonAddedFieldList: ArrayList<SaveFieldsDataModel> = ArrayList()
    private var addPartyRecipientDetailsList: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
    private val fillAndSignList = mutableListOf<String>()
    private val authenticationList = mutableListOf<String>()
    private val authenticationListForGroup = mutableListOf<String>()
    private val recipientsList = mutableListOf<String>()
    private var recipientData: ArrayList<Recepients> = ArrayList()
    private val getAllPartyList = mutableListOf<String>()
    private val partyIdList = ArrayList<TemplatePartyPermission>()
    private val getAllEmailGroupList = ArrayList<GetAllEmailGroupsData>()
    private var temPreferenceManager: TemPreferenceManager? = null
    private var userFirstName: String = ""
    private var userLastName: String = ""
    private var userEmail: String = ""
    private var userNumber: String = ""
    private var fromPrepareDoc: String = ""
    private var envolopePersonInPersonEmail: String = ""
    private var dataposition: Int = -1
    private var partySequence: Int = 0
    private var isAddNewPartySelectThisPerson: Boolean = false
    private var inPersonEnable: Boolean = false
    private var signInSequence: Boolean = false
    private val existingSignerAdapter = ExistingSignerAdapter(this)
    private var args: Bundle? = null
    private var selectedDocList: ArrayList<FilePathModel> = ArrayList()
    lateinit var adapter: AddSignerEmailAdapter
    private val templatesViewModel by viewModel<TemplatesViewModel>()
    private lateinit var textViewPersonInPersonSigning: TextView
    private lateinit var editTextPersonFirstName: EditText
    private lateinit var editTextPersonLastName: EditText
    private lateinit var editTextPersonEmail: EditText
    private lateinit var editTextPersonMobileNumber: EditText
    private lateinit var editTextCountryCode: CountryCodePicker
    private var bottomEmailsGroupDialog: Dialog? = null
    private val arrayTemplateIds = ArrayList<Int>()
    private val partiesList = ArrayList<Parties>()
    private val mergeData = ArrayList<TemplatePartyPermission>()
    private var tempPosition: Int = -1
    private var defaultTemplatePartyCount: Int = 0
    private var globalAuthtication: String = "No Authentication"

    private var globalPermission: String = "Fill Out Fields and Sign"
    private var showRecipientPw: PopupWindow? = null

    //    private var globalPermission: String = "CC/View Only"
    override fun getLayoutRes(): Int = R.layout.add_signer_fragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adapter = AddSignerEmailAdapter(this, preferenceManager, requireContext())
        if (arguments != null) {
            args = arguments
            selectedDocList = args!!.getParcelableArrayList("SelectedFileList")!!
            if (args!!.containsKey("SelectedSignerList")) {
                addPartyRecipientDetailsList.clear()
                addPartyRecipientDetailsList = args!!.getParcelableArrayList("SelectedSignerList")!!
                partySequence = addPartyRecipientDetailsList.size
            }
            if (args!!.containsKey("CommonAddedFieldList")) {
                commonAddedFieldList.clear()
                commonAddedFieldList = args!!.getParcelableArrayList("CommonAddedFieldList")!!
                partySequence = addPartyRecipientDetailsList.size
            }
        }

        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        if (netInfo != null) {
            if (netInfo.isConnected) {
                showProgressDialog()
                viewModel.getAllPartyEmails(preferenceManager.getEsignToken()!!)
//                viewModel.getAllRecipients(preferenceManager.getEsignToken()!!)
//                viewModel.getTokenInfo(preferenceManager.getEsignToken()!!)
//                viewModel.getAllEmailsGroups(preferenceManager.getEsignToken()!!)
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            showAlert(resources.getString(R.string.internet_error))
        }

    }

    override fun onResume() {
        super.onResume()
        if (args != null) {
            if (binding.toolbarLayoutSecond!!.isVisible && !args!!.getString("FromPrepareDoc")
                    .equals("FromPrepareDoc")
            ) {
                fromPrepareDoc = args!!.getString("FromPrepareDoc")!!
                binding.toolbarLayout.doVisible()
                binding.toolbarLayoutSecond!!.doGone()
            }
        }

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
        viewModel.getAllPartyEmailData.observe(this) {
            if (it != null) {
                viewModel.getAllRecipients(preferenceManager.getEsignToken()!!)
                for (item in it.usersList)
                    getAllPartyList.add(item.emailId)
            }
        }
        viewModel.getAllRecipientsData.observe(this) {
            if (it != null) {
                viewModel.getTokenInfo(preferenceManager.getEsignToken()!!)
                for (item in it.recepients_list) {
                    recipientData.add(item)
                    recipientsList.add(item.emailId)
                }
                if (recipientData.size > 0) {
                    existingSignerAdapter.setList(recipientData)
                    binding.existingSignerList!!.adapter = existingSignerAdapter
                    ViewCompat.setNestedScrollingEnabled(binding.existingSignerList!!, true)
                    //binding.existingSignerList!!.setHasFixedSize(true)
                }
            }
            if (recipientData.size > 0) {
                setPartyData()
            }
        }
        viewModel.getAllEmailGroupsData.observe(this) {
            hideProgressDialog()
            if (it != null) {
                getAllEmailGroupList.add(it)
            }
        }
        viewModel.createNewPartyData.observe(this) {
            if (it.partyAdded.emailId.contains("in-person-signer")) {
                binding.enableInPersonSignningSwitch.isChecked = true
                preferenceManager.setInPersonSignning(true)
            }
            if (tempPosition != -1) {

                if (!isPartyAdded(it.partyAdded.emailId)) {

                    partySequence = tempPosition + 1
                    val addPartyRecipientDetailsModel = createPartyDataForNewParty(it, true)

                    updateReciepient(addPartyRecipientDetailsModel)
                    tempPosition = -1
                }
            } else {
                if (!isPartyAdded(it.partyAdded.emailId)) {
                    partySequence = addPartyRecipientDetailsList.size + 1
                    val addPartyRecipientDetailsModel = createPartyDataForNewParty(it, false)
                    adddReciepient(addPartyRecipientDetailsModel)
                }
            }
            //showToast(it.result)
        }

        viewModel.getTokenInfoData.observe(this) {
            if (it != null) {
                viewModel.getAllEmailsGroups(preferenceManager.getEsignToken()!!)
                setUpAuthenticationTypeList(it)
                preferenceManager.setEmail(it.user_email)

                preferenceManager.setName("${it.first_name} ${it.last_name}")
            }
        }
        templatesViewModel.objects.observe(this) {
            if (it != null) {
                if (it.result == "success") {
                    val bundle = Bundle()
                    //bundle.putIntegerArrayList("arrayTemplateIds", arrayTemplateIds)
                    temPreferenceManager!!.saveTemplateIdsArrayList(
                        arrayTemplateIds,
                        "arrayTemplateIds"
                    )
                    bundle.putParcelableArrayList(
                        "SelectedSignerList",
                        addPartyRecipientDetailsList
                    )
                    if (isGroupAddedGlobal && !preferenceManager.isAllowOnePersonToSign()) {
                        showAlert(getString(R.string.allowOnlyOnePersonBulkSending))
                    } else {
                        findNavController().navigate(
                            R.id.action_addSignerFragment_to_sendDocumentFragment,
                            bundle
                        )
                    }

                } else {
                    showAlert("Something went wrong")
                }
            }
        }
    }

    private fun updateReciepient(addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel) {
        addPartyRecipientDetailsList[tempPosition] = addPartyRecipientDetailsModel
        adapter.setList(addPartyRecipientDetailsList, recipientData)
        adapter.notifyDataSetChanged()
        binding.addSignerEmailRecyclerView.doVisible()
        binding.noSignerAddedTv!!.doGone()
        binding.addSignerEmailRecyclerView.adapter = adapter


    }

    private fun adddReciepient(addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel) {
        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
        adapter.setList(addPartyRecipientDetailsList, recipientData)
        adapter.notifyDataSetChanged()
        binding.addSignerEmailRecyclerView.doVisible()
        binding.noSignerAddedTv!!.doGone()
        binding.addSignerEmailRecyclerView.adapter = adapter

    }

    private fun setUpAuthenticationTypeList(it: GetTokenInfoData) {
        authenticationList.add(0, "No Authentication")
        if (it.companyDetails.allFeatures.contains("Authentication via SMS")) {
            authenticationList.add("SMS Document Link")
        }
        if (it.companyDetails.allFeatures.contains("Authentication Via Email")) {
            authenticationList.add("Email Two-Factor Authentication")
        }
        if (it.companyDetails.allFeatures.contains("2FA Via Authy")) {
            authenticationList.add("Mobile Two-Factor Authentication")
            authenticationList.add("Phone Two-Factor Authentication")
        }
        if (it.companyDetails.allFeatures.contains("Knowledge Based Authentication")) {
            authenticationList.add("Knowledge Based Authentication")
        }
        if (it.companyDetails.allFeatures.contains("Bulk Send")) {
            preferenceManager.setEmailGroup(true)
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
        preferenceManager.setGlobalAuthenticationLevel("No Authentication")
        temPreferenceManager = TemPreferenceManager(requireContext())
        val currentBackStackEntry = findNavController().currentBackStackEntry
        val savedStateHandle = currentBackStackEntry?.savedStateHandle
        savedStateHandle?.getLiveData<Contact>(RESULT_FROM_FRAGMENT_CONTACTLIST)
            ?.observe(currentBackStackEntry, Observer { result ->
                if (result != null) {
                    if (preferenceManager.isIsAddContactSheetOpen()) {
                        getContactDetails(result)
                        preferenceManager.setIsAddContactSheetOpen(false)
                    }
                }
            })
        setUpSecondToolbar()
        if (preferenceManager.getFromTemplate()
                .equals("TemplatesListForMoreSelectionFragment") || preferenceManager.getFromTemplate()
                .equals("FromTemplate")
        ) {
            mergeData.clear()
            arrayTemplateIds.clear()
            //addPartyRecipientDetailsList.clear()
            val list = temPreferenceManager!!.getArrayList("DownloadedTemplateList")
            binding.titleTv!!.text = getString(R.string._2_3_assign_recipient)
            binding.editTextEmailAddress.hint = getString(R.string.enter_name_email)
            for (itemParent in list) {
                arrayTemplateIds.add(itemParent.templateId!!)
                partyIdList.clear()
                for (item in itemParent.templatePartyPermissions) {
                    val templatePartyPermission = TemplatePartyPermission(
                        item.partyId,
                        item.partySequence,
                        item.templateId,
                        item.templatePermissions,
                        item.template_party_id
                    )
                    partyIdList.add(templatePartyPermission)
                }

            }
            val zeroIds = ArrayList<TemplatePartyPermission>()
            val nonZerosIds = ArrayList<TemplatePartyPermission>()
            val nonZerosUniqueIds = ArrayList<TemplatePartyPermission>()
            zeroIds.clear()
            nonZerosIds.clear()
            nonZerosUniqueIds.clear()
            for (patryIds in partyIdList) {

                if (patryIds.partyId == 0) {
                    zeroIds.add(patryIds)
                } else {

                    nonZerosIds.add(patryIds)
                }
            }


            for (uniqueId in nonZerosIds) {
                if (!nonZerosUniqueIds.contains(uniqueId)) {
                    nonZerosUniqueIds.add(uniqueId)
                }
            }
            val arrayValues = ArrayList<ArrayList<TemplatePartyPermission>>()
            arrayTemplateIds.forEachIndexed { index, item ->
                val arrayPartyDetails = ArrayList<TemplatePartyPermission>()

                for (partyDetails in zeroIds) {
                    if (item == partyDetails.templateId) {
                        arrayPartyDetails.add(partyDetails)
                    }
                }
                arrayValues.add(index, arrayPartyDetails)
            }

            var valueCount = 0
            var arrayValuesFinal = ArrayList<TemplatePartyPermission>()
            for (valueItem in arrayValues) {
                if (valueCount < valueItem.size) {
                    valueCount = valueItem.size
                    arrayValuesFinal = valueItem
                }
            }

            val arrayUniqueIdsData = nonZerosUniqueIds.distinctBy { it.partyId }
            mergeData.addAll(arrayUniqueIdsData)
            mergeData.addAll(arrayValuesFinal)
            defaultTemplatePartyCount = mergeData.size
        } else if (preferenceManager.getDocumentType().equals("TemplateCreated")
        ) {
            mergeData.clear()
            arrayTemplateIds.clear()
            //addPartyRecipientDetailsList.clear()
            val list = temPreferenceManager!!.getArrayList("DownloadedTemplateList")
            binding.titleTv!!.text = getString(R.string._2_3_assign_recipient)
            binding.editTextEmailAddress.hint = getString(R.string.enter_name_email)
            for (itemParent in list) {
                arrayTemplateIds.add(itemParent.templateId!!)
                partyIdList.clear()
                for (item in itemParent.templatePartyPermissions) {
                    val templatePartyPermission = TemplatePartyPermission(
                        item.partyId,
                        item.partySequence,
                        item.templateId,
                        item.templatePermissions,
                        item.template_party_id
                    )
                    partyIdList.add(templatePartyPermission)
                }

            }
            val zeroIds = ArrayList<TemplatePartyPermission>()
            val nonZerosIds = ArrayList<TemplatePartyPermission>()
            val nonZerosUniqueIds = ArrayList<TemplatePartyPermission>()
            zeroIds.clear()
            nonZerosIds.clear()
            nonZerosUniqueIds.clear()
            for (patryIds in partyIdList) {

                if (patryIds.partyId == 0) {
                    zeroIds.add(patryIds)
                } else {

                    nonZerosIds.add(patryIds)
                }
            }


            for (uniqueId in nonZerosIds) {
                if (!nonZerosUniqueIds.contains(uniqueId)) {
                    nonZerosUniqueIds.add(uniqueId)
                }
            }
            val arrayValues = ArrayList<ArrayList<TemplatePartyPermission>>()
            arrayTemplateIds.forEachIndexed { index, item ->
                val arrayPartyDetails = ArrayList<TemplatePartyPermission>()

                for (partyDetails in zeroIds) {
                    if (item == partyDetails.templateId) {
                        arrayPartyDetails.add(partyDetails)
                    }
                }
                arrayValues.add(index, arrayPartyDetails)
            }

            var valueCount = 0
            var arrayValuesFinal = ArrayList<TemplatePartyPermission>()
            for (valueItem in arrayValues) {
                if (valueCount < valueItem.size) {
                    valueCount = valueItem.size
                    arrayValuesFinal = valueItem
                }
            }

            val arrayUniqueIdsData = nonZerosUniqueIds.distinctBy { it.partyId }
            mergeData.addAll(arrayUniqueIdsData)
            mergeData.addAll(arrayValuesFinal)
            defaultTemplatePartyCount = mergeData.size
        } else if (preferenceManager.isForDraft()) {
            addPartyRecipientDetailsList.clear()
            val list = temPreferenceManager!!.getDraftDocumentDataList("DraftDocumentDetails")
            Log.e("", "")
            preferenceManager.setInPersonSignning(list.folder.inPersonSignable)
            preferenceManager.setEnforceSigningSequence(list.folder.enforceSignWorkflow)
            globalAuthtication =
                getAuthenticationLevelValue(list.folder.envelopeAuthenticationLevel)
            val isAllowSingleSignerInBulk = list.folder.allowSingleSignerInBulk as? Boolean
            val emailGroupID = list.emailGroupId as? Int
            val bulkID = list.folder.bulkId as? Int

            if (preferenceManager.isInPersonSignning()) {
                binding.enableInPersonSignningSwitch.isChecked = true
            }
            if (preferenceManager.isEnforceSigningSequence()) {
                binding.enforceSigningSeqSwitchBtn.isChecked = true
            }

            binding.authencationList.text = globalAuthtication
            for (item in list.folder.folderRecipientParties) {
                val emailId = item.partyDetails.emailId
                var isGroup = false
                if (emailGroupID!! > 0 && emailId.contains(bulkID.toString())) {
                    isGroup = true
                }
                val partyId = item.partyDetails.partyId
                val shareMode = item.sharingMode
                var isInPersion = false
                var inperSionEmailID = preferenceManager.getEmail()

                if (shareMode == "in-person") {
                    isInPersion = true
                    inperSionEmailID = getInpersionEmail(partyId.toString(), list)
                }
                val partydata = AddPartyRecipientDetailsModel(
                    "${item.partyDetails.firstName} ${item.partyDetails.lastName}",
                    item.partyDetails.emailId,
                    item.partyDetails.partyId.toString(),
                    getPermissionLevelValue(item.contractPermissions),
                    false,
                    false,
                    item.signerNameUpdated,
                    isInPersion,
                    inperSionEmailID,
                    item.partySequence,
                    isGroup,
                    getAuthenticationLevelValue(item.signerAuthenticationLevel),
                    "",
                    "0",
                    emailGroupID.toString(),
                    item.dialingCode,
                    "0")

                addPartyRecipientDetailsList.add(partydata)
            }
        }
        setUpAccessList()
        if (addPartyRecipientDetailsList.size > 0) {
            adapter.setList(addPartyRecipientDetailsList, recipientData)
            adapter.notifyDataSetChanged()
            binding.addSignerEmailRecyclerView.doVisible()
            binding.noSignerAddedTv!!.doGone()
            binding.addSignerEmailRecyclerView.adapter = adapter

        }

        if (recipientData.size > 0) {
            existingSignerAdapter.setList(recipientData)
            binding.existingSignerList!!.adapter = existingSignerAdapter
            ViewCompat.setNestedScrollingEnabled(binding.existingSignerList!!, true)
        }
        authenticationListForGroup.add("No Authentication")
        authenticationListForGroup.add("SMS Document Link")
        setListener()
        setItemTouchHelper()
    }

    private fun getInpersionEmail(partyId: String, list: GetDocumentsDraftData): String {
        var emailId = ""
        val listHostparties = list.hostparties
        if (listHostparties.size > 0) {
            val allKeys = listHostparties.keys
            if (allKeys.contains(partyId)) {
                val partydetails = listHostparties.getValue(partyId) as LinkedTreeMap<String, Any>
                emailId = partydetails.getValue("emailId") as String
            }
        }
        return emailId

    }


    private fun setPartyData() {
        // addPartyRecipientDetailsList.clear()
        mergeData.forEachIndexed { index, party ->
            if (party.partyId == 0) {
                partySequence = addPartyRecipientDetailsList.size + 1
                val addPartyRecipientDetailsModel = AddPartyRecipientDetailsModel(
                    "",
                    "",
                    "0",
                    validatePartyType(false),
                    false,
                    false,
                    false,
                    preferenceManager.isInPersonSignning(),
                    if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
                    partySequence,
                    false,
                    globalAuthtication,
                    "",
                    "",
                    "",
                    "",
                    ""
                )

                addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
            } else {
                for (recipient in recipientData) {
                    if (recipient.partyId == party.partyId) {
                        partySequence = index + 1
                        val addPartyRecipientDetailsModel = AddPartyRecipientDetailsModel(
                            "${recipient.firstName} ${recipient.lastName}",
                            recipient.emailId,
                            recipient.partyId.toString(),
                            party.templatePermissions,
                            false,
                            false,
                            false,
                            preferenceManager.isInPersonSignning(),
                            if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
                            partySequence,
                            false,
                            recipient.authenticationLevel,
                            "",
                            "${recipient.dialingCode}${recipient.mobileNumber}",
                            "",
                            recipient.dialingCode,
                            recipient.mobileNumber
                        )

                        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
                    }
                }
            }
        }

        if (mergeData.size > 0) {
            adapter.setList(addPartyRecipientDetailsList, recipientData)
            adapter.notifyDataSetChanged()
            binding.addSignerEmailRecyclerView.doVisible()
            binding.noSignerAddedTv!!.doGone()
            binding.addSignerEmailRecyclerView.adapter = adapter
        }
    }

    private fun setUpSecondToolbar() {
        binding.addSignerEmailRecyclerView.isNestedScrollingEnabled = false
        if (args != null) {
            if (args!!.getString("FromPrepareDoc").equals("FromPrepareDoc")) {
                fromPrepareDoc = args!!.getString("FromPrepareDoc")!!
                binding.toolbarLayout.doInvisible()
                binding.toolbarLayoutSecond!!.doVisible()
            } else {
                binding.toolbarLayout.doVisible()
                binding.toolbarLayoutSecond!!.doGone()
            }
        }
    }

    var isGroupAddedGlobal = false
    private fun setUpAccessList() {
        fillAndSignList.clear()

        fillAndSignList.add("Fill Out Fields and Sign")
        fillAndSignList.add("Fill Out Fields Only")
        fillAndSignList.add("CC/View Only")
        fillAndSignList.add("Edit and Sign")

        binding.enforceSigningSeqSwitchBtn.isChecked = preferenceManager.isEnforceSigningSequence()


        if (preferenceManager.isInPersonSignning()) {
            binding.enableInPersonSignningSwitch.isChecked = true
            adapter.enablePersonSigning(true)
        } else {
            binding.enableInPersonSignningSwitch.isChecked = false
            adapter.enablePersonSigning(false)
        }
//        if(preferenceManager.getGlobalAuthenticationLevel()!!.isNotEmpty())
    }

    private fun getContactDetails(result: Contact) {
        if (result.displayNamePrimary != null && result.displayNamePrimary!!.length > 1) {

            val words = result.displayNamePrimary!!.split("\\s".toRegex()).toTypedArray()
            userFirstName = words[0]

            if (words.size > 1) {
                userLastName = words[1]
            }
        }
        if (result.emailList().isNotEmpty()) {
            if (result.emailList()[0].address != null && result.emailList()[0].address!!.length > 1) {

                userEmail = result.emailList()[0].address!!
            }
        }
        if (result.phoneList().isNotEmpty()) {

            val num = result.phoneList()[0].normalizedNumber
            userNumber = if (num!!.length > 10) {
                val startidx: Int = num.length - 10
                val getnumber: String = num.substring(startidx, num.length)
                getnumber
            } else {
                num
            }
        }
        showAddNewPartyDialog()
    }

    private fun setListener() {
        binding.addSignerEmailRecyclerView.isNestedScrollingEnabled = false
        if (authenticationList.size > 0) {

            binding.authencationList.text = globalAuthtication
        }
        binding.nextButton!!.setOnClickListener {


            if (addPartyRecipientDetailsList.size > 0) {


                for (group in addPartyRecipientDetailsList) {
                    if (group.IsGroup) {
                        isGroupAddedGlobal = true
                        break
                    }
                }

//                if (isGroupAddedGlobal && !preferenceManager.isAllowOnePersonToSign()) {
//                    showAlert(getString(R.string.allowOnlyOnePersonBulkSending))
//                }

                if (preferenceManager.getFromTemplate()
                        .equals("TemplatesListForMoreSelectionFragment") || preferenceManager.getFromTemplate()
                        .equals("FromTemplate")
                ) {
                    if (mergeData.size > addPartyRecipientDetailsList.size) {
                        showAlert(getString(R.string.please_add_all_parties))
                    } else if (!validatePartyId()) {
                        showAlert(getString(R.string.please_add_all_parties))
                    } else {
                        for (addedPartyItem in addPartyRecipientDetailsList) {
                            val parties = Parties(
                                addedPartyItem.name!!,
                                addedPartyItem.name!!,
                                addedPartyItem.emailId!!,
                                addedPartyItem.permission!!,
                                addedPartyItem.sequence!!
                            )
                            partiesList.add(parties)
                        }

                        templatesViewModel.validateSignField(partiesList, arrayTemplateIds)
                    }

                } else if (preferenceManager.getDocumentType().equals("TemplateCreated")
                ) {
                    if (mergeData.size > addPartyRecipientDetailsList.size) {
                        showAlert(getString(R.string.please_add_all_parties))
                    } else if (!validatePartyId()) {
                        showAlert(getString(R.string.please_add_all_parties))
                    } else {
                        for (addedPartyItem in addPartyRecipientDetailsList) {
                            val parties = Parties(
                                addedPartyItem.name!!,
                                addedPartyItem.name!!,
                                addedPartyItem.emailId!!,
                                addedPartyItem.permission!!,
                                addedPartyItem.sequence!!
                            )
                            partiesList.add(parties)
                        }

                        templatesViewModel.validateSignField(partiesList, arrayTemplateIds)
                    }

                } else {
                    val bundle = Bundle()
                    bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
                    bundle.putParcelableArrayList(
                        "SelectedSignerList",
                        addPartyRecipientDetailsList
                    )
                    if (isGroupAddedGlobal && !preferenceManager.isAllowOnePersonToSign()) {
                        showAlert(getString(R.string.allowOnlyOnePersonBulkSending))
//                        findNavController().navigate(
//                            R.id.action_addSignerFragment_to_prepareDocumentFragment,
//                            bundle
//                        )
                    } else {
                        findNavController().navigate(
                            R.id.action_addSignerFragment_to_prepareDocumentFragment,
                            bundle
                        )
                    }

                }


            } else {
                showAlert(getString(R.string.add_party_alert))

            }

        }

        binding.saveButton!!.setOnClickListener {

            val bundle = Bundle()
            bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
            bundle.putParcelableArrayList("SelectedSignerList", addPartyRecipientDetailsList)

            bundle.putParcelableArrayList("SelectedSignerList", addPartyRecipientDetailsList)
            if (fromPrepareDoc.isNotEmpty()) {
                bundle.putParcelableArrayList("CommonAddedFieldList",
                    commonAddedFieldList as ArrayList<Parcelable>)
            }
            findNavController().navigate(
                R.id.action_addSignerFragment_to_prepareDocumentFragment,
                bundle
            )
            findNavController().popBackStack(R.id.addSignerFragment, true)

        }
        binding.backImg.setOnClickListener {
            doBack()

        }
        binding.crossImg!!.setOnClickListener {
            doBack()

        }

        binding.authencationList.setOnClickListener {
            requireActivity().showListDialog(authenticationList, 101, this)

        }
        binding.addRecipientsBtn.setOnClickListener {
            showAddRecipientsDialog(getAllEmailGroupList)
            userEmail = ""
            userFirstName = ""
            userLastName = ""
            userNumber = ""

        }

        binding.enableInPersonSignningSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                inPersonEnable = isChecked
                preferenceManager.setInPersonSignning(isChecked)
                adapter.enablePersonSigning(isChecked)
            } else {
                inPersonEnable = isChecked
                preferenceManager.setInPersonSignning(isChecked)
                adapter.enablePersonSigning(isChecked)
            }


        }
        binding.enforceSigningSeqSwitchBtn.setOnCheckedChangeListener { _, isChecked ->
            signInSequence = isChecked
            if (isChecked) {

                adapter.enableEnforceSigningSeq(isChecked)
                preferenceManager.setEnforceSigningSequence(isChecked)
            } else {
                adapter.enableEnforceSigningSeq(isChecked)
                preferenceManager.setEnforceSigningSequence(isChecked)
            }


        }

        binding.searchView!!.threshold = 0


        binding.editTextEmailAddress.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                val inflater: LayoutInflater =
                    requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
                val view = inflater.inflate(R.layout.pop_up_recyclerview, null, false)
                showRecipientPw = PopupWindow(
                    view,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    false
                )
                showRecipientPw?.isOutsideTouchable = true
                showRecipientPw?.setBackgroundDrawable(ColorDrawable(Color.WHITE))
                showRecipientPw?.elevation = 10f

                val recyclerView: RecyclerView =
                    showRecipientPw?.contentView!!.findViewById(R.id.recyclerView)
                recyclerView.adapter = existingSignerAdapter
                existingSignerAdapter.setList(recipientData)

                showRecipientPw?.showAtLocation(
                    view,
                    Gravity.TOP,
                    binding.editTextEmailAddress.getLocationOnScreen().x,
                    binding.editTextEmailAddress.getLocationOnScreen().y - requireContext().dpToPx(
                        200
                    )
                )
                binding.editTextEmailAddress.requestFocus()
                if (s!!.isNotEmpty()) {
//                    binding.existingSignerList!!.doVisible()
                    filter(s.toString())
//                    //  requireActivity().showListDialog(recipientsList, 104, this)
                } else {
                    if (showRecipientPw!!.isShowing) {
                        showRecipientPw?.dismiss()
                    }
                    // binding.existingSignerList!!.doGone()
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }
        })
    }

    private fun filter(text: String) {

        val filteredlist: ArrayList<Recepients> = ArrayList()

        for (item in recipientData) {
            if (item.firstName.lowercase().contains(text.lowercase(Locale.getDefault()))
                || item.lastName.lowercase().contains(text.lowercase(Locale.getDefault()))

                || item.emailId.lowercase().contains(text.lowercase(Locale.getDefault()))
            ) {

                filteredlist.add(item)
            }

        }
        if (filteredlist.isEmpty()) {
            // showToast("No Data Found..")
        } else {

            existingSignerAdapter.filterList(filteredlist)
        }
    }

    private fun showAddRecipientsDialog(getAllEmailGroupList: ArrayList<GetAllEmailGroupsData>) {
        val bottomDialog = Dialog(requireContext(), R.style.BottomDialog)
        val contentView: View =
            LayoutInflater.from(requireContext())
                .inflate(R.layout.add_recipients_popup_layout, null)
        bottomDialog.setContentView(contentView)

        val meCardView: CardView = contentView.findViewById(R.id.meCardView)
        val newCardView: CardView = contentView.findViewById(R.id.newCardView)
        val groupCardView: CardView = contentView.findViewById(R.id.groupCardView)
        val crossImg: ImageView = contentView.findViewById(R.id.crossImg)

        if (preferenceManager.isEmailGroup()) {
            groupCardView.doVisible()
        } else {
            groupCardView.doGone()
        }
        meCardView.setOnClickListener {
            if (tempPosition != -1) {
                if (addPartyRecipientDetailsList.size > 0) {
                    if (!isPartyAdded(preferenceManager.getEmail()!!)) {
                        partySequence = tempPosition + 1
                        val addPartyRecipientDetailsModel = createPartyDataFromRecipientList(true)

                        addPartyRecipientDetailsList[tempPosition] = addPartyRecipientDetailsModel!!
                        adapter.setList(addPartyRecipientDetailsList, recipientData)
                        adapter.notifyDataSetChanged()
                        binding.addSignerEmailRecyclerView.doVisible()
                        binding.noSignerAddedTv!!.doGone()
                        binding.addSignerEmailRecyclerView.adapter = adapter
                    }
                } else {
                    partySequence = tempPosition + 1
                    val addPartyRecipientDetailsModel = createPartyDataFromRecipientList(false)
                    addPartyRecipientDetailsList[tempPosition] = addPartyRecipientDetailsModel!!
                    adapter.setList(addPartyRecipientDetailsList, recipientData)
                    adapter.notifyDataSetChanged()
                    binding.addSignerEmailRecyclerView.doVisible()
                    binding.noSignerAddedTv!!.doGone()
                    binding.addSignerEmailRecyclerView.adapter = adapter
                }
                tempPosition = -1
            } else {

                if (addPartyRecipientDetailsList.size > 0) {
                    if (!isPartyAdded(preferenceManager.getEmail()!!)) {
                        partySequence = addPartyRecipientDetailsList.size + 1
                        val addPartyRecipientDetailsModel = createPartyDataFromRecipientList(false)
                        addPartyDetailsToList(addPartyRecipientDetailsModel!!)
                    }
                } else {
                    partySequence = addPartyRecipientDetailsList.size + 1
                    val addPartyRecipientDetailsModel = createPartyDataFromRecipientList(false)
                    addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel!!)
                    adapter.setList(addPartyRecipientDetailsList, recipientData)
                    adapter.notifyDataSetChanged()
                    binding.addSignerEmailRecyclerView.doVisible()
                    binding.noSignerAddedTv!!.doGone()
                    binding.addSignerEmailRecyclerView.adapter = adapter

                }
            }
            bottomDialog.dismiss()
        }
        newCardView.setOnClickListener {
            showAddNewPartyDialog()
            bottomDialog.dismiss()
        }
        groupCardView.setOnClickListener {
            if (preferenceManager.isEmailGroup()) {
                showAddEmailsGroupDialog(getAllEmailGroupList)
                bottomDialog.dismiss()
            } else {
                showToast("")
            }
        }
        crossImg.setOnClickListener {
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

    private fun createPartyDataFromRecipientList(b: Boolean): AddPartyRecipientDetailsModel? {

        if (recipientData.size > 0) {
            val partyDetail: Recepients =
                recipientData.firstOrNull { it.emailId == preferenceManager.getEmail() } as Recepients
            val addPartyRecipientDetailsModel =
                AddPartyRecipientDetailsModel(
                    "${partyDetail.firstName} ${partyDetail.lastName}",
                    partyDetail.emailId,
                    partyDetail.partyId.toString(),
                    validatePartyType(b),
                    false,
                    false,
                    false,
                    preferenceManager.isInPersonSignning(),
                    preferenceManager.getEmail(),
                    partySequence,
                    false,
                    globalAuthtication,
                    "",
                    "${partyDetail.dialingCode}${partyDetail.mobileNumber}",
                    "",
                    partyDetail.dialingCode,
                    if (partyDetail.mobileNumber == null) "0" else partyDetail.mobileNumber
                )
            return addPartyRecipientDetailsModel
        }
        return null
    }

    private fun createPartyDataFromAdapterItem(
        adapterPosition: Recepients,
        b: Boolean,
    ): AddPartyRecipientDetailsModel {

        return AddPartyRecipientDetailsModel(
            "${adapterPosition.firstName} ${adapterPosition.lastName}",
            adapterPosition.emailId,
            adapterPosition.partyId.toString(),
            validatePartyType(b),
            false,
            false,
            false,
            preferenceManager.isInPersonSignning(),
            preferenceManager.getEmail(),
            partySequence,
            false,
            globalAuthtication,
            "",
            "${adapterPosition.dialingCode}${adapterPosition.mobileNumber}",
            "",
            adapterPosition.dialingCode,
            if (adapterPosition.mobileNumber == null) "0" else adapterPosition.mobileNumber
        )
    }

    private fun createPartyDataForNewParty(
        it: CreateNewPartyData,
        b: Boolean,
    ): AddPartyRecipientDetailsModel {

        return AddPartyRecipientDetailsModel(
            "${it.partyAdded.firstName} ${it.partyAdded.lastName}",
            it.partyAdded.emailId,
            it.partyId.toString(),
            validatePartyType(b),
            false,
            false,
            false,
            preferenceManager.isInPersonSignning(),
            preferenceManager.getEmail(),
            partySequence,
            false,
            globalAuthtication,
            "",
            "${editTextCountryCode.selectedCountryCode}${editTextPersonMobileNumber.text}",
            "",
            it.partyAdded.dialingCode,
            if (it.partyAdded.mobileNumber == null) "0" else it.partyAdded.mobileNumber
        )
    }

    private fun addPartyDetailsToList(addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel) {
        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
        adapter.setList(addPartyRecipientDetailsList, recipientData)
        adapter.notifyDataSetChanged()
        binding.addSignerEmailRecyclerView.doVisible()
        binding.noSignerAddedTv!!.doGone()
        binding.addSignerEmailRecyclerView.adapter = adapter
    }


    private fun showAddNewPartyDialog() {
        val bottomDialog = Dialog(requireContext(), R.style.BottomDialog)
        val contentView: View = LayoutInflater.from(requireContext())
            .inflate(R.layout.add_party_to_envolope_popup_layout, null)
        bottomDialog.setContentView(contentView)
        val crossImg: ImageView = contentView.findViewById(R.id.crossImg)
        val addContactTv: TextView = contentView.findViewById(R.id.addContactTv)
        val inPersonSigningTitleTv: TextView =
            contentView.findViewById(R.id.inPersonSigningTitleTv)
        textViewPersonInPersonSigning =
            contentView.findViewById(R.id.textViewPersonInPersonSigning)
        editTextPersonFirstName = contentView.findViewById(R.id.editTextPersonFirstName)
        editTextPersonLastName = contentView.findViewById(R.id.editTextPersonLastName)
        editTextPersonEmail = contentView.findViewById(R.id.editTextPersonEmail)
        editTextPersonMobileNumber = contentView.findViewById(R.id.editTextPersonMobileNumber)
        editTextCountryCode = contentView.findViewById(R.id.editTextCountryCode)

        val addNewPartySelectThisPersonAsInCheckBox: CheckBox =
            contentView.findViewById(R.id.addNewPartySelectThisPersonAsInCheckBox)
        val addBtn: Button =
            contentView.findViewById(R.id.addBtn)


        if (preferenceManager.isInPersonSignning()) {
            isAddNewPartySelectThisPerson = true
            addNewPartySelectThisPersonAsInCheckBox.isChecked = true
            textViewPersonInPersonSigning.doVisible()
            textViewPersonInPersonSigning.text = preferenceManager.getEmail()
            editTextPersonEmail.hint = "Optional"
        } else {
            textViewPersonInPersonSigning.doGone()
            isAddNewPartySelectThisPerson = false
            addNewPartySelectThisPersonAsInCheckBox.isChecked = false
        }
        if (userFirstName.isNotEmpty()) {

            editTextPersonFirstName.setText(userFirstName)
            editTextPersonLastName.setText(userLastName)
            editTextPersonEmail.setText(userEmail)
            editTextPersonMobileNumber.setText(userNumber)

        }
        editTextCountryCode.textView_selectedCountry.text =
            editTextCountryCode.selectedCountryCode

        validator = ValidatorBuilder()
            .addField(
                editTextPersonFirstName,
                { s -> s.editTextValidator() },
                getString(R.string.please_enter_text)
            )
            .addField(
                editTextPersonLastName,
                { s -> s.editTextValidator() },
                getString(R.string.please_enter_text)
            )
        validator1 = ValidatorBuilder().addField(
            editTextPersonEmail,
            { s -> s.editTextValidator() },
            getString(R.string.please_enter_text)
        ).addField(
            editTextPersonEmail,
            { s -> s.emailValidator() },
            getString(R.string.please_enter_valid_email)
        )

        addNewPartySelectThisPersonAsInCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                isAddNewPartySelectThisPerson = isChecked
                textViewPersonInPersonSigning.doVisible()
                inPersonSigningTitleTv.doVisible()
                editTextPersonEmail.hint = "Optional"
            } else {
                textViewPersonInPersonSigning.doGone()
                inPersonSigningTitleTv.doGone()
                textViewPersonInPersonSigning.text = ""
                isAddNewPartySelectThisPerson = isChecked
                editTextPersonEmail.hint = "Required"
            }
        }
        textViewPersonInPersonSigning.setOnClickListener {
            requireActivity().showListDialog(getAllPartyList, 106, this)
        }

        addBtn.setOnClickListener {
//            if (editTextPersonEmail.text.toString().emailValidator()) {
//
//            } else {
//                userEmail = editTextPersonEmail.text.toString()
//            }
            if (isAddNewPartySelectThisPerson) {
                if (validator.validate()) {
                    if (envolopePersonInPersonEmail.isNotEmpty()) {
                        viewModel.createNewPartyId(
                            false,
                            isAddNewPartySelectThisPerson,
                            "+${editTextCountryCode.selectedCountryCode}",
                            editTextPersonFirstName.text.toString(),
                            editTextPersonLastName.text.toString(),
                            textViewPersonInPersonSigning.getString(),
                            editTextPersonEmail.text.toString(),
                            editTextPersonMobileNumber.text.toString()
                        )
                        bottomDialog.dismiss()
                    } else {
                        showAlert(getString(R.string.select_in_person_signer_email_alert))
                        //showToast("Select in-person-signer email")
                    }
                }
            } else {
                if (validator.validate() && validator1.validate()) {
                    viewModel.createNewPartyId(
                        false,
                        false,
                        "+${editTextCountryCode.selectedCountryCode}",
                        editTextPersonFirstName.text.toString(),
                        editTextPersonLastName.text.toString(),
                        "",
                        editTextPersonEmail.text.toString(),
                        editTextPersonMobileNumber.text.toString()
                    )
                    bottomDialog.dismiss()
                }
            }
        }

        addContactTv.setOnClickListener {
            changeFragment()
            bottomDialog.dismiss()
        }

        crossImg.setOnClickListener {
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

    private fun showAddEmailsGroupDialog(getAllEmailGroupList: ArrayList<GetAllEmailGroupsData>) {
        bottomEmailsGroupDialog = Dialog(requireContext(), R.style.BottomDialog)
        val contentView: View = LayoutInflater.from(requireContext())
            .inflate(R.layout.add_email_group_popup_layout, null)
        bottomEmailsGroupDialog!!.setContentView(contentView)
        val allEmailGroupsRecyclerView: RecyclerView =
            contentView.findViewById(R.id.allEmailGroupsRecyclerView)

        val crossImg: ImageView = contentView.findViewById(R.id.crossImg)

        val adapter = GetAllEmailsGroupAdapter(this)
        adapter.setList(getAllEmailGroupList[0].allEmailGroups)
        allEmailGroupsRecyclerView.adapter = adapter

        crossImg.setOnClickListener {
            bottomEmailsGroupDialog!!.dismiss()
        }
        val layoutParams = contentView.layoutParams
        layoutParams.width = requireContext().resources.displayMetrics.widthPixels
        contentView.layoutParams = layoutParams
        bottomEmailsGroupDialog!!.window!!.setGravity(Gravity.BOTTOM)
        bottomEmailsGroupDialog!!.setCanceledOnTouchOutside(true)
        bottomEmailsGroupDialog!!.window!!.setWindowAnimations(R.style.BottomDialog_Animation)
        bottomEmailsGroupDialog!!.show()
    }

    private fun changeFragment() {
        findNavController().navigate(R.id.action_addSignerFragment_to_phoneBookUserFragment)
    }

    override fun onItemSelected(position: Int, item: String, dialogId: Int) {

        if (dialogId == 101) {

            globalAuthtication = item
            preferenceManager.setGlobalAuthenticationLevel(item)
            adapter.enableAuthentication(true, item)
            binding.authencationList.text = item
            updateAddedPartyAuthtication(item)
        }
        if (dialogId == 102) {

            val localPartyRecipientDetailsModel: AddPartyRecipientDetailsModel =
                addPartyRecipientDetailsList[dataposition]

            localPartyRecipientDetailsModel.permission = item
            addPartyRecipientDetailsList[dataposition] = localPartyRecipientDetailsModel


            adapter.fillAndSignData(dataposition, item)
            //adapter.notifyItemChanged(dataposition)
        }
        if (dialogId == 103) {

            val localPartyRecipientDetailsModel: AddPartyRecipientDetailsModel =
                addPartyRecipientDetailsList[dataposition]

            localPartyRecipientDetailsModel.typeOfAuthentication = item
            addPartyRecipientDetailsList[dataposition] = localPartyRecipientDetailsModel

            adapter.authenticationData(dataposition, item)
            //adapter.notifyItemChanged(dataposition)

        }
        if (dialogId == 105) {
            val localPartyRecipientDetailsModel: AddPartyRecipientDetailsModel =
                addPartyRecipientDetailsList[dataposition]

            localPartyRecipientDetailsModel.inPersonSignerEmail = item
            addPartyRecipientDetailsList[dataposition] = localPartyRecipientDetailsModel

            adapter.changeRecipientData(dataposition, item)

        }
        if (dialogId == 106) {
            textViewPersonInPersonSigning.text = item
            envolopePersonInPersonEmail = item
        }
    }

    private fun updateAddedPartyAuthtication(typeofAuthtication: String) {

        addPartyRecipientDetailsList.forEachIndexed { index, item ->

            val adddedupdateRecipientDetail: AddPartyRecipientDetailsModel = item
            if (item.IsGroup) {
                adddedupdateRecipientDetail.typeOfAuthentication =
                    getEmailGroupAuthenticationType(typeofAuthtication)
            } else {
                adddedupdateRecipientDetail.typeOfAuthentication =
                    getAutonticationForMobileUser(typeofAuthtication,
                        item.mobileNumber!!)
            }
            addPartyRecipientDetailsList[index] = adddedupdateRecipientDetail
        }

        GlobalScope.launch(Dispatchers.Main) {
            adapter.notifyDataSetChanged()
        }
    }

    private fun getAutonticationForMobileUser(
        autonticatioType: String,
        mobileNumber: String,
    ): String {
        if (mobileNumber == "0" && (autonticatioType == "Mobile Two-Factor Authentication" || autonticatioType == "Phone Two-Factor Authentication")) {
            return "No Authentication"
        }
        return autonticatioType
    }

    override fun onDismiss(dialogId: Int) {
    }

    companion object {
        const val RESULT_FROM_FRAGMENT_CONTACTLIST = "RESULT_FROM_FRAGMENT_CONTACTLIST"
    }


    override fun onFillAndSignClick(adapterPosition: Int) {

        if (isUpdatePartyPermission(adapterPosition)) {
            dataposition = adapterPosition
            requireActivity().showListDialog(fillAndSignList, 102, this)
        }
    }

    override fun onAuthenticationClick(
        adapterPosition: Int,
        addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
    ) {
        dataposition = adapterPosition

        requireActivity().showListDialog(getAutonticationList
            (addPartyRecipientDetailsModel.IsGroup,
            addPartyRecipientDetailsModel.typeOfAuthentication!!,
            addPartyRecipientDetailsModel.mobileNumber!!), 103, this)

    }

    private fun getAutonticationList(
        isGroupType: Boolean,
        authonticationType: String,
        mobileNo: String,
    ): ArrayList<String> {
        val autonticatioList = ArrayList<String>()
        autonticatioList.add("No Authentication")

        if (authenticationList.contains("SMS Document Link")) {
            autonticatioList.add("SMS Document Link")
        }
        if (authenticationList.contains("Email Two-Factor Authentication") && !isGroupType) {
            autonticatioList.add("Email Two-Factor Authentication")
        }
        if (authenticationList.contains("Mobile Two-Factor Authentication") && !isGroupType && mobileNo != "0") {
            autonticatioList.add("Mobile Two-Factor Authentication")
        }
        if (authenticationList.contains("Phone Two-Factor Authentication") && !isGroupType && mobileNo != "0") {
            autonticatioList.add("Phone Two-Factor Authentication")
        }
        if (authenticationList.contains("Knowledge Based Authentication") && !isGroupType) {
            autonticatioList.add("Knowledge Based Authentication")
        }

        return autonticatioList
    }

    override fun onChangeRecipientClick(adapterPosition: Int) {
        dataposition = adapterPosition
        requireActivity().showListDialog(getAllPartyList, 105, this)
    }

    override fun onItemDelete(
        addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
        adapterPosition: Int,
    ) {
        hideKeyboard(binding.editTextEmailAddress)
        val partyDetail: AddPartyRecipientDetailsModel =
            addPartyRecipientDetailsList.get(adapterPosition)
        val isAssign = isFieldAssign(partyDetail.sequence as Int)
        if (!isAssign) {
            addPartyRecipientDetailsList.removeAt(adapterPosition)
            if (fromPrepareDoc == "FromPrepareDoc") {
                updateCreateDocumentFiledList(adapterPosition)
            }
            if (addPartyRecipientDetailsList.size == 0) {
                binding.noSignerAddedTv!!.doVisible()
                binding.addSignerEmailRecyclerView.doInvisible()
            }
            Handler(Looper.getMainLooper()).post {
                adapter.notifyDataSetChanged()
                updatePartySequence(adapterPosition)
            }

        } else {
            showAlert("Cannot remove party when fields are assigned to it")
        }
    }

    private fun updateCreateDocumentFiledList(Index: Int) {
        //val PartyDetails =
        var UpdateIndex: Int = Index
        for (i in Index until commonAddedFieldList.size) {
            val PartyDetails: AddPartyRecipientDetailsModel =
                addPartyRecipientDetailsList.get(UpdateIndex)
            val fieldClass: SaveFieldsDataModel = commonAddedFieldList[i]
            val partyResponsibleData: Properties =
                getFieldsTitlesDataForOtherInfo(
                    fieldClass.properties,
                    "Party Responsible"
                ) as Properties
            partyResponsibleData.value = PartyDetails.emailId!!
            partyResponsibleData.otherInfo = UpdateIndex
            UpdateIndex = UpdateIndex + 1
        }
    }

    private fun isFieldAssign(Index: Int): Boolean {
        var isAssign = false
        for (fieldDetail in commonAddedFieldList) {
            val fieldDataDetail: SaveFieldsDataModel = fieldDetail
            val partyResponsibleData: Properties =
                getFieldsTitlesDataForOtherInfo(
                    fieldDataDetail.properties,
                    "Party Responsible"
                ) as Properties

            val OtherInfo: Int = (partyResponsibleData.otherInfo as Int) + 1
            if (OtherInfo == Index) {
                isAssign = true
                break
            }
        }
        return isAssign
    }

    private fun updatePartySequence(adapterPosition: Int) {
        val arryLocalUpdate: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
        addPartyRecipientDetailsList.forEachIndexed { index, item ->
            val partyRecipientDetailsModel: AddPartyRecipientDetailsModel = item
            partyRecipientDetailsModel.sequence = index + 1
            partyRecipientDetailsModel.permission = validatePartyType(true)
            arryLocalUpdate.add(partyRecipientDetailsModel)
        }
        addPartyRecipientDetailsList.clear()
        addPartyRecipientDetailsList.addAll(arryLocalUpdate)
        partySequence = addPartyRecipientDetailsList.size
        adapter.notifyItemRemoved(adapterPosition)
        Log.e("", "")
    }


    override fun searchTemParty(s: CharSequence, adapterPosition: Int) {
        tempPosition = adapterPosition
        if (s.isNotEmpty()) {
            binding.existingSignerList!!.doVisible()
            filter(s.toString())
        } else {
            binding.existingSignerList!!.doGone()
        }
    }


    override fun searchTemPartyItemClick(adapterPosition: Recepients, itemPosition: Int) {
        tempPosition = itemPosition
        if (tempPosition != -1) {
            if (!isPartyAdded(adapterPosition.emailId)) {
                partySequence = tempPosition + 1
                val addPartyRecipientDetailsModel =
                    createPartyDataFromAdapterItem(adapterPosition, true)
                addPartyRecipientDetailsList[tempPosition] = addPartyRecipientDetailsModel
                adapter.notifyDataSetChanged()
                binding.addSignerEmailRecyclerView.adapter = adapter
                binding.existingSignerList!!.doGone()
                tempPosition = -1
            }
        } else {

            if (addPartyRecipientDetailsList.size > 0) {
                if (!isPartyAdded(adapterPosition.emailId)) {
                    partySequence = addPartyRecipientDetailsList.size + 1
                    val addPartyRecipientDetailsModel =
                        createPartyDataFromAdapterItem(adapterPosition, false)
                    adddReciepient(addPartyRecipientDetailsModel)
                }
            } else {
                partySequence = addPartyRecipientDetailsList.size + 1
                val addPartyRecipientDetailsModel =
                    createPartyDataFromAdapterItem(adapterPosition, false)
                adddReciepient(addPartyRecipientDetailsModel)
            }
        }
    }

    private fun isPartyAdded(emailId: String): Boolean {

        Log.e("", addPartyRecipientDetailsList.size.toString())

        Log.e("", "")

        val partyDetail: Boolean =
            addPartyRecipientDetailsList.firstOrNull { it.emailId == emailId } is AddPartyRecipientDetailsModel

        if (!partyDetail || preferenceManager.isEnforceSigningSequence()) {
            return false
        } else {
            showAlert(getString(R.string.enforce_alert_string))
            return true
        }
    }


    override fun addMoreRecipient(adapterPosition: Int) {
        tempPosition = adapterPosition

        showAddRecipientsDialog(getAllEmailGroupList)
    }

    override fun hidePopupWindow(adapterPosition: PopupWindow?) {
        // adapterPosition!!.dismiss()
    }

    override fun updateSignerName(
        addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
        adapterPosition: Int,
        isChecked: Boolean,
    ) {
        val localPartyRecipientDetailsModel: AddPartyRecipientDetailsModel =
            addPartyRecipientDetailsModel
        if (isChecked) {
            localPartyRecipientDetailsModel.isNameUpdate = isChecked

        } else {
            localPartyRecipientDetailsModel.isNameUpdate = isChecked
        }
        addPartyRecipientDetailsList[adapterPosition] = localPartyRecipientDetailsModel
    }

    override fun onGroupClick(positionData: AllEmailGroup) {

        var isGroupAdded = false
        for (group in addPartyRecipientDetailsList) {
            if (group.IsGroup) {
                isGroupAdded = true
                break
            }
        }
        if (/*preferenceManager.isEnforceSigningSequence() && */isGroupAdded) {
            bottomEmailsGroupDialog!!.dismiss()

            showAlert(getString(R.string.enforceSigningAddedGroupMessage))

        } else if (tempPosition != -1) {
            partySequence = tempPosition + 1
            val addPartyRecipientDetailsModel =
                AddPartyRecipientDetailsModel(
                    positionData.groupName,
                    "Email group for bulk",
                    positionData.groupId.toString(),
                    validatePartyType(true),
                    false,
                    false,
                    false,
                    preferenceManager.isInPersonSignning(),
                    if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
                    partySequence,
                    true,
                    getEmailGroupAuthenticationType(globalAuthtication),
                    "",
                    "",
                    "",
                    "",
                    ""
                )
            bottomEmailsGroupDialog!!.dismiss()
            updateReciepient(addPartyRecipientDetailsModel)
            tempPosition = -1
        } else {
            partySequence = addPartyRecipientDetailsList.size + 1
            val addPartyRecipientDetailsModel =
                AddPartyRecipientDetailsModel(
                    positionData.groupName,
                    "Email group for bulk",
                    positionData.groupId.toString(),
                    validatePartyType(false),
                    false,
                    false,
                    false,
                    preferenceManager.isInPersonSignning(),
                    if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
                    partySequence,
                    true,
                    getEmailGroupAuthenticationType(globalAuthtication),
                    "",
                    "",
                    "",
                    "",
                    ""
                )
            bottomEmailsGroupDialog!!.dismiss()
            adddReciepient(addPartyRecipientDetailsModel)


            //preferenceManager.setEmailGroupAdded(true)
        }
    }

    private fun getEmailGroupAuthenticationType(type: String): String {
        var outputType = "No Authentication"
        if (type == "SMS Document Link") {
            outputType = "SMS Document Link"
        }
        return outputType
    }

    private fun setItemTouchHelper() {


        ItemTouchHelper(object : ItemTouchHelper.Callback() {

            // the limit of swipe, same as the delete button in item 100dp
            private val limitScrollX = dipToPx(100f, requireContext())
            private var currentScrollX = 0
            private var currentScrollXWhenInActive = 0
            private var initXWhenInActive = 0f
            private var firstInActive = false

            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
            ): Int {
                val dragFlags = 0
                val swipeFlags = ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                return makeMovementFlags(dragFlags, swipeFlags)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder,
            ): Boolean {
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder): Float {
                return Integer.MAX_VALUE.toFloat()
            }

            override fun getSwipeEscapeVelocity(defaultValue: Float): Float {
                return Integer.MAX_VALUE.toFloat()
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean,
            ) {
                hideKeyboard(binding.editTextEmailAddress)
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {

                    if (dX == 0f) {
                        currentScrollX = viewHolder.itemView.scrollX
                        firstInActive = true
                    }

                    if (isCurrentlyActive) {
                        // swipe with finger

                        var scrollOffset = currentScrollX + (-dX).toInt()
                        if (scrollOffset > limitScrollX) {
                            scrollOffset = limitScrollX
                        } else if (scrollOffset < 0) {
                            scrollOffset = 0
                        }

                        viewHolder.itemView.scrollTo(scrollOffset, 0)

                    } else {

                        // swipe with auto animation
                        if (firstInActive) {
                            firstInActive = false
                            currentScrollXWhenInActive = viewHolder.itemView.scrollX
                            initXWhenInActive = dX
                        }

                        if (viewHolder.itemView.scrollX < limitScrollX) {
                            viewHolder.itemView.scrollTo(
                                (currentScrollXWhenInActive * dX / initXWhenInActive).toInt(),
                                0
                            )
                        }
                    }
                }
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
            ) {
                super.clearView(recyclerView, viewHolder)

                if (viewHolder.itemView.scrollX > limitScrollX) {
                    viewHolder.itemView.scrollTo(0, 0)
                } else if (viewHolder.itemView.scrollX < 0) {
                    viewHolder.itemView.scrollTo(0, 0)
                }
            }

            override fun onChildDrawOver(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder?,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean,
            ) {
                super.onChildDrawOver(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }

        }).apply {
            attachToRecyclerView(binding.addSignerEmailRecyclerView)
        }


    }

    override fun onExistingSignerClick(adapterPosition: Recepients) {
        if (showRecipientPw!!.isShowing) {
            showRecipientPw?.dismiss()
        }
        binding.editTextEmailAddress.setText("")
        requireContext().hideKeyboard(binding.editTextEmailAddress)
        if (tempPosition != -1) {

            if (!isPartyAdded(adapterPosition.emailId)) {
                partySequence = tempPosition + 1
                val addPartyRecipientDetailsModel =
                    createPartyDataFromAdapterItem(adapterPosition, true)
                addPartyRecipientDetailsList[tempPosition] = addPartyRecipientDetailsModel
                adapter.notifyDataSetChanged()
                binding.addSignerEmailRecyclerView.adapter = adapter
                binding.existingSignerList!!.doGone()
                tempPosition = -1
            }
        } else {

            if (addPartyRecipientDetailsList.size > 0) {
                if (!isPartyAdded(adapterPosition.emailId)) {
                    partySequence = addPartyRecipientDetailsList.size + 1
                    val addPartyRecipientDetailsModel =
                        createPartyDataFromAdapterItem(adapterPosition, false)
                    adddReciepient(addPartyRecipientDetailsModel)
                }
            } else {
                partySequence = addPartyRecipientDetailsList.size + 1
                val addPartyRecipientDetailsModel =
                    createPartyDataFromAdapterItem(adapterPosition, false)
                addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
                adapter.setList(addPartyRecipientDetailsList, recipientData)
                adapter.notifyDataSetChanged()
                binding.addSignerEmailRecyclerView.doVisible()
                binding.noSignerAddedTv!!.doGone()
                binding.addSignerEmailRecyclerView.adapter = adapter
            }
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
                preferenceManager.setTemplateId(0)
                preferenceManager.setSettingType("")

                preferenceManager.setUserId(0)
                // preferenceManager.setLoggedIn(false)
                preferenceManager.setFromSettingPage(false)
                val intent = Intent(requireContext(), AuthorizationActivity::class.java)
                startActivity(intent)
                requireActivity().finishAffinity()

            }
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    private fun dipToPx(dipValue: Float, context: Context): Int {
        return (dipValue * context.resources.displayMetrics.density).toInt()
    }

    fun <TemplatePartyPermission> add(
        element: ArrayList<TemplatePartyPermission>,
        partyIdList: ArrayList<TemplatePartyPermission>,
    ) {

        partyIdList.addAll(element).toString()


        Log.e("FinalList", partyIdList.toString())

    }

    private fun validatePartyId(): Boolean {
        var isValid = true
        if (addPartyRecipientDetailsList.size >= mergeData.size) {
            for (checkPartyId in addPartyRecipientDetailsList) {
                if (checkPartyId.partyId!!.toInt() == 0) {
                    isValid = false
                    break
                }
            }
        }
        return isValid
    }

    private fun validatePartyType(isUpdate: Boolean): String {

        if (preferenceManager.getFromTemplate().equals("TemplatesListForMoreSelectionFragment")
            || preferenceManager.getFromTemplate().equals("FromTemplate")
            || preferenceManager.getDocumentType().equals("TemplateCreated")
        ) {
            return if (addPartyRecipientDetailsList.size >= defaultTemplatePartyCount && !isUpdate) {
                "CC/View Only"
            } else {
                globalPermission
            }
        }
        return globalPermission
    }

    private fun isUpdatePartyPermission(tempPosition: Int): Boolean {

        if (preferenceManager.getFromTemplate().equals("TemplatesListForMoreSelectionFragment")
            || preferenceManager.getFromTemplate().equals("FromTemplate")
            || preferenceManager.getDocumentType().equals("TemplateCreated")
        ) {
            return tempPosition < defaultTemplatePartyCount
        }
        return true
    }
}


