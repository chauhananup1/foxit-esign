package com.foxitesign.presentation

import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.foxitesign.R

class Demo : AppCompatActivity(), View.OnTouchListener {

    var _view: TextView? = null
    var _root: ViewGroup? = null
    private var _xDelta = 0
    private var _yDelta = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demo)

        _root = findViewById(R.id.root)
        _view = TextView(this)
        _view!!.text = "TextView!!!!!!!!"
        val layoutParams: RelativeLayout.LayoutParams = RelativeLayout.LayoutParams(650, 200)

        layoutParams.leftMargin = 50
        layoutParams.topMargin = 50
        layoutParams.bottomMargin = -250
        layoutParams.rightMargin = -250
        _view!!.layoutParams = layoutParams
        _view!!.setOnTouchListener(this)
        _root!!.addView(_view)
    }

    override fun onTouch(view: View, event: MotionEvent): Boolean {
        val X = event.rawX
        val Y = event.rawY
        val eventAction = event.action
        when (eventAction) {
            MotionEvent.ACTION_DOWN -> {
                val lParams = view.layoutParams as RelativeLayout.LayoutParams
                _xDelta = (X - lParams.leftMargin).toInt()
                _yDelta = (Y - lParams.topMargin).toInt()
            }
            MotionEvent.ACTION_MOVE -> {
                val layoutParams = view.layoutParams as RelativeLayout.LayoutParams
                layoutParams.leftMargin = (X - _xDelta).toInt()
                layoutParams.topMargin = (Y - _yDelta).toInt()
                layoutParams.rightMargin = -250
                layoutParams.bottomMargin = -250
                view.layoutParams = layoutParams
            }
            MotionEvent.ACTION_UP -> {
            }

        }
        _root!!.invalidate()

        return true
    }
}