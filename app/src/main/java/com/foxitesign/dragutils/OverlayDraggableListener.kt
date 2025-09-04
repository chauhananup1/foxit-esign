package com.foxitesign.dragutils

import android.view.WindowManager

interface OverlayDraggableListener {
    fun onParamsChanged(updatedParams: WindowManager.LayoutParams)
}