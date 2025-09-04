package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.SelectedPartyNameRowItemBinding
import com.foxitesign.presentation.utils.getFieldPartyColor
import xyz.utils.extensions.doGone
import xyz.utils.extensions.doVisible

class SelectedPartyNameAdapter(private val partyColorCallback: PartyColorCallback) :
    RecyclerView.Adapter<SelectedPartyNameAdapter.ViewHolder>() {

    private var fileNameList: List<String> = ArrayList()

    private var partyName: String = ""
    private var selectedPosition = RecyclerView.NO_POSITION

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<String>) {
        fileNameList = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: SelectedPartyNameRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(name: String) {

            binding.partyNameTv.text = name
            binding.showColorView.setBackgroundColor(
                Color.parseColor(getFieldPartyColor(adapterPosition))
            )
            if (selectedPosition == adapterPosition) {
                binding.colorSelectedPartyImg.doVisible()
            } else {
                binding.colorSelectedPartyImg.doGone()
            }
            itemView.setOnClickListener {
                notifyItemChanged(selectedPosition)
                selectedPosition = layoutPosition
                notifyItemChanged(selectedPosition)
                partyName = name
                when (adapterPosition) {
                    0 -> {

                        partyColorCallback.onPartyClicked("#92CAF7", partyName, adapterPosition)
                    }
                    1 -> {

                        partyColorCallback.onPartyClicked("#92F7BE", partyName, adapterPosition)
                    }
                    2 -> {

                        partyColorCallback.onPartyClicked("#F7BE92", partyName, adapterPosition)
                    }
                    3 -> {

                        partyColorCallback.onPartyClicked("#D2F792", partyName, adapterPosition)
                    }
                    4 -> {

                        partyColorCallback.onPartyClicked("#F092F7", partyName, adapterPosition)
                    }
                    5 -> {

                        partyColorCallback.onPartyClicked("#F79292", partyName, adapterPosition)
                    }
                    6 -> {

                        partyColorCallback.onPartyClicked("#F7F792", partyName, adapterPosition)
                    }
                    7 -> {

                        partyColorCallback.onPartyClicked("#84F580", partyName, adapterPosition)
                    }
                    8 -> {

                        partyColorCallback.onPartyClicked("#80F1E9", partyName, adapterPosition)
                    }
                    else -> {

                        partyColorCallback.onPartyClicked("#B5A4F8", partyName, adapterPosition)
                    }
                }

            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.selected_party_name_row_item,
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

    interface PartyColorCallback {
        fun onPartyClicked(colorString: String, partyName: String, adapterPosition: Int)
    }
}
