package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.util.Log
import android.view.*
import android.widget.FrameLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.marginStart
import androidx.core.view.marginTop
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.foxitesign.R
import com.foxitesign.databinding.ShowPdfRowItemBinding
import com.foxitesign.dragutils.DraggableListener
import com.foxitesign.dragutils.DraggableView
import com.foxitesign.dragutils.MyCustomCanvas
import com.foxitesign.presentation.createDocuments.preparedocument.PrepareDocumentFragment
import com.foxitesign.presentation.models.SaveFieldsDataModel
import com.foxitesign.presentation.utils.dpToPx
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.NonDisposableHandle.parent
import marginBottom
import marginEnd
import marginStart
import marginTop
import xyz.utils.extensions.doGone
import kotlin.math.max
import kotlin.math.min


class ShowPdfForEditingAdapter(
    private val prepareDocumentFragment: PrepareDocumentFragment,
    private val showPdfCallback: ShowPdfCallback,
) : RecyclerView.Adapter<ShowPdfForEditingAdapter.ViewHolder>() {
    private lateinit var tvTestDraggable: DraggableView<MyCustomCanvas>

    private var canvaslist: ArrayList<PdfEditingItem> = ArrayList()
    private var _xDelta = 0
    private var dragMode = DragMode.Normal
    private var _yDelta = 0
    private var touchDownX = 0
    private var touchDownY = 0
    private var width = 0
    private var height = 0
    private var selectedTitle: String? = null
    private var selectedBgColor: String? = null
    private var fileName: String? = null
    private var name: String? = null
    private var userName: String? = null
    private lateinit var recyclerView: RecyclerView
    private var itemPosition: Int = 0
    var bindingGlobal: ShowPdfRowItemBinding? = null
    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)

        this.recyclerView = recyclerView
        recyclerView.scrollToPosition(itemPosition);
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setList(data: ArrayList<PdfEditingItem>, get: String) {
        canvaslist = data
        fileName = get
        notifyDataSetChanged()

    }

    fun setIndicatorText(partyName: String) {
        userName = partyName
        val parts: Array<String> = userName!!.split(" ").toTypedArray()
        name = if (userName!!.contains(" ")) {
            val first = parts[0].substring(0, 1)

            if (parts[1].length > 1) {
                val second = parts[1].substring(0, 1)
                "$first$second".uppercase()
            } else {
                val secondFirst = parts[0].substring(0, 1)
                secondFirst.uppercase()
            }

        } else if (userName!!.contains("PN")) {
            val first = userName
            first!!.uppercase()
        } else {
            val first = parts[0].substring(0, 1)
            first.uppercase()
        }
        // notifyDataSetChanged()
    }

    @SuppressLint("ClickableViewAccessibility")
    inner class ViewHolder(private val binding: ShowPdfRowItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            bindingGlobal = binding

        }

        fun setData(item: PdfEditingItem) {
            itemPosition = adapterPosition
            binding.pdfImg.setImageBitmap(item.bitmap)

            if (canvaslist.size == 1) {
                binding.footerLayout.doGone()
            } else if (canvaslist.size == adapterPosition + 1) {
                binding.footerLayout.doGone()
            } else {
                binding.currentPageNumberTv.text = "${"Page"} ${(adapterPosition + 1)}"
                binding.nextPageNumberTv.text = "${"Page"} ${(adapterPosition + 2)}"
            }
            if (item.canvasItems.isNotEmpty()) {
                binding.parentView2!!.removeAllViews()
                for (canvasItem in item.canvasItems) {
                    (canvasItem.canvasItem.parent as? ViewGroup)?.removeView(canvasItem.canvasItem)
                    binding.parentView2.addView(canvasItem.canvasItem)

                }
                binding.parentView2.invalidate()
            } else {
                binding.parentView2!!.removeAllViews()
                binding.parentView2.invalidate()
            }

            binding.pdfImg.post {
                val width: Int = binding.pdfImg.measuredWidth
                val height: Int = binding.pdfImg.measuredHeight
            }

            Log.e("Image Height first", height.toString())
            Log.e("Image width first", width.toString())
        }
    }

    private fun setTextViewDrawableColor(textView: MyCustomCanvas, color: Int) {
        for (drawable in textView.compoundDrawables) {
            drawable?.colorFilter = PorterDuffColorFilter(
                ContextCompat.getColor(
                    textView.context, color
                ), PorterDuff.Mode.SRC_IN
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context), R.layout.show_pdf_row_item, parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setData(canvaslist[position])
    }

    override fun getItemCount(): Int {
        return canvaslist.size
    }

    @OptIn(InternalCoroutinesApi::class)
    @SuppressLint("ClickableViewAccessibility")
    fun setOnBottomFieldAdapterMethod(
        title: String,
        bgColor: String,
        position: Int,
        topMargin: Int,
        leftMargin: Int,
    ) {

        selectedTitle = title
        selectedBgColor = bgColor

        val canvasListData = canvaslist[position].canvasItems


        val addedTextView = MyCustomCanvas(
            prepareDocumentFragment.requireContext(), selectedBgColor, name!!, title
        )
        addedTextView.tag = prepareDocumentFragment.commonAddedFieldList.size

        // Add whatever you want as size
        val editTextHeight: Int
        val editTextWidth: Int

        when (title) {
            "Text Box" -> {
                editTextHeight = prepareDocumentFragment.requireContext().dpToPx(100)
                editTextWidth = prepareDocumentFragment.requireContext().dpToPx(120)
            }
            "Checkbox Field" -> {
                editTextHeight = prepareDocumentFragment.requireContext().dpToPx(35)
                editTextWidth = prepareDocumentFragment.requireContext().dpToPx(70)
            }
            "Radio Button" -> {
                editTextHeight = prepareDocumentFragment.requireContext().dpToPx(35)
                editTextWidth = prepareDocumentFragment.requireContext().dpToPx(70)
            }
            "Initials Field" -> {
                editTextHeight = prepareDocumentFragment.requireContext().dpToPx(35)
                editTextWidth = prepareDocumentFragment.requireContext().dpToPx(70)
            }
            "Image Field" -> {
                editTextHeight = prepareDocumentFragment.requireContext().dpToPx(80)
                editTextWidth = prepareDocumentFragment.requireContext().dpToPx(120)
            }
            else -> {
                editTextHeight = prepareDocumentFragment.requireContext().dpToPx(30)
                editTextWidth = prepareDocumentFragment.requireContext().dpToPx(120)
            }
        }
        val params: FrameLayout.LayoutParams = FrameLayout.LayoutParams(
            editTextWidth, editTextHeight
        )
        //You could adjust the position

        params.topMargin = prepareDocumentFragment.requireContext().dpToPx(topMargin)
        params.leftMargin = prepareDocumentFragment.requireContext().dpToPx(leftMargin)

        addedTextView.layoutParams = params
        val paddingPixel = prepareDocumentFragment.requireContext().dpToPx(40)
        if (title == "Signature Field") {
            addedTextView.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.ic_signature, 0, 0, 0
            )
            setTextViewDrawableColor(addedTextView, R.color.gray)
            addedTextView.setPadding(paddingPixel, 0, 0, 0)
        }

        if (title == "Attachment Field") {
            addedTextView.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.ic_attachment, 0, 0, 0
            )
            setTextViewDrawableColor(addedTextView, R.color.light_grey)
            addedTextView.setPadding(paddingPixel, 0, 0, 0)
        }

        if (title == "Image Field") {
            addedTextView.setCompoundDrawablesWithIntrinsicBounds(
                0, R.drawable.ic_image_field, 0, 0
            )
            setTextViewDrawableColor(addedTextView, R.color.gray)
            addedTextView.setPadding(paddingPixel, 20, 0, 0)
        }


        addedTextView.setOnTouchListener { v, event ->
            (parent as? ViewGroup?)?.requestDisallowInterceptTouchEvent(true)
            val addedViewX = event.rawX.toInt()
            val addedViewY = event.rawY.toInt()
            val viewParent = v.parent as View
            val parentHeight = viewParent.height
            val parentWidth = viewParent.width
            val xMax = parentWidth - v.width - addedTextView.marginEnd()
            val yMax = parentHeight - v.height - addedTextView.marginBottom()
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {

                    val lParams = v.layoutParams as FrameLayout.LayoutParams
                    _xDelta = addedViewX - lParams.leftMargin
                    _yDelta = addedViewY - lParams.topMargin
                    touchDownX = addedViewX
                    touchDownY = addedViewY
                    val measuredWidth = addedTextView.measuredWidth
                    width = measuredWidth
                    val measuredHeight = addedTextView.measuredHeight
                    height = measuredHeight
                    val cornerSize = addedTextView.cornerSize
                    val localX = event.x
                    val localY = event.y
                    dragMode =
                        if (((localX >= (measuredWidth / 4f)) && localX <= (measuredWidth / 4f + cornerSize)) && (localY in 0.0..cornerSize.toDouble())) {
                            DragMode.TopLeftCorner
                        } else if (((localX >= (measuredWidth / 4f)) && localX <= (measuredWidth / 4f + cornerSize)) && (localY >= (measuredHeight - cornerSize) && localY <= measuredHeight)) {
                            DragMode.BottomLeftCorner
                        } else if (((localX >= (measuredWidth - cornerSize)) && localX <= measuredWidth) && (localY in 0.0..cornerSize.toDouble())) {
                            DragMode.TopRightCorner

                        } else if (((localX >= (measuredWidth - cornerSize)) && localX <= measuredWidth) && (localY >= (measuredHeight - cornerSize) && localY <= measuredHeight)) {
                            DragMode.BottomRightCorner
                        } else {
                            DragMode.Normal
                        }

                }
                MotionEvent.ACTION_UP -> {
                    (parent as? ViewGroup?)?.requestDisallowInterceptTouchEvent(true)
                    recyclerView.requestDisallowInterceptTouchEvent(false)
                    val layoutParams = addedTextView.layoutParams as FrameLayout.LayoutParams
                    Log.e("x,y", "${layoutParams.leftMargin},${layoutParams.topMargin}")
                    Log.e("height,width", "${layoutParams.height},${layoutParams.width}")

                    val fieldIndex: Int = (addedTextView.tag.toString()).toInt()

                    val fieldDetail: SaveFieldsDataModel =
                        prepareDocumentFragment.commonAddedFieldList[fieldIndex]
                    fieldDetail.fieldView = addedTextView
                    prepareDocumentFragment.commonAddedFieldList[fieldIndex] = fieldDetail

                    onCanvasItemClicked(
                        prepareDocumentFragment.requireContext(),
                        addedTextView,
                        position,
                    )
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    (parent as? ViewGroup?)?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_POINTER_UP -> {
                    (parent as? ViewGroup?)?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_MOVE -> {

                    recyclerView.requestDisallowInterceptTouchEvent(true)

                    var newX = event.rawX + (v.x - event.rawX)
                    newX = max(addedTextView.marginStart(), newX)
                    newX = min(xMax, newX)
                    v.x = newX

                    var newY = event.rawY + (v.y - event.rawY)
                    newY = max(addedTextView.marginTop(), newY)
                    newY = min(yMax, newY)
                    v.y = newY


                    when (dragMode) {

                        DragMode.TopLeftCorner -> {
                            val layoutParams = v.layoutParams as FrameLayout.LayoutParams
                            layoutParams.width = width - (addedViewX - touchDownX)
                            layoutParams.height = height - (addedViewY - touchDownY)
                            layoutParams.leftMargin = addedViewX - _xDelta
                            layoutParams.topMargin = addedViewY - _yDelta
                            if (layoutParams.width > 250f && layoutParams.height > 80f) v.layoutParams =
                                layoutParams
                        }
                        DragMode.BottomLeftCorner -> {
                            val layoutParams = v.layoutParams as FrameLayout.LayoutParams
                            layoutParams.width = width - (addedViewX - touchDownX)
                            layoutParams.height = height + (addedViewY - touchDownY)
                            layoutParams.leftMargin = addedViewX - _xDelta
                            if (layoutParams.width > 250f && layoutParams.height > 80f) v.layoutParams =
                                layoutParams
                        }
                        DragMode.TopRightCorner -> {
                            val layoutParams = v.layoutParams as FrameLayout.LayoutParams
                            layoutParams.width = width + (addedViewX - touchDownX)
                            layoutParams.height = height - (addedViewY - touchDownY)
                            layoutParams.topMargin = addedViewY - _yDelta
                            if (layoutParams.width > 250f && layoutParams.height > 80f) v.layoutParams =
                                layoutParams
                        }
                        DragMode.BottomRightCorner -> {
                            val layoutParams = v.layoutParams as FrameLayout.LayoutParams
                            layoutParams.width = width + (addedViewX - touchDownX)
                            layoutParams.height = height + (addedViewY - touchDownY)
                            if (layoutParams.width > 250f && layoutParams.height > 80f) v.layoutParams =
                                layoutParams
                        }
                        DragMode.Normal -> {
                            val layoutParams = v.layoutParams as FrameLayout.LayoutParams
                            var top = addedViewY - _yDelta
                            var left = addedViewX - _xDelta
                            if (bindingGlobal != null) {
                                if (top < (bindingGlobal!!.cardView!!.marginTop)) {
                                    top =
                                        bindingGlobal!!.cardView!!.marginTop
                                }
                                if (left < bindingGlobal!!.cardView!!.marginStart) {
                                    left =
                                        bindingGlobal!!.cardView!!.marginStart
                                }
                                if (left + v.measuredWidth > (bindingGlobal!!.cardView!!.measuredWidth + bindingGlobal!!.cardView!!.marginStart)) {
                                    left =
                                        (bindingGlobal!!.cardView!!.measuredWidth + bindingGlobal!!.cardView!!.marginStart) - v.measuredWidth
                                }
                                if (top + v.measuredHeight > (bindingGlobal!!.pdfImg.measuredHeight + bindingGlobal!!.cardView!!.marginTop)) {
                                    top =
                                        (bindingGlobal!!.pdfImg.measuredHeight + bindingGlobal!!.cardView!!.marginTop) - v.measuredHeight
                                }
                            }
                            layoutParams.topMargin = top
                            layoutParams.leftMargin = left
                            v.layoutParams = layoutParams
                        }
                    }
                }
            }
            return@setOnTouchListener true
        }
        val centreX: Int = (bindingGlobal!!.pdfImg.pivotX / 2).toInt()
        val centreY: Int = (bindingGlobal!!.pdfImg.pivotY / 2).toInt()

        canvasListData.add(
            CustomCanvasItem(
                title, addedTextView, centreX, centreY
            )
        )
        canvaslist[position].canvasItems = canvasListData
        prepareDocumentFragment.cacheAddedDocList[fileName!!] = canvaslist


        prepareDocumentFragment.pageNumber = position + 1
        val layoutParams = addedTextView.layoutParams as FrameLayout.LayoutParams
//        Log.e("x,y", "${layoutParams.leftMargin},${layoutParams.topMargin}")
//        Log.e("height,width", "${layoutParams.height},${layoutParams.width}")
        val rectf = RectF(
            200f,
            250f,
            layoutParams.width.toFloat(),
            layoutParams.height.toFloat()
        )

        prepareDocumentFragment.addDefaultFields(
            title,
            rectf,
            addedTextView,
            position,
            canvasListData.size - 1

        )
        notifyDataSetChanged()
    }

    private var llDragListener = object : DraggableListener {
        override fun onPositionChanged(view: View) {

        }
    }

    private fun onCanvasItemClicked(
        context: Context,
        addedTextView: MyCustomCanvas,
        adapterPosition: Int,
    ) {
        addedTextView.post {
            val inflater: LayoutInflater =
                context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
            val view = inflater.inflate(R.layout.field_properties_layout, null, false)
            val pw = PopupWindow(
                view, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true
            )
            val addFieldPropertiesTxt: TextView =
                pw.contentView.findViewById(R.id.addFieldPropertiesTxt)

            val deleteTxt: TextView = pw.contentView.findViewById(R.id.deleteTxt)

            addFieldPropertiesTxt.setOnClickListener {
                showPdfCallback.addFieldPropertiesClicked(addedTextView.tag.toString())
                pw.dismiss()
            }

            deleteTxt.setOnClickListener {

                val tempList = ArrayList<CustomCanvasItem>()
                tempList.addAll(canvaslist[adapterPosition].canvasItems)
                val tagValue = addedTextView.tag.toString()
                val fieldDetails: SaveFieldsDataModel = getCanvasIndex(tagValue.toInt())
                canvaslist[adapterPosition].canvasItems.remove(tempList.removeAt(fieldDetails.canvasIndex as Int))
                prepareDocumentFragment.removeAddedField(tagValue)
                UpdateFieldList(fieldDetails)
                val tempListnew = ArrayList<CustomCanvasItem>()
                tempList.forEachIndexed { index, item ->
                    item.canvasItem.tag = getIndexValue(adapterPosition, index)
                    tempListnew.add(index, item)
                }
                canvaslist[adapterPosition].canvasItems.clear()
                canvaslist[adapterPosition].canvasItems = tempListnew
                notifyItemChanged(adapterPosition)
                pw.dismiss()

            }
            val viewWidth = context.dpToPx(190)
            val textWidth = addedTextView.measuredWidth + 60
            val xOffset = if (textWidth > viewWidth) {
                ((textWidth - viewWidth) / 2)
            } else {
                -((viewWidth - textWidth) / 2)
            }
            pw.showAsDropDown(
                addedTextView,
                xOffset,
                -(addedTextView.measuredHeight + 110),
                Gravity.CENTER
            )
        }
    }

    private fun getIndexValue(PageNumber: Int, Index: Int): Int {
        val canvasListOnPage: ArrayList<SaveFieldsDataModel> = prepareDocumentFragment
            .commonAddedFieldList.filter { it.pageNumber == PageNumber } as java.util.ArrayList<SaveFieldsDataModel>
        val canvasDetail: SaveFieldsDataModel =
            canvasListOnPage.firstOrNull { it.canvasIndex == Index } as SaveFieldsDataModel
        return canvasDetail.index as Int
    }

    private fun getCanvasIndex(Index: Int): SaveFieldsDataModel {
        val fieldDetail: SaveFieldsDataModel =
            prepareDocumentFragment.commonAddedFieldList.get(Index) as SaveFieldsDataModel
        return fieldDetail
    }

    private fun UpdateFieldList(fieldDetails: SaveFieldsDataModel) {
        val PageIndex: Int = fieldDetails.pageNumber as Int

        val canvasListOnPage: ArrayList<SaveFieldsDataModel> =
            prepareDocumentFragment.commonAddedFieldList.filter { it.pageNumber == PageIndex } as java.util.ArrayList<SaveFieldsDataModel>
        canvasListOnPage.forEachIndexed { index, item ->
            val canvasUpdate: SaveFieldsDataModel = item
            canvasUpdate.canvasIndex = index
            canvasListOnPage.set(index, canvasUpdate)
        }
        for (fieldvalue in canvasListOnPage) {
            val UpdateFieldValue: SaveFieldsDataModel = fieldvalue
            prepareDocumentFragment.commonAddedFieldList.set((UpdateFieldValue.index as Int),
                UpdateFieldValue)
        }
    }

    interface ShowPdfCallback {
        fun onCanvasItemClicked(
            addedTextView: MyCustomCanvas,
            X: Int,
            Y: Int,
            selectedTitle: String?,
        )

        fun addFieldPropertiesClicked(

            fieldTag: String,

            )
    }

}


enum class DragMode {
    TopLeftCorner, BottomLeftCorner, TopRightCorner, BottomRightCorner, Normal
}