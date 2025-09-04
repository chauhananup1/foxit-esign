package com.foxitesign.presentation.dashboard.tmplates.adapter

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddDocumentRowItemBinding
import com.foxitesign.presentation.createDocuments.selectfiles.AddDocumentFragment
import com.foxitesign.presentation.models.DownloadedTemplateModel


class AddedTemplateAdapter(
    private val callback: Callback,
    private val addDocumentFragment: AddDocumentFragment,
) :
    RecyclerView.Adapter<AddedTemplateAdapter.ViewHolder>() {

    private var list: List<DownloadedTemplateModel> = ArrayList()


    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<DownloadedTemplateModel>) {
        list = data

        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: AddDocumentRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(selectedDocumentList: DownloadedTemplateModel) {
            val bitmap = convertStringToBitmap(selectedDocumentList.ImageBitmap)
            binding.thumbnailImg.setImageBitmap(bitmap)

            binding.fileNameTv.text = selectedDocumentList.templateName
            binding.pageNumberTv.text = "Page ${selectedDocumentList.numberOfPages}"

            //callback.onEnvelopeName(selectedDocumentList.templateName)

        }

        private fun convertStringToBitmap(string: String?): Bitmap? {
            val byteArray1: ByteArray = Base64.decode(string, Base64.DEFAULT)
            return BitmapFactory.decodeByteArray(byteArray1, 0,
                byteArray1.size)
        }


        init {
            binding.deleteLayout.setOnClickListener {
                callback.onItemAddedTemplateAdapterDelete(list[adapterPosition],adapterPosition)
            }
            binding.crossImgBtn.setOnClickListener {
                callback.onItemAddedTemplateAdapterDelete(list[adapterPosition], adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.add_document_row_item,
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
        fun onItemAddedTemplateAdapterDelete(
            filePathModel: DownloadedTemplateModel,
            adapterPosition: Int
        )
        fun onEnvelopeName(templateName: String?)
    }
}