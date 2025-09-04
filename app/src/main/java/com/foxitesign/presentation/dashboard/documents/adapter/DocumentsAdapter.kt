package com.foxitesign.presentation.dashboard.documents.adapter

import android.annotation.SuppressLint
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Slide
import androidx.transition.Transition
import androidx.transition.TransitionManager
import com.foxitesign.R
import com.foxitesign.databinding.DocumentsRowItemBinding
import com.foxitesign.presentation.dashboard.documents.DocumentsFragment
import xyz.core.documents.domain.AllFolder
import xyz.core.documents.domain.Documents
import java.util.*
import kotlin.collections.ArrayList


class DocumentsAdapter(
    private val callback: Callback,
    private val documentsFragment: DocumentsFragment,
) :
    RecyclerView.Adapter<DocumentsAdapter.ViewHolder>() {

    private var list: ArrayList<AllFolder> = ArrayList()
    var isSelectedAll: Boolean = false

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: ArrayList<AllFolder>) {
        list = data

        notifyDataSetChanged()
    }

    // method for filtering our recyclerview items.
    fun filterList(filterList: ArrayList<AllFolder>) {

        list = filterList
        notifyDataSetChanged()
    }

    fun selectAll() {
        //itemStateArray.clear()
        isSelectedAll = true
        isItemSelected()
        notifyDataSetChanged()
    }

    fun unSelectAll() {
        //itemStateArray.clear()
        isSelectedAll = false
        isItemSelected()
        notifyDataSetChanged()
    }

    private fun isItemSelected() {
        val localList: ArrayList<AllFolder> = ArrayList()
        for (itemSelection in list) {
            itemSelection.isChecked = isSelectedAll
            localList.add(itemSelection)
        }
        list.clear()
        list.addAll(localList)

    }

    inner class ViewHolder(private val binding: DocumentsRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
//            binding.checkBoxImage!!.setOnClickListener {
//                if (list[adapterPosition].isChecked) {
//
//                    binding.checkBoxImage.setImageResource(R.drawable.ic_checkbox_empty)
//                    list[adapterPosition].isChecked = false
//                } else {
//
//                    binding.checkBoxImage.setImageResource(R.drawable.ic_checkbox_selected)
//                    list[adapterPosition].isChecked = true
//                }
//            }
        }

        fun setData(itemData: AllFolder) {

            binding.folderNameTv!!.text = itemData.folderName

            if (itemData.folderRecipientParties.size > 2) {
                binding.userNameWithTv!!.text =
                    "${itemData.folderRecipientParties[0].partyDetails.firstName} ${
                        itemData.folderRecipientParties[0].partyDetails.lastName
                    }" + " + ${itemData.folderRecipientParties.size - 1} others"
            } else if (itemData.folderRecipientParties.size == 2) {
                binding.userNameWithTv!!.text =
                    "${itemData.folderRecipientParties[0].partyDetails.firstName} ${itemData.folderRecipientParties[0].partyDetails.lastName}" +
                            " + ${itemData.folderRecipientParties.size - 1} other"
            } else if (itemData.folderRecipientParties.size == 1) {
                binding.userNameWithTv!!.text =
                    "${itemData.folderRecipientParties[0].partyDetails.firstName} ${itemData.folderRecipientParties[0].partyDetails.lastName}"
            }
            when (list[adapterPosition].folderStatus) {
                "SHARED" -> {
                    binding.statusTv!!.background =
                        ContextCompat.getDrawable(documentsFragment.requireContext(),
                            R.drawable.app_color_btn_bg)

                }
                "DRAFT" -> {
                    binding.statusTv!!.background =
                        ContextCompat.getDrawable(documentsFragment.requireContext(),
                            R.drawable.draft_btn_bg)
                    // binding.statusTv!!.setBackgroundColor(Color.parseColor(getStatusColor("DRAFT")))
                }
                "EXECUTED" -> {
                    binding.statusTv!!.background =
                        ContextCompat.getDrawable(documentsFragment.requireContext(),
                            R.drawable.executed_btn_bg)
                }
                "EXPIRED" -> {
                    binding.statusTv!!.background =
                        ContextCompat.getDrawable(documentsFragment.requireContext(),
                            R.drawable.expired_btn_bg)
                }
                "PARTIALLY SIGNED" -> {
                    binding.statusTv!!.background =
                        ContextCompat.getDrawable(documentsFragment.requireContext(),
                            R.drawable.app_color_btn_bg)
                }
            }
            binding.statusTv!!.text = itemData.folderStatus
            binding.folderCreatedDateTv!!.text = getShortDate(itemData.folderCreationDate)

            binding.authorNameTv!!.text =
                "${itemData.folderAuthorFirstName} ${itemData.folderAuthorLastName}"
            if (list[adapterPosition].folderStatus == "DRAFT") {

            } else {
                binding.dateSentTv!!.text = getShortDate(itemData.folderSentDate)
                binding.folderViewTimeAndDateTv!!.text =
                    getShortDateWithTime(itemData.folderCreationDate)
            }

            binding.fonderViewByTv!!.text =
                "${itemData.folderAuthorFirstName} ${itemData.folderAuthorLastName}"

            binding.recipientNameRecyclerView.adapter =
                RecipientNameAdapter(itemData.folderRecipientParties)
            binding.documentsNameRecyclerView.adapter = DocumentsNameAdapter(itemData.documentsList)


            //binding.checkBox3.isChecked = isSelectedAll
            binding.expendImg.setOnClickListener {
                toggleOn()
            }

            binding.collapseImg.setOnClickListener {
                toggleOff()
            }

//            if (isSelectedAll) {
//                binding.checkBoxImage!!.setImageResource(R.drawable.ic_checkbox_selected)
//            } else {
//                binding.checkBoxImage.setImageResource(R.drawable.ic_checkbox_empty)
//            }
//            if (list[adapterPosition].isChecked) {
//                binding.checkBoxImage!!.setImageResource(R.drawable.ic_checkbox_selected)
//            } else {
//                binding.checkBoxImage!!.setImageResource(R.drawable.ic_checkbox_empty)
//            }


            //binding.checkBox3.isChecked = list[adapterPosition].isChecked
            //
            binding.checkBox3.isChecked = list[adapterPosition].isChecked || isSelectedAll
            binding.checkBox3.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    callback.onSelectTemplateClick(list[adapterPosition].envelopeId,
                        isChecked)
                    list[adapterPosition].isChecked = isChecked
                } else {
                    callback.onSelectTemplateClick(list[adapterPosition].envelopeId,
                        isChecked)
                    list[adapterPosition].isChecked = isChecked
                }

            }
//            binding.checkBox3.isChecked = itemStateArray.get(adapterPosition, false)

            itemView.setOnClickListener {
                if (list[adapterPosition].folderStatus == "DRAFT") {
                    callback.onItemClickOpenUrl(list[adapterPosition].draftFolderAccessURL,
                        list[adapterPosition].envelopeOriginatorId,
                        list[adapterPosition].folderId,
                        list[adapterPosition].documentsList,
                        list[adapterPosition].folderStatus)

                } else {
                    callback.onItemClickOpenUrl(list[adapterPosition].folderRecipientParties[0].folderAccessURL,
                        list[adapterPosition].envelopeOriginatorId,
                        list[adapterPosition].folderId,
                        list[adapterPosition].documentsList,
                        list[adapterPosition].folderStatus)

                }

            }
            binding.downloadPdfBtn.setOnClickListener {
                callback.downloadDocuments(itemData.envelopeId, itemData.envelopeName)
            }

            binding.viewFolderBtn.setOnClickListener {
                if (list[adapterPosition].folderStatus == "DRAFT") {
                    callback.onItemClickOpenUrl(list[adapterPosition].draftFolderAccessURL,
                        list[adapterPosition].envelopeOriginatorId,
                        list[adapterPosition].folderId,
                        list[adapterPosition].documentsList,
                        list[adapterPosition].folderStatus)

                } else {
                    callback.onItemClickOpenUrl(list[adapterPosition].folderRecipientParties[0].folderAccessURL,
                        list[adapterPosition].envelopeOriginatorId,
                        list[adapterPosition].folderId,
                        list[adapterPosition].documentsList,
                        list[adapterPosition].folderStatus)

                }
            }

        }

        private fun toggleOn() {
            val transition: Transition = Slide(Gravity.BOTTOM)
            transition.duration = 600
            transition.addTarget(R.id.image)
            TransitionManager.beginDelayedTransition(binding.parentLayout, transition)
            binding.expandLayout.visibility = View.VISIBLE
            binding.collapseImg.visibility = View.VISIBLE
            binding.expendImg.visibility = View.GONE
        }

        private fun toggleOff() {
            val transition: Transition = Slide(Gravity.BOTTOM)
            transition.duration = 600
            transition.addTarget(R.id.image)
            TransitionManager.beginDelayedTransition(binding.parentLayout, transition)
            binding.expandLayout.visibility = View.GONE
            binding.collapseImg.visibility = View.GONE
            binding.expendImg.visibility = View.VISIBLE
        }

        private fun getShortDate(ts: Long?): String {
            if (ts == null) return ""
            val calendar = Calendar.getInstance(Locale.getDefault())
            calendar.timeInMillis = ts
            return android.text.format.DateFormat.format("MMM dd, yyyy", calendar).toString()
        }

        private fun getShortDateWithTime(ts: Long?): String {
            if (ts == null) return ""
            val calendar = Calendar.getInstance(Locale.getDefault())
            calendar.timeInMillis = ts
            return android.text.format.DateFormat.format("hh:mm, dd-MMM-yyyy", calendar).toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.documents_row_item,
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

    interface Callback {
        fun onSelectTemplateClick(folderId: Int, isChecked: Boolean)
        fun onItemClickOpenUrl(
            folderAccessURL: String,
            envelopeOriginatorId: Int,
            folderId: Int,
            documentsList: List<Documents>,
            folderStatus: String,
        )

        fun downloadDocuments(folderId: Int, folderName: String)
    }
}