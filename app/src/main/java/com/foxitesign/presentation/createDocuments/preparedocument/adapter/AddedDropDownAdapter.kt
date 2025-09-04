package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddDropDownRowItemBinding

class AddedDropDownAdapter(private val deleteAddedValueCallback: DeleteAddedValueCallback) :
    RecyclerView.Adapter<AddedDropDownAdapter.ViewHolder>() {

    private var addedDropDownValueList: List<String> = ArrayList()


    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<String>) {
        addedDropDownValueList = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: AddDropDownRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(value: String) {

            binding.addedValueTv.text = value
            binding.deleteAddedValue.setOnClickListener {
                deleteAddedValueCallback.onDeleteButtonClicked(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.add_drop_down_row_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData(addedDropDownValueList[position])

    }

    override fun getItemCount(): Int {
        return addedDropDownValueList.size
    }

    interface DeleteAddedValueCallback {
        fun onDeleteButtonClicked(adapterPosition: Int)
    }
}
