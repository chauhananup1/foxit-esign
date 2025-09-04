@file:Suppress("UNCHECKED_CAST")

package com.foxitesign.presentation.utils

import android.content.Context
import android.util.TypedValue

fun Context.dpToPx(dp: Int): Int {
    return (dp * resources.displayMetrics.density).toInt()
}

fun Context.fontSize(dp: Float): Float {
    return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
        dp, resources.displayMetrics)
}







