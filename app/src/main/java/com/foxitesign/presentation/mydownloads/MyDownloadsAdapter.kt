package com.foxitesign.presentation.mydownloads

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.MyDownloadsRowItemBinding
import xyz.database.SharedPreferenceManager
import xyz.utils.extensions.doVisible
import java.io.File

class MyDownloadsAdapter(
    private val myDownloadsCallback: MyDownloadsCallback,
    private val preferenceManager: SharedPreferenceManager,
) : RecyclerView.Adapter<MyDownloadsAdapter.ViewHolder>() {

    private var list: List<String> = ArrayList()
    private var isFrom: Boolean = false
    private var selectedPosition = -1

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: ArrayList<String>, isCheck: Boolean) {
        list = data
        isFrom = isCheck
        notifyDataSetChanged()
    }

    // method for filtering our recyclerview items.
    fun filterList(filterList: ArrayList<String>) {

        list = filterList
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: MyDownloadsRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(fileName: String) {
            if (isFrom) {

                binding.moreOptionImgBtn.doVisible()
            } else {
                binding.checkBox.doVisible()
            }
            val file = File(fileName)
            val strFileName = file.name
            binding.downloadedFileNameTv.text = strFileName
            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    if (preferenceManager.getDocumentType().equals("ReusableTemplate")) {
                        selectedPosition = adapterPosition
                        myDownloadsCallback.onSelectDownloadsClick(list[adapterPosition],
                            isChecked)
                        notifyDataSetChanged()
                    } else {
                        myDownloadsCallback.onSelectDownloadsClick(list[adapterPosition],
                            isChecked)
                    }
                } else {
                    myDownloadsCallback.onSelectDownloadsClick(list[adapterPosition],
                        isChecked)

                }
            }

            binding.checkBox.isChecked = selectedPosition == adapterPosition
        }

        init {
            itemView.setOnClickListener {
                if (!isFrom) {
                    myDownloadsCallback.onMyDownloadsClick(list[adapterPosition])
                }
            }
            binding.moreOptionImgBtn.setOnClickListener {
                myDownloadsCallback.onMoreOptionImageClick(list[adapterPosition],
                    binding.moreOptionImgBtn)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.my_downloads_row_item,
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

    interface MyDownloadsCallback {
        fun onMyDownloadsClick(fileName: String)
        fun onSelectDownloadsClick(fileName: String, isChecked: Boolean)
        fun onMoreOptionImageClick(fileName: String, moreOptionImgBtn: ImageView)
    }
}