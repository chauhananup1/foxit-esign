package com.foxitesign.presentation.dashboard.tmplates.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.TemplatesRowItemBinding
import com.foxitesign.presentation.dashboard.tmplates.TemplatesListForMoreSelectionFragment
import xyz.core.templates.domain.Templates
import java.util.*


class TemplatesMoreSelectionAdapter(
    private val selectTemplateClickListener: SelectTemplateClickListener,
    private val templatesListForMoreSelectionFragment: TemplatesListForMoreSelectionFragment,
) :
    RecyclerView.Adapter<TemplatesMoreSelectionAdapter.ViewHolder>() {

    private var list: ArrayList<Templates> = ArrayList()
    private var selectedTempList: ArrayList<Int> = ArrayList()
    var isSelectedAll: Boolean = false

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: ArrayList<Templates>) {
        list = data
        notifyDataSetChanged()
    }

    // method for filtering our recyclerview items.
    fun filterList(filterList: ArrayList<Templates>) {

        list = filterList
        notifyDataSetChanged()
    }

    fun selectAll() {
        if (list.size > 50) {
            templatesListForMoreSelectionFragment.showAlert("Template selection limit exceeded. You cannot select more than 50 templates.")
        }
        isSelectedAll = true
        templatesListForMoreSelectionFragment.selectedTemplatesList.clear()
        isItemSelected()
        notifyDataSetChanged()

    }

    fun unSelectAll() {
        isSelectedAll = false
        isItemSelected()
        templatesListForMoreSelectionFragment.selectedTemplatesList.clear()
        notifyDataSetChanged()
    }

    private fun isItemSelected() {
        list.forEachIndexed { Index, templates ->
            val itemSelection: Templates = templates
            if (Index <= 30 && isSelectedAll) {
                templatesListForMoreSelectionFragment.selectedTemplatesList.add(itemSelection.templateId)
                itemSelection.isChecked = true
            } else {
                itemSelection.isChecked = false
            }
            list[Index] = itemSelection
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: ArrayList<Templates>, selectedData: ArrayList<Int>) {
        data.reverse()
        list = data
        selectedTempList = selectedData
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: TemplatesRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(data: Templates) {

            binding.templateNameTv.text = data.templateName
            val name =
                "Author:" + "${data.templateCreatedBy.firstName} ${data.templateCreatedBy.lastName}"
            binding.autherNameTv.text = name
            binding.createdDateTv.text = "Created:" + getShortDate(data.templateCreationDate)
            binding.updateAtTv.text = "Updated:" + getShortDate(data.templateLastUpdateDate)

            if (selectedTempList.isNotEmpty()) {
                if (selectedTempList.contains(data.templateId)) {
                    list[adapterPosition].isChecked = true
                    binding.selectTemplateCheckBox.isChecked =  list[adapterPosition].isChecked
                }
            } else {
                binding.selectTemplateCheckBox.isChecked = list[adapterPosition].isChecked

            }
            //binding.selectTemplateCheckBox.isChecked = isSelectedAll
        }

        init
        {

            binding.selectTemplateCheckBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectTemplateClickListener.onSelectTemplateClick(list[adapterPosition].templateId,
                        isChecked)
                    list[adapterPosition].isChecked = isChecked
                    selectTemplateClickListener.onTemplateClick(list[adapterPosition].templateId)
                } else {
                    selectTemplateClickListener.onSelectTemplateClick(list[adapterPosition].templateId,
                        isChecked)
                    list[adapterPosition].isChecked = isChecked
                    selectTemplateClickListener.onTemplateClick(list[adapterPosition].templateId)
                }
            }

            itemView.setOnClickListener {
                selectTemplateClickListener.onTemplateClick(list[adapterPosition].templateId)
            }
        }


        private fun getShortDate(ts: Long?): String {
            if (ts == null) return ""
            val calendar = Calendar.getInstance(Locale.getDefault())
            calendar.timeInMillis = ts
            return android.text.format.DateFormat.format("MMMM dd, yyyy", calendar).toString()
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.templates_row_item,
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
    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
    interface SelectTemplateClickListener {

        fun onSelectTemplateClick(templateId: Int, isChecked: Boolean)

        fun onTemplateClick(templateId: Int)


    }
}