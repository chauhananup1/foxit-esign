package com.foxitesign.dragutils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.text.TextPaint
import android.text.TextUtils
import android.widget.TextView
import com.foxitesign.R
import com.foxitesign.presentation.utils.fontSize


@SuppressLint("AppCompatCustomView", "ViewConstructor")
class MyCustomCanvas(context: Context?, selectedBgColor: String?, name: String, title: String) :
    TextView(context) {
    private var mainPaint = Paint()
    private var mainTextPaint = TextPaint()
    private var cornerPaint = Paint()
    private var textPaint = Paint()
    var color: String
    var colorMainText: String
    var userName: String
    var imageBitMap: Bitmap?
    private var fieldTitle: String
    val cornerSize = 25f
    private val arrowWidth = 80f
    private val arrowHeight = 50f
    var showArrow = false
    var mainTextSize: Float = 0.0F
    var mainTextValue: String

    var mainTextAlignString: String = "left"

    init {
        color = selectedBgColor!!
        colorMainText = "#000000"
        userName = name
        fieldTitle = title
        mainPaint.color = Color.LTGRAY
        mainPaint.style = Paint.Style.FILL
        textPaint.color = Color.BLACK
        textPaint.textSize = measuredHeight / 4f
        textPaint.style = Paint.Style.FILL
        mainTextPaint.style = Paint.Style.FILL
        cornerPaint.color = context!!.resources.getColor(R.color.tab_selected_color)
        cornerPaint.style = Paint.Style.FILL
        val spSize = context.fontSize(8f)
        mainTextSize = spSize
        mainTextPaint.isLinearText = true
        mainTextValue = ""
        imageBitMap = null
    }

    override fun onDraw(canvas: Canvas?) {
        mainPaint.color = Color.parseColor(color)
        textPaint.color = Color.WHITE
        mainTextPaint.color = Color.parseColor(colorMainText)
        textPaint.textSize = 25f
        mainTextPaint.textSize = mainTextSize

        if (!showArrow) {
            canvas?.drawPath(getArrowPath(), mainPaint)
            canvas?.drawTextOnPath(userName, getArrowPath(), 25f, 35f, textPaint)
        }
        canvas?.drawPath(getMainPath(), mainPaint)

        if (fieldTitle == "Signer Name Field") {
            setMaintextOnPath(canvas!!, context.resources.getString(R.string.signer_name))
        }

        if (fieldTitle == "Date Signed") {

            setMaintextOnPath(canvas!!, context.resources.getString(R.string.date_signed))
        }
        if (fieldTitle == "Signer Email") {
            setMaintextOnPath(canvas!!, context.resources.getString(R.string.signer_email))
        }
        if (fieldTitle == "Accept Button") {

            setMaintextOnPath(canvas!!, "Accept Button")
        }
        if (fieldTitle == "Decline Button") {

            setMaintextOnPath(canvas!!, "Decline Button")
        }
        if (fieldTitle == "Dropdown Field") {

            setMaintextOnPath(canvas!!, mainTextValue)
        }
        if (fieldTitle == "Text Field") {

            setMaintextOnPath(canvas!!, mainTextValue)
        }
        if (fieldTitle == "Date Field") {

            setMaintextOnPath(canvas!!, mainTextValue)
        }
        if (fieldTitle == "Text Box") {

            setMaintextOnPath(canvas!!, mainTextValue)
        }
        if (fieldTitle == "Hyperlink Field") {

            setMaintextOnPath(canvas!!, mainTextValue)
        }
        if (fieldTitle == "Secured Field") {

            setMaintextOnPath(canvas!!, mainTextValue)
        } else {

            setMaintextOnPath(canvas!!, "")

        }
        if (fieldTitle == "Checkbox Field") {
            val icon = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.checkbox_bg
            )
            val dstRect = Rect()
            canvas.getClipBounds(dstRect)
            // get canvas size base screen size
            dstRect.left = arrowWidth.toInt()
            canvas.drawBitmap(icon, null, dstRect, mainPaint)

        }
        if (fieldTitle == "Image Field" && imageBitMap != null) {
            drawCheckBoxOnCanvas(canvas, imageBitMap!!)

        }
        if (fieldTitle == "Checkbox Field") {
            val icon = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.checkbox_bg
            )
            drawCheckBoxOnCanvas(canvas, icon)

        }
        if (fieldTitle == "Radio Button") {
            val icon = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.radio_btn_bg
            )
            drawCheckBoxOnCanvas(canvas, icon)
        }

        canvas.drawPath(getTopLeftCornerPath(), cornerPaint)
        canvas.drawPath(getBottomLeftCornerPath(), cornerPaint)
        canvas.drawPath(getTopRightCornerPath(), cornerPaint)
        canvas.drawPath(getBottomRightCornerPath(), cornerPaint)
        super.onDraw(canvas)
    }

    private fun drawCheckBoxOnCanvas(canvas: Canvas, icon: Bitmap) {
        val dstRect = Rect()
        canvas.getClipBounds(dstRect)
        // get canvas size base screen size
        dstRect.left = arrowWidth.toInt()
        canvas.drawBitmap(icon, null, dstRect, mainPaint)
        //canvas.drawBitmap(icon, 80f, 0f, mainPaint)

    }

    //    private fun setMaintextOnPath(canvas: Canvas, titleString: String) {
//
//        val bounds = Rect()
//        mainTextPaint.getTextBounds(titleString, 0, titleString.length, bounds)
//
//        val right = (measuredWidth - arrowWidth - bounds.width())
//        val center = (((measuredWidth - arrowWidth) / 2f) - (bounds.width() / 2f))
//        val left = 0f
//        val height = (measuredHeight / 2f) + (bounds.height() / 2f)
//        val txt: CharSequence =
//            TextUtils.ellipsize(
//                titleString,
//                mainTextPaint,
//                measuredWidth - arrowWidth - 10f,
//                TextUtils.TruncateAt.END
//            )
//
//        val boundsCenter = Rect()
//        mainTextPaint.getTextBounds(titleString, 0, txt.length, boundsCenter)
//        val rightc = (measuredWidth - arrowWidth - boundsCenter.width())
//        val centerc = (((measuredWidth - arrowWidth) / 2f) - (boundsCenter.width() / 2f))
//        val leftc = 0f
//        val heightc = (measuredHeight / 2f) + (boundsCenter.height() / 2f)
//        canvas.drawTextOnPath(
//            txt.toString(),
//            getMainPath(),
//            rightc,
//            height,
//            mainTextPaint
//        )
//
//        val boundsRight = Rect()
//        mainTextPaint.getTextBounds(titleString, 0, txt.length, boundsRight)
//        val rightR = (measuredWidth - arrowWidth - boundsRight.width())
//        val centerR = (((measuredWidth - arrowWidth) / 2f) - (boundsRight.width() / 2f))
//        val leftR = 0f
//        val heightR = (measuredHeight / 2f) + (boundsRight.height() / 2f)
//        canvas.drawTextOnPath(
//            txt.toString(),
//            getMainPath(),
//            rightc,
//            height,
//            mainTextPaint
//        )
//
//    }
    private fun setMaintextOnPath(canvas: Canvas, titleString: String) {

        val height: Float
        val alignment: Float
        val txt: CharSequence

        when (mainTextAlignString) {
            "left" -> {
                val txtLeft: CharSequence =
                    TextUtils.ellipsize(
                        titleString,
                        mainTextPaint,
                        measuredWidth - arrowWidth - 10f,
                        TextUtils.TruncateAt.END
                    )
                val bounds = Rect()
                mainTextPaint.getTextBounds(txtLeft, 0, txtLeft.length, bounds)
                alignment = 0f
                height = (measuredHeight / 2f) + (bounds.height() / 2f)
                txt = txtLeft
            }
            "center" -> {
                val txtCenter: CharSequence =
                    TextUtils.ellipsize(
                        titleString,
                        mainTextPaint,
                        measuredWidth - arrowWidth - 10f,
                        TextUtils.TruncateAt.END
                    )
                val boundsCenter = Rect()
                mainTextPaint.getTextBounds(txtCenter, 0, txtCenter.length, boundsCenter)
                val centerc = (((measuredWidth - arrowWidth) / 2f) - (boundsCenter.width() / 2f))
                height = (measuredHeight / 2f) + (boundsCenter.height() / 2f)
                alignment = centerc
                txt = txtCenter
            }
            else -> {
                val txtRight: CharSequence =
                    TextUtils.ellipsize(
                        titleString,
                        mainTextPaint,
                        measuredWidth - arrowWidth - 10f,
                        TextUtils.TruncateAt.END)
                val boundsRight = Rect()
                mainTextPaint.getTextBounds(txtRight, 0, txtRight.length, boundsRight)
                val rightR = (measuredWidth - arrowWidth - boundsRight.width())
                height = (measuredHeight / 2f) + (boundsRight.height() / 2f)
                alignment = rightR
                txt = txtRight
            }
        }

        canvas.drawTextOnPath(
            txt.toString(),
            getMainPath(),
            alignment,
            height,
            mainTextPaint
        )

    }

    private fun getMainPath(): Path {
        val mainPath = Path()
        mainPath.moveTo(arrowWidth, 0f)
        mainPath.lineTo(measuredWidth.toFloat(), 0f)
        mainPath.lineTo(measuredWidth.toFloat(), measuredHeight.toFloat())
        mainPath.lineTo(arrowWidth, measuredHeight.toFloat())
        mainPath.close()
        return mainPath
    }

    private fun getTopLeftCornerPath(): Path {
        val leftCorner = Path()
        leftCorner.moveTo(arrowWidth, cornerSize)
        leftCorner.lineTo(arrowWidth, 0f)
        leftCorner.lineTo((arrowWidth) + cornerSize, 0f)
        leftCorner.close()
        return leftCorner
    }

    private fun getBottomLeftCornerPath(): Path {
        val leftCorner = Path()
        leftCorner.moveTo(arrowWidth, measuredHeight.toFloat() - cornerSize)
        leftCorner.lineTo(arrowWidth, measuredHeight.toFloat())
        leftCorner.lineTo((arrowWidth) + cornerSize, measuredHeight.toFloat())
        leftCorner.close()
        return leftCorner
    }

    private fun getTopRightCornerPath(): Path {
        val leftCorner = Path()
        leftCorner.moveTo(measuredWidth.toFloat() - cornerSize, 0f)
        leftCorner.lineTo(measuredWidth.toFloat(), 0f)
        leftCorner.lineTo(measuredWidth.toFloat(), cornerSize)
        leftCorner.close()
        return leftCorner
    }

    private fun getBottomRightCornerPath(): Path {
        val leftCorner = Path()
        leftCorner.moveTo(measuredWidth.toFloat() - cornerSize, measuredHeight.toFloat())
        leftCorner.lineTo(measuredWidth.toFloat(), measuredHeight.toFloat())
        leftCorner.lineTo(measuredWidth.toFloat(), measuredHeight.toFloat() - cornerSize)
        leftCorner.close()
        return leftCorner
    }

    private fun getArrowPath(): Path {
        val arrowPath = Path()
        arrowPath.moveTo(0f, measuredHeight / 2f - arrowHeight / 2)
        arrowPath.lineTo(arrowWidth - 20, measuredHeight / 2f - arrowHeight / 2)
        arrowPath.lineTo(arrowWidth, measuredHeight / 2f)
        arrowPath.lineTo(arrowWidth - 20, measuredHeight - (measuredHeight / 2f - arrowHeight / 2))
        arrowPath.lineTo(0f, measuredHeight - (measuredHeight / 2f - arrowHeight / 2))
        arrowPath.close()
        return arrowPath
    }

}