package com.foxitesign.presentation.createDocuments.addsigner.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.EmailGroupRowItemBinding
import xyz.core.createdocuments.domain.AllEmailGroup

class GetAllEmailsGroupAdapter(
    private val groupClickListener: GroupClickListener
) : RecyclerView.Adapter<GetAllEmailsGroupAdapter.ViewHolder>() {

    private var list: List<AllEmailGroup> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<AllEmailGroup>) {
        list = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: EmailGroupRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(data: AllEmailGroup) {
            binding.emailGroupTv.text = data.groupName
            binding.numberOfPartiesTV.text = data.parties.size.toString() + " " + "parties"
            data.parties.size.toString()
        }

        init {
            itemView.setOnClickListener {
                groupClickListener.onGroupClick(list[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.email_group_row_item,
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

    interface GroupClickListener {
        fun onGroupClick(positionData: AllEmailGroup)
    }
}