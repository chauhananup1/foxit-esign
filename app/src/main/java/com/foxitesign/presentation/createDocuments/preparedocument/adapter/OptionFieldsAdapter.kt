package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.OptionFieldRowItemBinding
import com.foxitesign.framework.GlideApp
import com.foxitesign.presentation.models.DragData

class OptionFieldsAdapter(private val callback: Callback) :
    RecyclerView.Adapter<OptionFieldsAdapter.ViewHolder>() {

    private var imageList: List<Int> = ArrayList()
    private var titleList: List<String> = ArrayList()
    var bgColor: String = ""

    @SuppressLint("NotifyDataSetChanged")
    fun setList(dataImages: List<Int>, dataTitle: List<String>, colorString: String) {
        imageList = dataImages
        titleList = dataTitle
        bgColor = colorString
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: OptionFieldRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(i: Int) {
            GlideApp.with(binding.optionImage!!)
                .load(i)
                .placeholder(R.drawable.ic_place_holder)
                .into(binding.optionImage)
            binding.optionTitle!!.text = titleList[adapterPosition]

            binding.optionImage.setColorFilter(Color.parseColor(bgColor))

//            binding.itemCardView!!.setOnLongClickListener { view: View ->
//                val item = ClipData.Item(titleList[adapterPosition])
//                val dataToDrag = ClipData(
//                    titleList[adapterPosition],
//                    arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN),
//                    item
//                )
//                val maskShadow = MaskDragShadowBuilder(view)
//                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
//
//                    view.startDrag(dataToDrag, maskShadow, view, 0)
//                } else {
//
//                    view.startDragAndDrop(dataToDrag, maskShadow, view, 0)
//                }
//                return@setOnLongClickListener true
//            }
        }


        init {

            itemView.setOnLongClickListener { view: View ->

                val shape = binding.itemCardView
                val state = DragData(titleList[adapterPosition], bgColor)
                val shadow = View.DragShadowBuilder(shape)
                ViewCompat.startDragAndDrop(shape!!, null, shadow, state, 0)
                return@setOnLongClickListener true
            }
            itemView.setOnClickListener {
                callback.onItemClicked(titleList[adapterPosition], bgColor)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.option_field__row_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData(imageList[position])

    }

    override fun getItemCount(): Int {
        return imageList.size
    }

    interface Callback {
        fun onItemClicked(title: String, bgColor: String)
    }
}
