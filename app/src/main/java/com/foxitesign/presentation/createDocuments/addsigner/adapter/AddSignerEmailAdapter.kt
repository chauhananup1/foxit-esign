package com.foxitesign.presentation.createDocuments.addsigner.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddSignerEmailRowItemBinding
import com.foxitesign.presentation.models.AddPartyRecipientDetailsModel
import com.foxitesign.presentation.utils.dpToPx
import com.foxitesign.presentation.utils.getLocationOnScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import xyz.core.createdocuments.domain.Recepients
import xyz.database.SharedPreferenceManager
import xyz.utils.extensions.doGone
import xyz.utils.extensions.doVisible
import xyz.utils.extensions.hideKeyboard
import java.util.*

class AddSignerEmailAdapter(
    private val viewClickListener: ViewClickListener,
    private val preferenceManager: SharedPreferenceManager,
    private val context: Context,
) : RecyclerView.Adapter<AddSignerEmailAdapter.ViewHolder>() {
    var bindingGlobal: AddSignerEmailRowItemBinding? = null
    private var isPersonSinging = false
    private var isEnforceSigningSeq = false
    private var isEnableAuthentication = false
    private var fillOutAnd: String = ""
    private var dataPosition: Int = -1
    private var searchItemPosition = -1
    private lateinit var recyclerView: RecyclerView
    private var list: ArrayList<AddPartyRecipientDetailsModel> = ArrayList()
    private var recipientList: List<Recepients> = ArrayList()
    private var showRecipientPw: PopupWindow? = null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)

        this.recyclerView = recyclerView
    }

    val adapter = ExistingSignerSecondAdapter(object :
        ExistingSignerSecondAdapter.ExistingSignerSecondCallback {

        override fun onExistingSignerSecondClick(adapterPosition: Recepients) {
            viewClickListener.searchTemPartyItemClick(adapterPosition, searchItemPosition)
            Handler().postDelayed({
                context.hideKeyboard(bindingGlobal!!.searchTemPartyEt!!)
                bindingGlobal!!.searchTemPartyEt!!.setText("")
            }, 200)
            GlobalScope.launch(Dispatchers.Main) {
                showRecipientPw?.dismiss()
                //viewClickListener.hidePopupWindow(showRecipientPw)
            }
            bindingGlobal!!.itemCardView.performClick()
        }
    })

    @SuppressLint("NotifyDataSetChanged")
    fun setList(
        data: ArrayList<AddPartyRecipientDetailsModel>,
        recipientData: ArrayList<Recepients>,
    ) {
        list = data
        recipientList = recipientData
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: AddSignerEmailRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {


        fun setData(itemData: AddPartyRecipientDetailsModel) {

            recyclerView.isNestedScrollingEnabled = false
            binding.recipientListRecyclerView!!.adapter = adapter
            adapter.setList(recipientList)
            binding.recipientListRecyclerView.isNestedScrollingEnabled = true

            if (itemData.name!!.contains("PN")) {
                binding.temPartyLayout.doVisible()
                binding.realPartyLayout.doGone()
                binding.signerNameUpdateCheckBox.doGone()
                binding.thumbnailINameSecond.text = itemData.name
            } else if (itemData.partyId.equals("0")) {
                binding.temSearchPartyLayout.doVisible()
                binding.realPartyLayout.doGone()
                binding.temPartyLayout.doGone()
                binding.signerNameUpdateCheckBox.doGone()
                binding.addRecipientsBtn.setOnClickListener {
                    viewClickListener.addMoreRecipient(adapterPosition)
                }
                binding.searchTemPartyEt.addTextChangedListener(object : TextWatcher {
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
                        searchItemPosition = adapterPosition
                        val inflater: LayoutInflater =
                            context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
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
                        recyclerView.adapter = adapter
                        adapter.setList(recipientList)

                        showRecipientPw?.showAtLocation(
                            view,
                            Gravity.TOP,
                            binding.searchTemPartyEt.getLocationOnScreen().x,
                            binding.searchTemPartyEt.getLocationOnScreen().y - context.dpToPx(
                                200
                            )
                        )
                        if (s!!.isNotEmpty()) {

                            // binding.recipientListRecyclerView.doVisible()
                            filter(s.toString())
                            //viewClickListener.searchTemParty(s, adapterPosition)
                        } else {
                            if (showRecipientPw!!.isShowing) {
                                showRecipientPw?.dismiss()
                            }
                            //binding.recipientListRecyclerView.doGone()
                            //viewClickListener.searchTemParty(s, adapterPosition)
                        }
                    }

                    override fun afterTextChanged(editable: Editable?) {

                    }
                })

            } else {
                binding.temPartyLayout.doGone()
                binding.realPartyLayout.doVisible()
            }

            when (adapterPosition) {
                0 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#92CAF7")
                    )

                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#92CAF7")
                    )
                }
                1 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#92F7BE")
                    )
                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#92F7BE")
                    )
                }
                2 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#F7BE92")
                    )
                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#F7BE92")
                    )
                }
                3 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#D2F792")
                    )
                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#D2F792")
                    )
                }
                4 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#F092F7")
                    )

                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#F092F7")
                    )
                }
                5 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#F79292")
                    )

                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#F79292")
                    )
                }
                6 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#F7F792")
                    )

                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#F7F792")
                    )
                }
                7 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#84F580")
                    )

                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#84F580")
                    )
                }
                8 -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#80F1E9")
                    )

                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#80F1E9")
                    )
                }
                else -> {
                    binding.thumbnailIName.setBackgroundColor(
                        Color.parseColor("#B5A4F8")
                    )
                    binding.thumbnailINameSecond.setBackgroundColor(
                        Color.parseColor("#B5A4F8")
                    )
                }
            }
//            binding.thumbnailIName.background = ContextCompat.getDrawable(
//                addSignerFragment.requireContext(),
//                R.drawable.add_signer_first_last_name_bg
//            )

            if (itemData.name!!.isNotEmpty()) {

                binding.userNameTv.text = itemData.name
                val test = itemData.name
                val first = test?.get(0)
                var words: Array<String>
                var isWordHaving = false
                if (itemData.name!!.contains(" ")) {
                    words = itemData.name!!.split("\\s".toRegex()).toTypedArray()
                } else {
                    //words=itemData.name.toString().toTypedArray()
                    words = Array(itemData.name!!.length) { itemData.name!![it].toString() }
                }
                if (words.size > 1) {
                    isWordHaving = words[1].length > 1
                }
                words = itemData.name!!.split("\\s".toRegex()).toTypedArray()

                binding.thumbnailIName.text =
                    "" + first!!.lowercase() + if (isWordHaving) words[1][0].lowercase() else words[0][0]

            }
            if (itemData.emailId!!.isNotEmpty()) {
                binding.emailTv.text = itemData.emailId
            }
            if (itemData.mobileNo != null && itemData.mobileNo!!.length > 9) {

                binding.mobileNumberTv.text = itemData.mobileNo
            }

            if (itemData.permission!!.isNotEmpty()) {
                binding.fillOutAndSignTv.text = itemData.permission
            }

            if (isPersonSinging) {
                binding.inPersonSigningLayout.doVisible()
                binding.selectThisPersonAsInCheckBox.doVisible()
                binding.selectThisPersonAsInCheckBox.isChecked = true
                binding.changeRecipientsTv.text = itemData.inPersonSignerEmail
            } else {
                binding.inPersonSigningLayout.doGone()
                binding.selectThisPersonAsInCheckBox.doGone()
                binding.selectThisPersonAsInCheckBox.isChecked = false
            }

            if (isEnforceSigningSeq) {
                binding.signerTagTv.doVisible()
                val positionValue: Int = adapterPosition + 1
                binding.signerTagTv.text = "Signer $positionValue"
            } else {
                binding.signerTagTv.doGone()
            }

            if (isEnableAuthentication) {
                binding.authenticationLevelTv.text = itemData.typeOfAuthentication
                binding.authenticationLayout.doVisible()
            } else {
                binding.authenticationLayout.doGone()
            }

            if (fillOutAnd.isNotEmpty()) {
                if (adapterPosition == dataPosition) {
                    binding.fillOutAndSignTv.text = fillOutAnd
                }
            }

            if (list[adapterPosition].IsGroup) {
                binding.allowOnlyOnePersonSignCheckBox.doVisible()
                binding.signerNameUpdateCheckBox.doGone()
                binding.allowOnlyOnePersonSignCheckBox.isChecked = true
                binding.inPersonSigningLayout.doGone()
                binding.selectThisPersonAsInCheckBox.doGone()
                binding.selectThisPersonAsInCheckBox.isChecked = false
            }
        }

        private fun filter(text: String) {

            val filteredlist: ArrayList<Recepients> = ArrayList()

            for (item in recipientList) {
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

                adapter.filterList(filteredlist)
            }
        }

        init {
            binding.changeRecipientsTv.setBackgroundColor(Color.parseColor("#EBEBF0"))
            binding.changeRecipientsTv.isEnabled = false

            binding.expandImgBtn.setOnClickListener {
                binding.expandImgBtn.doGone()
                binding.collapseImgBtn.doVisible()
                binding.emailOptionLayout.doVisible()
            }
            binding.collapseImgBtn.setOnClickListener {
                binding.expandImgBtn.doVisible()
                binding.collapseImgBtn.doGone()
                binding.emailOptionLayout.doGone()
            }

            binding.expandImgBtnSecond!!.setOnClickListener {
                binding.expandImgBtnSecond.doGone()
                binding.collapseImgBtnSecond!!.doVisible()
                binding.emailOptionLayout.doVisible()
            }
            binding.collapseImgBtnSecond!!.setOnClickListener {
                binding.expandImgBtnSecond.doVisible()
                binding.collapseImgBtnSecond.doGone()
                binding.emailOptionLayout.doGone()
            }
            binding.fillOutAndSignTv.setOnClickListener {

                viewClickListener.onFillAndSignClick(adapterPosition)

            }
            binding.authenticationLevelTv.setOnClickListener {

                viewClickListener.onAuthenticationClick(adapterPosition, list[adapterPosition])
            }

            binding.changeRecipientsTv.setOnClickListener {

                viewClickListener.onChangeRecipientClick(adapterPosition)
            }
            binding.selectThisPersonAsInCheckBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    binding.changeRecipientsTv.isEnabled = true
                    binding.changeRecipientsTv.setBackgroundColor(Color.parseColor("#ffffff"))
                } else {
                    binding.changeRecipientsTv.isEnabled = false
                    binding.changeRecipientsTv.setBackgroundColor(Color.parseColor("#EBEBF0"))
                }
            }

            binding.allowOnlyOnePersonSignCheckBox!!.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    preferenceManager.setAllowOnePersonToSign(isChecked)
                } else {
                    preferenceManager.setAllowOnePersonToSign(isChecked)
                }
            }

            binding.signerNameUpdateCheckBox!!.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    viewClickListener.updateSignerName(list[adapterPosition], adapterPosition,isChecked)
                } else {
                    viewClickListener.updateSignerName(list[adapterPosition], adapterPosition,isChecked)
                }
            }

            binding.deleteLayout!!.setOnClickListener {
                viewClickListener.onItemDelete(list[adapterPosition], adapterPosition)
                notifyItemChanged(adapterPosition)
            }
            bindingGlobal = binding

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.add_signer_email_row_item,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData(list[position])

    }

    override fun getItemCount(): Int {
        return list.size
    }


    fun enablePersonSigning(checked: Boolean) {
        isPersonSinging = checked
        notifyDataSetChanged()
    }

    fun enableEnforceSigningSeq(checked: Boolean) {
        isEnforceSigningSeq = checked
        notifyDataSetChanged()

    }

    fun enableAuthentication(b: Boolean, item: String) {
        isEnableAuthentication = b

        notifyDataSetChanged()
    }

    fun fillAndSignData(position: Int, item: String) {
        fillOutAnd = item
        dataPosition = position
        notifyItemChanged(dataPosition)
        //notifyDataSetChanged()

    }

    fun authenticationData(position: Int, item: String) {
        dataPosition = position
        notifyItemChanged(dataPosition)
        // notifyDataSetChanged()
    }

    fun changeRecipientData(position: Int, item: String) {
        dataPosition = position
        notifyItemChanged(dataPosition)

    }

    interface ViewClickListener {

        fun onFillAndSignClick(adapterPosition: Int)
        fun onAuthenticationClick(
            adapterPosition: Int,
            addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
        )

        fun onChangeRecipientClick(adapterPosition: Int)
        fun onItemDelete(
            addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
            adapterPosition: Int,
        )

        fun searchTemParty(s: CharSequence, adapterPosition: Int)
        fun searchTemPartyItemClick(adapterPosition: Recepients, itemPosition: Int)
        fun addMoreRecipient(adapterPosition: Int)
        fun hidePopupWindow(adapterPosition: PopupWindow?)
        fun updateSignerName(
            addPartyRecipientDetailsModel: AddPartyRecipientDetailsModel,
            adapterPosition: Int,
            isChecked: Boolean
        )
    }


}