package com.foxitesign.presentation.createDocuments.selectfiles

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddDocumentFragmentBinding
import com.foxitesign.presentation.createDocuments.selectfiles.adapter.AddedDocumentAdapter
import com.foxitesign.presentation.dashboard.DashboardActivity
import com.foxitesign.presentation.dashboard.tmplates.adapter.AddedTemplateAdapter
import com.foxitesign.presentation.models.DownloadedTemplateModel
import com.foxitesign.presentation.models.FilePathModel
import com.foxitesign.presentation.utils.*
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Image
import kotlinx.coroutines.*
import org.koin.android.ext.android.inject
import xyz.core.templates.domain.TemplatePartyPermission
import xyz.database.SharedPreferenceManager
import xyz.utils.base.BaseFragment
import xyz.utils.extensions.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.*


class AddDocumentFragment : BaseFragment<AddDocumentFragmentBinding>(),
    AddedDocumentAdapter.Callback, AddedTemplateAdapter.Callback {

    private val selectedDocumentList: ArrayList<FilePathModel> = ArrayList()
    private val preferenceManager: SharedPreferenceManager by inject()
    private var temPreferenceManager: TemPreferenceManager? = null
    private var finalList: ArrayList<DownloadedTemplateModel> = ArrayList()

    private val adapter = AddedDocumentAdapter(this, this)
    private val addedTemplateAdapter = AddedTemplateAdapter(this, this)
    val list = mutableListOf<Int>()

    override fun getLayoutRes(): Int = R.layout.add_document_fragment

    override fun activityCreated() {
    }

    override fun onFragmentAttach(context: Context) {
    }

    // private val args: AddDocumentFragmentArgs by navArgs()
    @SuppressLint("Range", "ResourceType")
    override fun onViewReady(savedInstanceState: Bundle?) {

//        val currentBackStackEntry = findNavController().currentBackStackEntry
//        val savedStateHandle = currentBackStackEntry?.savedStateHandle
//        savedStateHandle?.getLiveData<ArrayList<DownloadedTemplateModel>>(
//            RESULT_FROM_FRAGMENT_ADD_MORE_TEMP)
//            ?.observe(currentBackStackEntry, androidx.lifecycle.Observer { result ->
//                // addMoreTemplates(result)
//                setUpData(result)
//            })
//
        setupInitViews()
        updateDocumentList()
        setUpData()
        setListener()
        setItemTouchHelper()
        val itemTouchHelper = ItemTouchHelper(simpleCallback)
        itemTouchHelper.attachToRecyclerView(binding.addedDocumentRecyclerView)
        preferenceManager.setInPersonSignning(false)
        preferenceManager.setEnforceSigningSequence(false)
        preferenceManager.setEmailGroupAdded(false)
    }


    private fun setUpData() {
        if (preferenceManager.getFromTemplate().equals("TemplatesListForMoreSelectionFragment")) {
            binding.addedDocumentRecyclerView.adapter = addedTemplateAdapter
            finalList.clear()
            val list = temPreferenceManager!!.getArrayList("DownloadedTemplateList")
            val hashSet: HashSet<DownloadedTemplateModel> = HashSet(list)
            finalList.addAll(hashSet)
            setTemplateAdapter(finalList)
            val commaSeperatedString = finalList.joinToString { "\'${it.templateName}\'" }
            setUpViews()
            binding.templatesNameTv.text = commaSeperatedString
            preferenceManager.setEnvelopeName(commaSeperatedString)
        } else if (preferenceManager.getFromTemplate().equals("FromTemplate")) {
            binding.addedDocumentRecyclerView.adapter = addedTemplateAdapter
            finalList.clear()
            val list = temPreferenceManager!!.getArrayList("DownloadedTemplateList")
            val hashSet: HashSet<DownloadedTemplateModel> = HashSet(list)
            finalList.addAll(hashSet)
            setTemplateAdapter(finalList)
            val commaSeperatedString = finalList.joinToString { "\'${it.templateName}\'" }
            setUpViews()
            binding.templatesNameTv.text = commaSeperatedString
            preferenceManager.setEnvelopeName(commaSeperatedString)
        } else if (preferenceManager.getDocumentType()
                .equals(getString(R.string.reusable_string))
        ) {
            binding.toolbarTitleTv.text = getString(R.string.template_first_page_title)
            binding.pageTitleTv.text = getString(R.string.overview)
            binding.pageSubtitleTv.text = getString(R.string.you_may_add_more_templates)
            binding.addMoreDocumentBtn.doGone()
            selectedDocumentList.clear()
            val filePathModel =
                FilePathModel(preferenceManager.getFilePath()!!, preferenceManager.getFilePath()!!)
            selectedDocumentList.add(filePathModel)
            adapter.setList(selectedDocumentList)
        } else if (preferenceManager.getDocumentType().equals("TemplateCreated")) {
            binding.addedDocumentRecyclerView.adapter = addedTemplateAdapter
            finalList.clear()
            binding.homeTv.doVisible()
            binding.backImg.doGone()
            val list = temPreferenceManager!!.getArrayList("DownloadedTemplateList")
            val hashSet: HashSet<DownloadedTemplateModel> = HashSet(list)
            finalList.addAll(hashSet)
            setTemplateAdapter(finalList)
            val commaSeperatedString = finalList.joinToString { "\'${it.templateName}\'" }
            setUpViews()
            binding.templatesNameTv.text = commaSeperatedString
            preferenceManager.setEnvelopeName(commaSeperatedString)
        } else if (preferenceManager.getDocumentFromMyDownload().equals("MyDownload")) {
            val list = temPreferenceManager!!.getSaveMyDownloadsArrayList("MyDownloadsArrayList")

            for (item in list) {
                val filePathModel =
                    FilePathModel(item, item)
                selectedDocumentList.add(filePathModel)
            }
            adapter.setList(selectedDocumentList)
        } else if (preferenceManager.isForDraft()) {
            val list = temPreferenceManager!!.getSaveMyDownloadsArrayList("draftDocumentList")

            for (item in list) {
                val filePathModel =
                    FilePathModel(item, item)
                selectedDocumentList.add(filePathModel)
            }
            adapter.setList(selectedDocumentList)
        } else if (preferenceManager.isForDraft()) {
            selectedDocumentList.clear()
            val filePathModel =
                FilePathModel(preferenceManager.getFilePath()!!,
                    preferenceManager.getFilePath()!!)
            selectedDocumentList.add(filePathModel)
            adapter.setList(selectedDocumentList)
        } else {
            if (preferenceManager.getDocumentType().equals("Normal")) {
                adapter.setList(selectedDocumentList)
            } else {
                selectedDocumentList.clear()
                val filePathModel =
                    FilePathModel(preferenceManager.getFilePath()!!,
                        preferenceManager.getFilePath()!!)
                selectedDocumentList.add(filePathModel)
                adapter.setList(selectedDocumentList)
            }
        }
    }

    private fun setUpViews() {
        binding.toolbarTitleTv.text = getString(R.string.template_first_page_title)
        binding.pageTitleTv.text = getString(R.string.overview)
        binding.pageSubtitleTv.text = getString(R.string.you_may_add_more_templates)
        binding.addMoreDocumentBtn.text = getString(R.string.add_template)
        binding.addMoreDocumentBtn.doGone()
        binding.addMoreTempBtn.doVisible()

        binding.envelopeNameParentLayout.doVisible()
    }

    private fun setupInitViews() {
        temPreferenceManager = TemPreferenceManager(requireContext())
        binding.addedDocumentRecyclerView.adapter = adapter

    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == DashboardActivity.REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            GlobalScope.launch(Dispatchers.IO) {

                GlobalScope.launch(Dispatchers.Main) {
                    showProgressDialog()
                }
                createPdf(cameraFilePath)
            }
            // createPdf(cameraFilePath)
        } else if (requestCode == DashboardActivity.REQUEST_CODE_GALLERY && resultCode == Activity.RESULT_OK) {
            val selectedImageUri: Uri? = data?.data

            val picturePath = getPath(
                requireContext(),
                selectedImageUri!!
            )
            cameraFilePath = picturePath

            GlobalScope.launch(Dispatchers.IO) {

                GlobalScope.launch(Dispatchers.Main) {
                    showProgressDialog()
                }
                createPdf(picturePath)
            }

        } else if (requestCode == DashboardActivity.REQUEST_FILE && resultCode == Activity.RESULT_OK) {

            val uri = data!!.data
            val path = getFilePath(requireContext(), uri!!)
            val filePathModel =
                FilePathModel(path!!, path)
            selectedDocumentList.add(filePathModel)
            adapter.setList(selectedDocumentList)
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    private fun getFilePath(context: Context, contentUri: Uri): String? {
        try {
            val filePathColumn = arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.TITLE,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_ADDED,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
            )

            val returnCursor = contentUri.let {
                context.contentResolver.query(
                    it,
                    filePathColumn,
                    null,
                    null,
                    null
                )
            }

            if (returnCursor != null) {

                returnCursor.moveToFirst()
                val nameIndex = returnCursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                val name = returnCursor.getString(nameIndex)
                val file = File(context.cacheDir, name)
                val inputStream = context.contentResolver.openInputStream(contentUri)
                val outputStream = FileOutputStream(file)
                var read: Int
                val maxBufferSize = 1 * 1024 * 1024
                val bytesAvailable = inputStream!!.available()

                val bufferSize = Integer.min(bytesAvailable, maxBufferSize)
                val buffers = ByteArray(bufferSize)

                while (inputStream.read(buffers).also { read = it } != -1) {
                    outputStream.write(buffers, 0, read)
                }

                inputStream.close()
                outputStream.close()
                return file.absolutePath
            } else {
                Log.d("", "returnCursor is null")
                return null
            }
        } catch (e: Exception) {
            Log.d("", "exception caught at getFilePath(): $e")
            return null
        }
    }

    var cameraFilePath: String = ""
    private fun setListener() {

        binding.homeTv.setOnClickListener {

            preferenceManager.setFromTemplate("")
            preferenceManager.setDocumentType("")
            val intent = Intent(requireContext(), DashboardActivity::class.java)
            startActivity(intent)
            activity!!.finishAffinity()
        }

        binding.addMoreTempBtn.setOnClickListener {
            preferenceManager.setFromTemplate("TemplatesListForMoreSelectionFragment")
            temPreferenceManager!!.saveArrayList(finalList,
                "DownloadedTemplateList")
            findNavController().navigate(
                R.id.action_addDocummentFragment_to_templatesListForMoreSelectionFragment
            )
        }

        binding.addMoreDocumentBtn.setOnClickListener {
            cameraFilePath = ""
            uploadDocumentDialog(object : CameraResultCallback {
                override fun cameraFilePath(path: String) {
                    cameraFilePath = path
                }
            })
        }
        binding.firstNextBtn.setOnClickListener {

            if (preferenceManager.getDocumentType()!! == getString(R.string.reusable_string)) {
                val bundle = Bundle()
                bundle.putParcelableArrayList("SelectedFileList", selectedDocumentList)
                findNavController().navigate(
                    R.id.action_addDocummentFragment_to_addSignerForTemplatesFragment,
                    bundle
                )
            } else if (preferenceManager.getFromTemplate()
                    .equals("TemplatesListForMoreSelectionFragment") || preferenceManager.getFromTemplate()
                    .equals("FromTemplate")
            ) {
                val localFinalList: ArrayList<DownloadedTemplateModel> = ArrayList()
                val partyPerMissionList: ArrayList<TemplatePartyPermission> = ArrayList()

                for (item in finalList) {

                    for (partyper in item.templatePartyPermissions) {
                        val partyPermissions = TemplatePartyPermission(
                            partyper.partyId,
                            partyper.partySequence,
                            partyper.templateId,
                            partyper.templatePermissions,
                            partyper.template_party_id
                        )
                        partyPerMissionList.add(partyPermissions)
                    }
                    val downloadedTemplateTempModel = DownloadedTemplateModel(
                        item.templateName,
                        item.numberOfPages,
                        item.templateId,

                        item.ImageBitmap,
                        partyPerMissionList
                    )
                    localFinalList.add(downloadedTemplateTempModel)
                }


                temPreferenceManager!!.saveArrayList(localFinalList,
                    "DownloadedTemplateList")
                findNavController().navigate(
                    R.id.action_addDocummentFragment_to_addSignerFragment
                )
            } else if (preferenceManager.getDocumentType().equals("TemplateCreated")) {
                val localFinalList: ArrayList<DownloadedTemplateModel> = ArrayList()
                val partyPerMissionList: ArrayList<TemplatePartyPermission> = ArrayList()

                for (item in finalList) {

                    for (partyper in item.templatePartyPermissions) {
                        val partyPermissions = TemplatePartyPermission(
                            partyper.partyId,
                            partyper.partySequence,
                            partyper.templateId,
                            partyper.templatePermissions,
                            partyper.template_party_id
                        )
                        partyPerMissionList.add(partyPermissions)
                    }
                    val downloadedTemplateTempModel = DownloadedTemplateModel(
                        item.templateName,
                        item.numberOfPages,
                        item.templateId,

                        item.ImageBitmap,
                        partyPerMissionList
                    )
                    localFinalList.add(downloadedTemplateTempModel)
                }


                temPreferenceManager!!.saveArrayList(localFinalList,
                    "DownloadedTemplateList")
                findNavController().navigate(
                    R.id.action_addDocummentFragment_to_addSignerFragment
                )
            } else {

                preferenceManager.setDocumentType("Normal")
                val bundle = Bundle()
                bundle.putParcelableArrayList("SelectedFileList", selectedDocumentList)
                findNavController().navigate(
                    R.id.action_addDocummentFragment_to_addSignerFragment,
                    bundle
                )
            }
        }

        binding.backImg.setOnClickListener {
            doBack()
        }

        binding.envelopeNameParentLayout.setOnClickListener {

            changeEnvelopeName(object : ChangeEnvelopeNameCallback {
                override fun envelopeName(path: String) {
                    binding.templatesNameTv.text = path
                    preferenceManager.setEnvelopeName(path)
                    // binding.documentNameTv.text = envelopeName
                    //fileNameList[0] = envelopeName
                    //selectedFileNameAdapter.notifyDataSetChanged()
                }
            })
        }
    }

    private fun updateDocumentList() {

    }

    private fun setTemplateAdapter(finalList: ArrayList<DownloadedTemplateModel>) {
        addedTemplateAdapter.setList(finalList)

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

    override fun onItemDelete(filePathModel: FilePathModel, adapterPosition: Int) {
        if (selectedDocumentList.size > 1) {
            selectedDocumentList.remove(filePathModel)
            //adapter.notifyDataSetChanged()
            adapter.notifyItemRemoved(adapterPosition)
        } else {
            showAlert(getString(R.string.removeFileError))
            //showToast(getString(R.string.removeFileError))
        }
    }

    override fun onItemAddedTemplateAdapterDelete(
        filePathModel: DownloadedTemplateModel,
        adapterPosition: Int,
    ) {
        if (finalList.size > 1) {
            finalList.remove(filePathModel)
            addedTemplateAdapter.notifyItemRemoved(adapterPosition)
        } else {
            showAlert(getString(R.string.removeFileError))
        }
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
            if (selectedDocumentList.size > 0) {
                Collections.swap(selectedDocumentList, fromPosition, toPosition)
                adapter.notifyItemMoved(fromPosition, toPosition)
            } else if (finalList.size > 0) {
                Collections.swap(finalList, fromPosition, toPosition)
                addedTemplateAdapter.notifyItemMoved(fromPosition, toPosition)
            }


            return true
        }

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            TODO("Not yet implemented")
        }

    }

    private fun createPdf(takenPhoto: String) {

        MainScope().launch {
            withContext(Dispatchers.Default) {
                val randomString = UUID.randomUUID().toString().substring(0, 15)

                val pdfPath = File(
                    requireContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                        .toString() + "/$randomString.pdf"
                )
                val pdfWriter = PdfWriter(pdfPath.absolutePath)
                val pdfDocument = PdfDocument(pdfWriter)
                val document = Document(pdfDocument)
                val steam = ByteArrayOutputStream()
                val photo = BitmapFactory.decodeFile(takenPhoto)
                photo.compress(Bitmap.CompressFormat.PNG, 100, steam)
                val bitmapData = steam.toByteArray()
                val imageData = ImageDataFactory.create(bitmapData)
                val image = Image(imageData)
                document.add(image)
                document.close()
                hideProgressDialog()
                preferenceManager.setFilePath(pdfPath.absolutePath)
                preferenceManager.setUrl(pdfPath.absolutePath)

                val filePathModel = FilePathModel(pdfPath.absolutePath, pdfPath.absolutePath)
                selectedDocumentList.add(filePathModel)
            }
            adapter.setList(selectedDocumentList)
        }


    }

    private fun showAlert(message: String) {
        val builder = AlertDialog.Builder(requireContext(), R.style.Theme_Custom_Dialog)
            .create()
        val view = layoutInflater.inflate(R.layout.alert_dialog, null)
        val button = view.findViewById<TextView>(R.id.button)
        val messageTv = view.findViewById<TextView>(R.id.messageTv)
        messageTv.text = message
        builder.setView(view)
        button.setOnClickListener {
            builder.dismiss()
        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()
    }


    override fun onEnvelopeName(templateName: String?) {


    }

    companion object {
        const val RESULT_FROM_FRAGMENT_ADD_MORE_TEMP = "RESULT_FROM_FRAGMENT_ADD_MORE_TEMP"
    }


}

