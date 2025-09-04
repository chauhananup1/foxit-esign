package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.GroupNameRowItemBinding
import com.foxitesign.presentation.models.GroupModel

class CheckboxAndRadioNameAdapter(private val groupCallback: GroupCallback) :
    RecyclerView.Adapter<CheckboxAndRadioNameAdapter.ViewHolder>() {
    private var list: List<GroupModel> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<GroupModel>) {
        list = data
        notifyDataSetChanged()
    }

    // method for filtering our recyclerview items.
    fun filterList(filterList: ArrayList<GroupModel>) {

        list = filterList
        notifyDataSetChanged()
    }


    inner class ViewHolder(private val binding: GroupNameRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(data: GroupModel) {
            binding.textView21.text = data.groupName
        }

        init {
            itemView.setOnClickListener {
                groupCallback.onExistingGroupClick(list[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.group_name_row_item,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData(list.get(position))
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface GroupCallback {
        fun onExistingGroupClick(adapterPosition: GroupModel)
    }
}