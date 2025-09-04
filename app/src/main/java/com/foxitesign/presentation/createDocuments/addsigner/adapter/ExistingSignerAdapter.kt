package com.foxitesign.presentation.createDocuments.addsigner.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.ExistingSignerRowItemBinding
import xyz.core.createdocuments.domain.Recepients

class ExistingSignerAdapter(
    private val existingSignerCallback: ExistingSignerCallback,
) : RecyclerView.Adapter<ExistingSignerAdapter.ViewHolder>() {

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

    inner class ViewHolder(private val binding: ExistingSignerRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(recepients: Recepients) {
            //binding.existingSignerEmailTv.text = recepients.emailId

            binding.existingSignerEmailTv.text= "${recepients.firstName} ${recepients.lastName}${" ("}${recepients.emailId}${")"}"

        }

        init {
            itemView.setOnClickListener {
                existingSignerCallback.onExistingSignerClick(list[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.existing_signer_row_item,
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

    interface ExistingSignerCallback {
        fun onExistingSignerClick(adapterPosition: Recepients)
    }
}