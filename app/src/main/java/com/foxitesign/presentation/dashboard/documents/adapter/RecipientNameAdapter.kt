package com.foxitesign.presentation.dashboard.documents.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.RecipientNameRowItemBinding
import xyz.core.documents.domain.FolderRecipientParty

class RecipientNameAdapter(val folderRecipientParties: List<FolderRecipientParty>) :
    RecyclerView.Adapter<RecipientNameAdapter.ViewHolder>() {
    inner class ViewHolder(private val binding: RecipientNameRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData() {

            binding.textView21.text =
                "${folderRecipientParties[adapterPosition].partyDetails.firstName} ${folderRecipientParties[adapterPosition].partyDetails.lastName}"

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.recipient_name_row_item,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData()
    }

    override fun getItemCount(): Int {
        return folderRecipientParties.size
    }
}