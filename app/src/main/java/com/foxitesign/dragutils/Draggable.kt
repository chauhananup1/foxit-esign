package com.foxitesign.dragutils

object Draggable {

    @Deprecated(
        "Use com.foxitesign.dragutils.DraggableView.Mode",
        ReplaceWith("com.foxitesign.dragutils.DraggableView.Mode", "io.github.hyuwah.draggableviewlib.com.foxitesign.dragutils.DraggableView.Mode")
    )
    enum class STICKY {
        NONE,
        AXIS_X,
        AXIS_Y,
        AXIS_XY
    }

    const val DRAG_TOLERANCE = 16
    const val DURATION_MILLIS = 250L
}