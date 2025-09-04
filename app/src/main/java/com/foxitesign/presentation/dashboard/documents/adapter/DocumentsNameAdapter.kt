package com.foxitesign.presentation.dashboard.documents.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.DocumentsNameRowItemBinding
import xyz.core.documents.domain.Documents

class DocumentsNameAdapter(val documentsList: List<Documents>) :
    RecyclerView.Adapter<DocumentsNameAdapter.ViewHolder>() {


    inner class ViewHolder(private val binding: DocumentsNameRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData() {
            binding.existingSignerEmailTv!!.text=documentsList.get(adapterPosition).contractVersionName

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.documents_name_row_item,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData()
    }

    override fun getItemCount(): Int {
        return documentsList.size
    }
}