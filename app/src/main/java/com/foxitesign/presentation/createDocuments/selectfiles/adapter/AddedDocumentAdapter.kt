package com.foxitesign.presentation.createDocuments.selectfiles.adapter

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.media.ThumbnailUtils
import android.os.ParcelFileDescriptor
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.AddDocumentRowItemBinding
import com.foxitesign.presentation.createDocuments.selectfiles.AddDocumentFragment
import com.foxitesign.presentation.models.FilePathModel
import java.io.File


class AddedDocumentAdapter(
    private val callback: Callback,
    private val addDocumentFragment: AddDocumentFragment,
) :
    RecyclerView.Adapter<AddedDocumentAdapter.ViewHolder>() {

    private var list: List<FilePathModel> = ArrayList()

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: List<FilePathModel>) {
        list = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: AddDocumentRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private var pageCount: Int? = null
        var file: File? = null
        fun setData(selectedDocumentList: FilePathModel) {
            file = File(selectedDocumentList.filePath!!)
            val thumbSize = 128
            val ei = ExifInterface(selectedDocumentList.thumbNailPath!!)
            val orientation: Int = ei.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_UNDEFINED
            )

            if (!selectedDocumentList.thumbNailPath!!.contains(".pdf")) {
                val thumbImage: Bitmap = ThumbnailUtils.extractThumbnail(
                    BitmapFactory.decodeFile(selectedDocumentList.thumbNailPath),
                    thumbSize,
                    thumbSize
                )
                val rotatedBitmap: Bitmap? = when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(thumbImage, 90F)
                    ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(
                        thumbImage,
                        180F
                    )
                    ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(
                        thumbImage,
                        270F
                    )
                    ExifInterface.ORIENTATION_NORMAL -> thumbImage
                    else -> thumbImage
                }
                binding.thumbnailImg.setImageBitmap(rotatedBitmap)

            } else {

                val bitmaps = pdfToBitmap(file!!)
                if (bitmaps != null) {
                    binding.thumbnailImg.setImageBitmap(bitmaps)
                }
            }

            val filename: String =
                selectedDocumentList.filePath!!.substring(selectedDocumentList.filePath!!.lastIndexOf(
                    "/") + 1)
            binding.fileNameTv.text = filename
            val renderer =
                PdfRenderer(
                    ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                )
            if (renderer.pageCount > 1) {
                binding.pageNumberTv.text = "Pages ${renderer.pageCount}"
            } else {
                binding.pageNumberTv.text = "Page ${renderer.pageCount}"
            }
        }

        private fun pdfToBitmap(pdfFile: File): Bitmap? {
            try {
                val renderer =
                    PdfRenderer(
                        ParcelFileDescriptor.open(
                            pdfFile,
                            ParcelFileDescriptor.MODE_READ_ONLY
                        )
                    )
                val bitmap: Bitmap
                pageCount = renderer.pageCount
                //for (i in 0 until pageCount!!) {
                val page: PdfRenderer.Page = renderer.openPage(0)
                val width: Int =
                    addDocumentFragment.resources.displayMetrics.densityDpi / 72 * page.width
                val height: Int =
                    addDocumentFragment.resources.displayMetrics.densityDpi / 72 * page.height
                bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()

                // }
                renderer.close()
                return bitmap
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
            return null
        }

        private fun rotateImage(source: Bitmap, angle: Float): Bitmap? {
            val matrix = Matrix()
            matrix.postRotate(angle)
            return Bitmap.createBitmap(
                source, 0, 0, source.width, source.height,
                matrix, true
            )
        }

        init {
            binding.deleteLayout.setOnClickListener {
                callback.onItemDelete(list[adapterPosition], adapterPosition)
            }
            binding.crossImgBtn.setOnClickListener {
                callback.onItemDelete(list[adapterPosition], adapterPosition)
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
        fun onItemDelete(filePathModel: FilePathModel, adapterPosition: Int)
    }
}