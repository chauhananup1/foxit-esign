package com.foxitesign.presentation.createDocuments.contactlist.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.framework.GlideApp
import contacts.core.entities.Contact

class PhoneBookAdapter(private val callback: Callback) :
    RecyclerView.Adapter<PhoneBookAdapter.ViewHolder>() {


    private var list: List<Contact> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<Contact>) {
        list = data
        notifyDataSetChanged()
    }

    // method for filtering our recyclerview items.
    fun filterList(filterList: ArrayList<Contact>) {

        list = filterList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        init {
            itemView.setOnClickListener {
                callback.onItemClicked(list[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.phone_book_item_view, parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        GlideApp.with(holder.itemView)
            .load(list[position].photoUri)
            .placeholder(R.drawable.ic_place_holder)
            .circleCrop()
            .into(holder.itemView.findViewById(R.id.imageView))
        holder.itemView.findViewById<TextView>(R.id.textView17).text =
            list[position].displayNamePrimary
    }

    override fun getItemCount(): Int {
        return list.size
    }

    interface Callback {
        fun onItemClicked(contact: Contact)
    }
}
