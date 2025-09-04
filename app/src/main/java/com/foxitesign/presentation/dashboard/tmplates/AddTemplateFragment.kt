package com.foxitesign.presentation.dashboard.tmplates

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddDocumentFragmentBinding
import com.foxitesign.presentation.dashboard.tmplates.adapter.AddedTemplateAdapter
import com.foxitesign.presentation.models.DownloadedTemplateModel
import com.foxitesign.presentation.utils.CameraResultCallback
import com.foxitesign.presentation.utils.creteTemplateDialoge
import org.koin.android.ext.android.inject
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.doBack
import xyz.utils.extensions.doGone
import java.util.*


class AddTemplateFragment : BaseFragment<AddDocumentFragmentBinding>(),
    AddedTemplateAdapter.Callback {

    private val selectedDocumentList: ArrayList<DownloadedTemplateModel> = ArrayList()
    private val preferenceManager: SharedPreferenceManager by inject()

   // private val adapter = AddedTemplateAdapter(this, this)
    val list = mutableListOf<Int>()
    var downloadedTemplateList: ArrayList<DownloadedTemplateModel> = ArrayList()
    override fun getLayoutRes(): Int = R.layout.add_document_fragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val args = arguments

//        downloadedTemplateList = args!!.getParcelableArrayList("DownloadedTemplateList")!!
//        if (downloadedTemplateList.size > .0) {
//            updateDocumentList(downloadedTemplateList)
//
//        }
    }

    override fun activityCreated() {

//        setHasOptionsMenu(true)
    }

    override fun onFragmentAttach(context: Context) {
    }

    // private val args: AddDocumentFragmentArgs by navArgs()
    @SuppressLint("Range", "ResourceType")
    override fun onViewReady(savedInstanceState: Bundle?) {


        //binding.addedDocumentRecyclerView.adapter = adapter
        setupInitViews()
        setListener()
        setItemTouchHelper()
        val itemTouchHelper = ItemTouchHelper(simpleCallback)
        itemTouchHelper.attachToRecyclerView(binding.addedDocumentRecyclerView)
        preferenceManager.setInPersonSignning(false)
        preferenceManager.setEnforceSigningSequence(false)
        preferenceManager.setEmailGroupAdded(false)
    }

    private fun setupInitViews() {
        if (preferenceManager.getDocumentType().equals(getString(R.string.reusable_string))) {
            binding.toolbarTitleTv.text = getString(R.string.template_first_page_title)
            binding.pageTitleTv.text = getString(R.string.overview)
            binding.pageSubtitleTv.text = getString(R.string.you_may_add_more_templates)
            binding.addMoreDocumentBtn.doGone()
        }

    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        if (requestCode == DashboardActivity.REQUEST_CODE && resultCode == Activity.RESULT_OK) {
//
//            createPdf(cameraFilePath)
//        } else if (requestCode == DashboardActivity.REQUEST_CODE_GALLERY && resultCode == Activity.RESULT_OK) {
//            val selectedImageUri: Uri? = data?.data
//
//            val picturePath = getPath(
//                requireContext(),
//                selectedImageUri!!
//            )
//            cameraFilePath = picturePath
//            createPdf(picturePath)
//        } else if (requestCode == DashboardActivity.REQUEST_FILE && resultCode == Activity.RESULT_OK) {
//
//            val uri = data!!.data
//            val path = getFilePath(requireContext(), uri!!)
//
//            val filePathModel =
//                FilePathModel(path!!, path)
//            selectedDocumentList.add(filePathModel)
//            adapter.setList(selectedDocumentList)
//        }
        super.onActivityResult(requestCode, resultCode, data)
    }


    var cameraFilePath: String = ""
    private fun setListener() {

        binding.addMoreDocumentBtn.setOnClickListener {
            cameraFilePath = ""
            creteTemplateDialoge(object : CameraResultCallback {
                override fun cameraFilePath(path: String) {
                    cameraFilePath = path
                }
            })
        }
        binding.firstNextBtn.setOnClickListener {
//            if (preferenceManager.getDocumentType()!! == getString(R.string.reusable_string)) {
//                val bundle = Bundle()
//                bundle.putParcelableArrayList("SelectedFileList", selectedDocumentList)
//                findNavController().navigate(
//                    R.id.action_addDocummentFragment_to_addSignerForTemplatesFragment,
//                    bundle
//                )
//            } else {
//                val bundle = Bundle()
//                bundle.putParcelableArrayList("SelectedFileList", selectedDocumentList)
//                findNavController().navigate(
//                    R.id.action_addDocummentFragment_to_addSignerFragment,
//                    bundle
//                )
//            }
        }

        binding.backImg.setOnClickListener {
            doBack()
        }
    }

    private fun updateDocumentList(downloadedTemplateList: ArrayList<DownloadedTemplateModel>) {

        //adapter.setList(downloadedTemplateList)
    }


    private fun setItemTouchHelper() {


        ItemTouchHelper(object : ItemTouchHelper.Callback() {

            // the limit of swipe, same as the delete button in item 100dp
            private val limitScrollX = dipToPx(100f, requireContext())
            private var currentScrollX = 0
            private var currentScrollXWhenInActive = 0
            private var initXWhenInActive = 0f
            private var firstInActive = false

            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
            ): Int {
                val dragFlags = 0
                val swipeFlags = ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                return makeMovementFlags(dragFlags, swipeFlags)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder,
            ): Boolean {

                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder): Float {
                return Integer.MAX_VALUE.toFloat()
            }

            override fun getSwipeEscapeVelocity(defaultValue: Float): Float {
                return Integer.MAX_VALUE.toFloat()
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean,
            ) {

                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {

                    if (dX == 0f) {
                        currentScrollX = viewHolder.itemView.scrollX
                        firstInActive = true
                    }

                    if (isCurrentlyActive) {
                        // swipe with finger

                        var scrollOffset = currentScrollX + (-dX).toInt()
                        if (scrollOffset > limitScrollX) {
                            scrollOffset = limitScrollX
                        } else if (scrollOffset < 0) {
                            scrollOffset = 0
                        }

                        viewHolder.itemView.scrollTo(scrollOffset, 0)

                    } else {

                        // swipe with auto animation
                        if (firstInActive) {
                            firstInActive = false
                            currentScrollXWhenInActive = viewHolder.itemView.scrollX
                            initXWhenInActive = dX
                        }

                        if (viewHolder.itemView.scrollX < limitScrollX) {
                            viewHolder.itemView.scrollTo(
                                (currentScrollXWhenInActive * dX / initXWhenInActive).toInt(),
                                0
                            )
                        }
                    }
                }
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
            ) {
                super.clearView(recyclerView, viewHolder)

                if (viewHolder.itemView.scrollX > limitScrollX) {
                    viewHolder.itemView.scrollTo(0, 0)
                } else if (viewHolder.itemView.scrollX < 0) {
                    viewHolder.itemView.scrollTo(0, 0)
                }
            }

            override fun onChildDrawOver(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder?,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean,
            ) {
                super.onChildDrawOver(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }

        }).apply {
            attachToRecyclerView(binding.addedDocumentRecyclerView)
        }


    }

    private fun dipToPx(dipValue: Float, context: Context): Int {
        return (dipValue * context.resources.displayMetrics.density).toInt()
    }


    private var simpleCallback = object :
        ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP or (ItemTouchHelper.DOWN), 0) {
        override fun onMove(
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder,
            target: RecyclerView.ViewHolder,
        ): Boolean {
            val fromPosition = viewHolder.adapterPosition
            val toPosition = target.adapterPosition
            Collections.swap(selectedDocumentList, fromPosition, toPosition)
            //adapter.notifyItemMoved(fromPosition, toPosition)

            return true
        }

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            TODO("Not yet implemented")
        }

    }


    private fun showAlert(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog, null)
        val button = view.findViewById<Button>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        button.setOnClickListener {
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }

    override fun onItemAddedTemplateAdapterDelete(
        filePathModel: DownloadedTemplateModel,
        adapterPosition: Int
    ) {

    }

    override fun onEnvelopeName(templateName: String?) {

    }
}

