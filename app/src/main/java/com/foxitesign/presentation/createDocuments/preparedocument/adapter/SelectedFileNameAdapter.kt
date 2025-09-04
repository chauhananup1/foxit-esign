package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.SelectedFileNameRowItemBinding
import com.foxitesign.presentation.models.FilePathModel

class SelectedFileNameAdapter(private val changeLoadedDocumentCallback: ChangeLoadedDocumentCallback) :
    RecyclerView.Adapter<SelectedFileNameAdapter.ViewHolder>() {

    private var fileNameList: List<String> = ArrayList()
    private var selectedDocList: ArrayList<FilePathModel> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<String>, docList: java.util.ArrayList<FilePathModel>) {
        fileNameList = data
        selectedDocList = docList
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: SelectedFileNameRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(fileName: String) {
            binding.fileNameTv.text = fileName

            itemView.setOnClickListener {
                if (fileNameList.size > 1) {
                    changeLoadedDocumentCallback.onChangeLoadedDocumentItemClicked(selectedDocList.get(
                        adapterPosition).filePath,adapterPosition)
                }
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.selected_file_name_row_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData(fileNameList[position])

    }

    override fun getItemCount(): Int {
        return fileNameList.size
    }

    interface ChangeLoadedDocumentCallback {
        fun onChangeLoadedDocumentItemClicked(filePath: String?, adapterPosition: Int)
    }
}
