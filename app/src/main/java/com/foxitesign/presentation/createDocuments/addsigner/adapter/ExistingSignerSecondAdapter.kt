package com.foxitesign.presentation.createDocuments.addsigner.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.ExistingSignerRowItemWithBgBinding
import xyz.core.createdocuments.domain.Recepients

class ExistingSignerSecondAdapter(
    private val existingSignerCallback: ExistingSignerSecondCallback,
) : RecyclerView.Adapter<ExistingSignerSecondAdapter.ViewHolder>() {

    private var list: List<Recepients> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<Recepients>) {
        list = data
        notifyDataSetChanged()
    }

    // method for filtering our recyclerview items.
    fun filterList(filterList: ArrayList<Recepients>) {

        list = filterList
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: ExistingSignerRowItemWithBgBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(recepients: Recepients) {
            binding.existingSignerEmailTv.text ="${recepients.firstName} ${recepients.lastName}${" ("}${recepients.emailId}${")"}"
        }
        init {
            itemView.setOnClickListener {
                existingSignerCallback.onExistingSignerSecondClick(list[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.existing_signer_row_item_with_bg,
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

    interface ExistingSignerSecondCallback {
        fun onExistingSignerSecondClick(adapterPosition: Recepients)
    }
}