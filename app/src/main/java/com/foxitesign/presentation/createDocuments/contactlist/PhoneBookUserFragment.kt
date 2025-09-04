package com.foxitesign.presentation.createDocuments.contactlist

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuInflater
import androidx.navigation.fragment.findNavController
import com.foxitesign.R
import com.foxitesign.databinding.FragmentPhoneBookUserBinding
import com.foxitesign.presentation.createDocuments.addsigner.AddSignerFragment
import com.foxitesign.presentation.createDocuments.contactlist.adapter.PhoneBookAdapter
import contacts.core.Contacts
import contacts.core.entities.Contact
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.doBack
import xyz.utils.extensions.doGone
import xyz.utils.extensions.doVisible
import xyz.utils.extensions.showToast
import xyz.utils.permission.PermissionDelegates
import java.util.*

class PhoneBookUserFragment : BaseFragment<FragmentPhoneBookUserBinding>(),
    PhoneBookAdapter.Callback {
    private val preferenceManager: SharedPreferenceManager by inject()
    private var sortedContactsList: List<Contact> = ArrayList()
    val adapter = PhoneBookAdapter(this)

    override fun getLayoutRes(): Int {
        return R.layout.fragment_phone_book_user
    }

    override fun activityCreated() {
        setHasOptionsMenu(true)
    }

    override fun onFragmentAttach(context: Context) {

    }

    override fun onViewReady(savedInstanceState: Bundle?) {
        askForPermissions(object : PermissionDelegates {
            override fun onPermissionGranted(permissions: List<String>) {
                val contacts = Contacts(requireContext()).query().find()
                sortedContactsList = contacts.sortedBy { it.displayNamePrimary }
                adapter.setList(sortedContactsList)
                binding.recyclerView.adapter = adapter
            }

            override fun onPermissionDenied(permissions: List<String>) {
                showToast("Please provide contacts permission")
            }

        }, arrayOf(Manifest.permission.READ_CONTACTS))

        setListener()
    }

    private fun setListener() {

        binding.searchImg.setOnClickListener {
            binding.textView48.doGone()
            binding.enterSearchEt!!.doVisible()
        }
        binding.enterSearchEt!!.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s!!.length > 1) {
                    filter(s.toString())
                }
            }

            override fun afterTextChanged(editable: Editable?) {
            }
        })

        binding.backImg.setOnClickListener {
            doBack()
        }
    }

    private fun filter(text: String) {
        val filteredlist: ArrayList<Contact> = ArrayList()

        for (item in sortedContactsList) {
            if (item.displayNamePrimary != null) {
                if (item.displayNamePrimary!!.lowercase()
                        .contains(text.lowercase(Locale.getDefault()))
                ) {

                    filteredlist.add(item)
                }
            }

        }
        if (filteredlist.isEmpty()) {
           // showToast("No Data Found..")
        } else {
            //adapter.setList(filteredlist)
            adapter.filterList(filteredlist)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.search_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }


    override fun onItemClicked(contact: Contact) {
        navigateBackToAddSignerFragment(contact)
    }

    private fun navigateBackToAddSignerFragment(contact: Contact) {
        //Setting the result in the stateHandle of the previousBackStackEntry before navigating back to Fragment A
        //will allow Fragment A to access the result in the stateHandle of its currentBackStackEntry
        val savedStateHandle = findNavController().previousBackStackEntry?.savedStateHandle
        savedStateHandle?.set(AddSignerFragment.RESULT_FROM_FRAGMENT_CONTACTLIST, contact)
        findNavController().navigateUp()
        preferenceManager.setIsAddContactSheetOpen(true)
    }
}