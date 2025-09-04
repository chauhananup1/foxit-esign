package com.foxitesign.presentation.createDocuments.addsigner

import android.app.Dialog
import android.content.Context
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.util.Patterns
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddSignerForTemplateBinding
import com.foxitesign.presentation.createDocuments.addsigner.adapter.AddSignerEmailAdapter
import com.foxitesign.presentation.createDocuments.addsigner.adapter.ExistingSignerSecondAdapter
import com.foxitesign.presentation.createDocuments.addsigner.adapter.GetAllEmailsGroupAdapter
import com.foxitesign.presentation.models.AddPartyRecipientDetailsModel
import com.foxitesign.presentation.models.FilePathModel
import com.foxitesign.presentation.models.Properties
import com.foxitesign.presentation.models.SaveFieldsDataModel
import com.foxitesign.presentation.utils.getFieldsTitlesDataForOtherInfo
import com.foxitesign.presentation.utils.hideKeyboard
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
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.callbacks.ListDialogCallback
import xyz.utils.extensions.*
import xyz.utils.validator.ValidatorBuilder
import java.util.*


class AddSignerForTemplatesFragment : BaseFragment<AddSignerForTemplateBinding>(),
    AddSignerEmailAdapter.ViewClickListener,
//    ExistingSignerAdapter.ExistingSignerCallback,
    ExistingSignerSecondAdapter.ExistingSignerSecondCallback,
    GetAllEmailsGroupAdapter.GroupClickListener,
    ListDialogCallback {
    private lateinit var validator: ValidatorBuilder
    private lateinit var validator1: ValidatorBuilder
    private val preferenceManager: SharedPreferenceManager by inject()
    private val viewModel by viewModel<AddSignerViewModel>()
    private var addPartyRecipientDetailsList: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
    private val fillAndSignList = mutableListOf<String>()
    var commonAddedFieldList: ArrayList<SaveFieldsDataModel> = ArrayList()
    private var showRecipientPw: PopupWindow? = null
    private val recipientsList = mutableListOf<String>()
    private var recipientData: ArrayList<Recepients> = ArrayList()
    private val getAllPartyList = mutableListOf<String>()
    private val getAllEmailGroupList = ArrayList<GetAllEmailGroupsData>()
    private var globalAuthtication: String = "No Authentication"
    private var userFirstName: String = ""
    private var userLastName: String = ""
    private var userEmail: String = ""
    private var userNumber: String = ""
    private var partyAndRoleID: Int = 0
    private var partySequence: Int = 0
    private var partyAndRole: String = ""
    private var isAddNewPartySelectThisPerson: Boolean = false
    private val existingSignerAdapter = ExistingSignerSecondAdapter(this)
    private var args: Bundle? = null
    private var selectedDocList: ArrayList<FilePathModel> = ArrayList()

    private var dataposition: Int = -1
    lateinit var adapter: AddSignerEmailAdapter
    private lateinit var textViewPersonInPersonSigning: TextView
    private lateinit var editTextPersonFirstName: EditText
    private lateinit var editTextPersonLastName: EditText
    private lateinit var editTextPersonEmail: EditText
    private lateinit var editTextPersonMobileNumber: EditText
    private lateinit var editTextCountryCode: CountryCodePicker
    private var bottomEmailsGroupDialog: Dialog? = null
    private var envolopePersonInPersonEmail: String = ""
    override fun getLayoutRes(): Int = R.layout.add_signer_for_template


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        adapter = AddSignerEmailAdapter(this, preferenceManager, requireContext())
        args = arguments
        selectedDocList = args!!.getParcelableArrayList("SelectedFileList")!!
        if (args!!.containsKey("SelectedSignerList")) {
            addPartyRecipientDetailsList.clear()
            addPartyRecipientDetailsList = args!!.getParcelableArrayList("SelectedSignerList")!!
            partySequence = addPartyRecipientDetailsList.size
            partyAndRoleID = addPartyRecipientDetailsList.size
        }
        if (args!!.containsKey("CommonAddedFieldList")) {
            commonAddedFieldList.clear()
            commonAddedFieldList = args!!.getParcelableArrayList("CommonAddedFieldList")!!
            partySequence = addPartyRecipientDetailsList.size
            partyAndRoleID = addPartyRecipientDetailsList.size
        }

        val mgr =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = mgr.activeNetworkInfo

        if (netInfo != null) {
            if (netInfo.isConnected) {
                viewModel.getAllPartyEmails(preferenceManager.getEsignToken()!!)
                viewModel.getAllRecipients(preferenceManager.getEsignToken()!!)
                viewModel.getTokenInfo(preferenceManager.getEsignToken()!!)
                viewModel.getAllEmailsGroups(preferenceManager.getEsignToken()!!)
            } else {
                showAlert(resources.getString(R.string.internet_error))
            }
        } else {
            showAlert(resources.getString(R.string.internet_error))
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
            if (it) showProgressDialog() else hideProgressDialog()
        }
        viewModel.getAllPartyEmailData.observe(this) {
            if (it != null) {
                for (item in it.usersList)
                    getAllPartyList.add(item.emailId)
            }
        }
        viewModel.getAllRecipientsData.observe(this) {
            if (it != null) {
                for (item in it.recepients_list) {
                    recipientData.add(item)
                    recipientsList.add(item.emailId)
                }
                if (recipientData.size > 0) {
                    existingSignerAdapter.setList(recipientData)
                    binding.existingSignerList.adapter = existingSignerAdapter
                    binding.existingSignerList.setHasFixedSize(true)
                }
            }
        }
        viewModel.getAllEmailGroupsData.observe(this) {
            if (it != null) {
                getAllEmailGroupList.add(it)
            }
        }
        viewModel.createNewPartyData.observe(this) {

            if (!isPartyAdded(it.partyAdded.emailId)) {
                partySequence = addPartyRecipientDetailsList.size + 1
                val addPartyRecipientDetailsModel = createPartyDataForNewParty(it)
                adddReciepient(addPartyRecipientDetailsModel)
            }
        }

        viewModel.getTokenInfoData.observe(this) {
            if (it != null) {
                setUpAuthenticationTypeList(it)
                preferenceManager.setEmail(it.user_email)

                preferenceManager.setName("${it.first_name} ${it.last_name}")
            }
        }
    }


    private fun createPartyDataFromAdapterItem(adapterPosition: Recepients): AddPartyRecipientDetailsModel {

        return AddPartyRecipientDetailsModel(
            "${adapterPosition.firstName} ${adapterPosition.lastName}",
            adapterPosition.emailId,
            adapterPosition.partyId.toString(),
            globalPermission,
            false,
            false,
            false,
            preferenceManager.isInPersonSignning(),
            if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
            partySequence,
            false,
            globalAuthtication,
            "",
            "${adapterPosition.dialingCode}${adapterPosition.mobileNumber}",
            "",
            adapterPosition.dialingCode,
            adapterPosition.mobileNumber
        )
    }

    private fun createPartyDataForNewParty(it: CreateNewPartyData): AddPartyRecipientDetailsModel {

        return AddPartyRecipientDetailsModel(
            "${it.partyAdded.firstName} ${it.partyAdded.lastName}",
            it.partyAdded.emailId,
            it.partyId.toString(),
            globalPermission,
            false,
            false,
            false,
            preferenceManager.isInPersonSignning(),
            if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
            partySequence,
            false,
            globalAuthtication,
            "",
            "${editTextCountryCode.selectedCountryCode}${editTextPersonMobileNumber.text}",
            "",
            it.partyAdded.dialingCode,
            editTextPersonMobileNumber.text.toString()
        )
    }

    private fun adddReciepient(addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel) {
        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
        adapter.setList(addPartyRecipientDetailsList, recipientData)
        adapter.notifyDataSetChanged()
        binding.addSignerEmailRecyclerView.doVisible()
        binding.noSignerAddedTv.doGone()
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

        showSnackBar(message!!)

    }

    override fun onFragmentAttach(context: Context) {

    }

    override fun onViewReady(savedInstanceState: Bundle?) {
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
        if (args!!.getString("FromPrepareDoc").equals("FromPrepareDoc")) {
            binding.toolbarLayout.doInvisible()
            binding.toolbarLayoutSecond.doVisible()
        } else {
            binding.toolbarLayout.doVisible()
            binding.toolbarLayoutSecond.doGone()
        }
        fillAndSignList.clear()
        fillAndSignList.add("Fill Out Fields and Sign")
        fillAndSignList.add("Fill Out Fields Only")
        fillAndSignList.add("CC/View Only")
        fillAndSignList.add("Edit and Sign")

        if (addPartyRecipientDetailsList.size > 0) {
            adapter.setList(addPartyRecipientDetailsList, recipientData)
            adapter.notifyDataSetChanged()
            binding.addSignerEmailRecyclerView.doVisible()
            binding.noSignerAddedTv.doGone()
            binding.addSignerEmailRecyclerView.adapter = adapter
        }
        if (recipientData.size > 0) {
            existingSignerAdapter.setList(recipientData)
            binding.existingSignerList.adapter = existingSignerAdapter
            binding.existingSignerList.setHasFixedSize(true)
        }

        setListener()
        setItemTouchHelper()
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

    var isGroupAddedGlobal = false
    private fun setListener() {

        binding.nextButton.setOnClickListener {
            if (addPartyRecipientDetailsList.size > 0) {

                for (group in addPartyRecipientDetailsList) {
                    if (group.IsGroup) {
                        isGroupAddedGlobal = true
                        break
                    }
                }

                if (isGroupAddedGlobal && !preferenceManager.isAllowOnePersonToSign()) {
                    showAlert(getString(R.string.allowOnlyOnePersonBulkSending))
                } else {
                    val bundle = Bundle()
                    bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
                    bundle.putParcelableArrayList("SelectedSignerList",
                        addPartyRecipientDetailsList)
                    findNavController().navigate(
                        R.id.action_addSignerForTemplatesFragment_to_prepareDocumentFragment,
                        bundle
                    )
                }

            } else {
                showAlert(getString(R.string.add_party_alert))

            }

        }

        binding.saveButton.setOnClickListener {

            val bundle = Bundle()
            bundle.putParcelableArrayList("SelectedFileList", selectedDocList)
            bundle.putParcelableArrayList("SelectedSignerList", addPartyRecipientDetailsList)
            findNavController().navigate(
                R.id.action_addSignerForTemplatesFragment_to_prepareDocumentFragment,
                bundle
            )
            findNavController().popBackStack(R.id.addSignerForTemplatesFragment, true)
        }
        binding.backImg.setOnClickListener {
            doBack()

        }
        binding.crossImg.setOnClickListener {
            doBack()

        }


        binding.addRecipientsBtn.setOnClickListener {
            showAddRecipientsDialog(getAllEmailGroupList)
            userEmail = ""
            userFirstName = ""
            userLastName = ""
            userNumber = ""

        }


        binding.editTextEmailAddress.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
//                val inflater: LayoutInflater =
//                    requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
//                val view = inflater.inflate(R.layout.pop_up_recyclerview, null, false)
//                showRecipientPw = PopupWindow(
//                    view,
//                    ViewGroup.LayoutParams.MATCH_PARENT,
//                    ViewGroup.LayoutParams.WRAP_CONTENT,
//                    false
//                )
//                showRecipientPw?.isOutsideTouchable = true
//                showRecipientPw?.setBackgroundDrawable(ColorDrawable(Color.WHITE))
//                showRecipientPw?.elevation = 10f
//
//                val recyclerView: RecyclerView =
//                    showRecipientPw?.contentView!!.findViewById(R.id.recyclerView)
//                recyclerView.adapter = existingSignerAdapter
//                existingSignerAdapter.setList(recipientData)
//
//                showRecipientPw?.showAtLocation(
//                    view,
//                    Gravity.BOTTOM,
//                    binding.editTextEmailAddress.getLocationOnScreen().x,
//                    binding.editTextEmailAddress.getLocationOnScreen().y
//                )
//                binding.editTextEmailAddress.requestFocus()
                if (s!!.isNotEmpty()) {
                    binding.existingSignerList.doVisible()
                    filter(s.toString())
//                    //  requireActivity().showListDialog(recipientsList, 104, this)
                } else {
//                    if(showRecipientPw!!.isShowing){
//                        showRecipientPw?.dismiss()
//                    }
                    binding.existingSignerList.doGone()
                }
            }

            override fun afterTextChanged(editable: Editable?) {

            }

//            override fun onItemSelected(position: Int, item: String, dialogId: Int) {
//                binding.editTextEmailAddress.setText(item)
//                for (recipient in recipientData) {
//                    if (recipient.emailId == item) {
//                        val addPartyRecipientDetailsModel =
//                            AddPartyRecipientDetailsModel(
//                                "${recipient.firstName} ${recipient.lastName}",
//                                recipient.emailId,
//                                recipient.partyId.toString(),
//                                "",
//                                false,
//                                false,
//                                false,
//                                "",
//                                0,
//                                false,
//                                "",
//                                "",
//                                "${recipient.dialingCode}${recipient.mobileNumber}",
//                                ""
//                            )
//                        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
//                        adapter.setList(addPartyRecipientDetailsList)
//                        adapter.notifyDataSetChanged()
//                        binding.addSignerEmailRecyclerView.doVisible()
//                        binding.noSignerAddedTv!!.doGone()
//                        binding.addSignerEmailRecyclerView.adapter = adapter
//                    }
//                }
//                hideKeyboard(binding.editTextEmailAddress)
//                binding.editTextEmailAddress.setText("")
//            }

//            override fun onDismiss(dialogId: Int) {
//
//            }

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
        val partyAndRoleCardView: CardView = contentView.findViewById(R.id.partyAndRoleCardView)
        val crossImg: ImageView = contentView.findViewById(R.id.crossImg)

        if (preferenceManager.isEmailGroup()) {
            groupCardView.doVisible()
        } else {
            groupCardView.doGone()
        }

        if (preferenceManager.getDocumentType().equals(getString(R.string.reusable_string))) {
            partyAndRoleCardView.doVisible()
            groupCardView.doGone()
        } else {
            partyAndRoleCardView.doGone()
        }
        meCardView.setOnClickListener {


            if (addPartyRecipientDetailsList.size > 0) {
                if (!isPartyAdded(preferenceManager.getEmail()!!)) {
                    partySequence = addPartyRecipientDetailsList.size + 1
                    val addPartyRecipientDetailsModel = createPartyDataFromRecipientList()
                    addPartyDetailsToList(addPartyRecipientDetailsModel)
                }
            } else {
                partySequence = addPartyRecipientDetailsList.size + 1
                val addPartyRecipientDetailsModel = createPartyDataFromRecipientList()
                addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
                adapter.setList(addPartyRecipientDetailsList, recipientData)
                adapter.notifyDataSetChanged()
                binding.addSignerEmailRecyclerView.doVisible()
                binding.noSignerAddedTv.doGone()
                binding.addSignerEmailRecyclerView.adapter = adapter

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

        partyAndRoleCardView.setOnClickListener {

            // if (addPartyRecipientDetailsList.size > 0) {
//                partyAndRoleID = addPartyRecipientDetailsList.size + 1
//                partySequence += addPartyRecipientDetailsList.size + 1
//            } else {
            partyAndRoleID += 1
            partySequence += 1
//            }

            partyAndRole = "${"PN"}${partyAndRoleID}"

            val addPartyRecipientDetailsModel =
                AddPartyRecipientDetailsModel(
                    partyAndRole,
                    "",
                    partyAndRoleID.toString(),
                    "",
                    false,
                    false,
                    false,
                    false,
                    "",
                    partySequence,
                    false,
                    "",
                    "",
                    "",
                    "",
                    "",
                    ""
                )

            addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
            adapter.setList(addPartyRecipientDetailsList, recipientData)
            adapter.notifyDataSetChanged()
            binding.addSignerEmailRecyclerView.doVisible()
            binding.noSignerAddedTv.doGone()
            binding.addSignerEmailRecyclerView.adapter = adapter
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

    private fun addPartyDetailsToList(addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel) {
        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
        adapter.setList(addPartyRecipientDetailsList, recipientData)
        adapter.notifyDataSetChanged()
        binding.addSignerEmailRecyclerView.doVisible()
        binding.noSignerAddedTv.doGone()
        binding.addSignerEmailRecyclerView.adapter = adapter
    }

    private var globalPermission: String = "Fill Out Fields and Sign"
    private fun createPartyDataFromRecipientList(): AddPartyRecipientDetailsModel {

        val partyDetail: Recepients =
            recipientData.firstOrNull { it.partyId == preferenceManager.getUserId() } as Recepients
        val addPartyRecipientDetailsModel =
            AddPartyRecipientDetailsModel(
                "${partyDetail.firstName} ${partyDetail.lastName}",
                partyDetail.emailId,
                partyDetail.partyId.toString(),
                globalPermission,
                false,
                false,
                false,
                preferenceManager.isInPersonSignning(),
                if (preferenceManager.isInPersonSignning()) preferenceManager.getEmail() else "",
                partySequence,
                false,
                globalAuthtication,
                "",
                "${partyDetail.dialingCode}${partyDetail.mobileNumber}",
                "",
                partyDetail.dialingCode,
                partyDetail.mobileNumber
            )
        return addPartyRecipientDetailsModel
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
        findNavController().navigate(R.id.action_addSignerForTemplatesFragment_to_phoneBookUserFragment)
    }


    companion object {
        const val RESULT_FROM_FRAGMENT_CONTACTLIST = "RESULT_FROM_FRAGMENT_CONTACTLIST"
    }

    private val authenticationList = mutableListOf<String>()
    override fun onFillAndSignClick(adapterPosition: Int) {
        dataposition = adapterPosition
        requireActivity().showListDialog(fillAndSignList, 102, this)

    }

    override fun onAuthenticationClick(
        adapterPosition: Int,
        addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
    ) {
        dataposition = adapterPosition
        requireActivity().showListDialog(authenticationList, 103, this)
    }

    override fun onChangeRecipientClick(adapterPosition: Int) {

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

            if (addPartyRecipientDetailsList.size == 0) {
                binding.noSignerAddedTv.doVisible()
                binding.addSignerEmailRecyclerView.doInvisible()
            }
            // adapter.notifyDataSetChanged()
            updatePartySequence(adapterPosition)
        } else {
            showAlert("Cannot remove party when fields are assigned to it")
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


    private fun isPartyAdded(emailId: String): Boolean {

        Log.e("", addPartyRecipientDetailsList.size.toString())

        Log.e("", "")

        val partyDetail: Boolean =
            addPartyRecipientDetailsList.firstOrNull { it.emailId == emailId } is AddPartyRecipientDetailsModel

        if (!partyDetail) {
            return false
        } else {
            showAlert(getString(R.string.enforce_alert_string))
            return true
        }
    }

    private fun updatePartySequence(adapterPosition: Int) {
        val arryLocalUpdate: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
        addPartyRecipientDetailsList.forEachIndexed { index, item ->
            val partyRecipientDetailsModel: AddPartyRecipientDetailsModel = item
            partyRecipientDetailsModel.sequence = index + 1

            if (partyRecipientDetailsModel.name!!.contains("PN")) {
                partyRecipientDetailsModel.name = "${"PN"}${index + 1}"
            }
            arryLocalUpdate.add(partyRecipientDetailsModel)
        }

        addPartyRecipientDetailsList.clear()
        addPartyRecipientDetailsList.addAll(arryLocalUpdate)
        partyAndRoleID = addPartyRecipientDetailsList.size
        partySequence = addPartyRecipientDetailsList.size
        adapter.notifyItemRemoved(adapterPosition)
        Log.e("", "")
    }

    override fun searchTemParty(s: CharSequence, adapterPosition: Int) {
    }

    override fun searchTemPartyItemClick(adapterPosition: Recepients, itemPosition: Int) {
    }

    override fun addMoreRecipient(adapterPosition: Int) {

    }

    override fun hidePopupWindow(adapterPosition: PopupWindow?) {

    }

    override fun updateSignerName(
        addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
        adapterPosition: Int,
        isChecked: Boolean,
    ) {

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

        } else {
            partySequence += 1
            val addPartyRecipientDetailsModel =
                AddPartyRecipientDetailsModel(
                    positionData.groupName,
                    "Email group for bulk",
                    positionData.groupId.toString(),
                    "",
                    false,
                    false,
                    false,
                    false,
                    "",
                    partySequence,
                    true,
                    "",
                    "",
                    "",
                    "",
                    "",
                    ""
                )
            bottomEmailsGroupDialog!!.dismiss()
            addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
            adapter.setList(addPartyRecipientDetailsList, recipientData)
            adapter.notifyDataSetChanged()
            binding.addSignerEmailRecyclerView.doVisible()
            binding.noSignerAddedTv.doGone()
            binding.addSignerEmailRecyclerView.adapter = adapter

            //  preferenceManager.setEmailGroupAdded(true)
        }
    }

    private fun isValidEmail(target: CharSequence?): Boolean {
        return !TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target!!).matches()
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

    private fun dipToPx(dipValue: Float, context: Context): Int {
        return (dipValue * context.resources.displayMetrics.density).toInt()
    }

//    override fun onExistingSignerClick(adapterPosition: Recepients) {
//        binding.existingSignerList.doGone()
//        binding.editTextEmailAddress.setText("")
//        hideKeyboard(binding.editTextEmailAddress)
//        partySequence += 1
//        val addPartyRecipientDetailsModel =
//            AddPartyRecipientDetailsModel(
//                "${adapterPosition.firstName} ${adapterPosition.lastName}",
//                adapterPosition.emailId,
//                adapterPosition.partyId.toString(),
//                "",
//                false,
//                false,
//                false,
//                false,
//                "",
//                partySequence,
//                false,
//                "",
//                "",
//                "${adapterPosition.dialingCode}${adapterPosition.mobileNumber}",
//                "",
//                adapterPosition.dialingCode,
//                adapterPosition.mobileNumber
//            )
//        addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
//        adapter.setList(addPartyRecipientDetailsList, recipientData)
//        adapter.notifyDataSetChanged()
//        binding.addSignerEmailRecyclerView.doVisible()
//        binding.noSignerAddedTv.doGone()
//        binding.addSignerEmailRecyclerView.adapter = adapter
//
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
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    override fun onItemSelected(position: Int, item: String, dialogId: Int) {
        if (dialogId == 101) {

            globalAuthtication = item
            preferenceManager.setGlobalAuthenticationLevel(item)
            adapter.enableAuthentication(true, item)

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

            //adapter.changeRecipientData(dataposition, item)
            //adapter.notifyItemChanged(dataposition)
        }
        if (dialogId == 106) {
            textViewPersonInPersonSigning.text = item
            envolopePersonInPersonEmail = item
        }

    }

    private fun updateAddedPartyAuthtication(typeofAuthtication: String) {

        addPartyRecipientDetailsList.forEachIndexed { index, item ->
            val adddedupdateRecipientDetail: AddPartyRecipientDetailsModel = item
            adddedupdateRecipientDetail.typeOfAuthentication = typeofAuthtication
            addPartyRecipientDetailsList[index] = adddedupdateRecipientDetail

        }

        GlobalScope.launch(Dispatchers.Main) {
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDismiss(dialogId: Int) {

    }

    override fun onExistingSignerSecondClick(adapterPosition: Recepients) {
        binding.existingSignerList.doGone()
        binding.editTextEmailAddress.setText("")
        requireContext().hideKeyboard(binding.editTextEmailAddress)

        if (addPartyRecipientDetailsList.size > 0) {
            if (!isPartyAdded(adapterPosition.emailId)) {
                partySequence = addPartyRecipientDetailsList.size + 1
                val addPartyRecipientDetailsModel = createPartyDataFromAdapterItem(adapterPosition)
                adddReciepient(addPartyRecipientDetailsModel)
            }
        } else {
            partySequence = addPartyRecipientDetailsList.size + 1
            val addPartyRecipientDetailsModel = createPartyDataFromAdapterItem(adapterPosition)
            addPartyRecipientDetailsList.add(addPartyRecipientDetailsModel)
            adapter.setList(addPartyRecipientDetailsList, recipientData)
            adapter.notifyDataSetChanged()
            binding.addSignerEmailRecyclerView.doVisible()
            binding.noSignerAddedTv.doGone()
            binding.addSignerEmailRecyclerView.adapter = adapter
        }
    }

}