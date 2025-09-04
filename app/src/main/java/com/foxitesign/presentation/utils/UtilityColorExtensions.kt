@file:Suppress("UNCHECKED_CAST")

package com.foxitesign.presentation.utils

import android.content.Context
import android.util.DisplayMetrics
import android.util.TypedValue


fun getFieldPartyColor(partyPosition: Int): String {
    var partyColor = ""
    when (partyPosition) {
        0 -> {
            partyColor = "#92CAF7"
        }
        1 -> {
            partyColor = "#92F7BE"

        }
        2 -> {
            partyColor = "#F7BE92"

        }
        3 -> {
            partyColor = "#D2F792"

        }
        4 -> {
            partyColor = "#F092F7"
        }
        5 -> {
            partyColor = "#F79292"

        }
        6 -> {
            partyColor = "#F7F792"

        }
        7 -> {

            partyColor = "#84F580"

        }
        8 -> {
            partyColor = "#80F1E9"

        }
        else -> partyColor = "#B5A4F8"

    }
    return partyColor
}


fun getStatusColor(statusType: String): String {
    var partyColor = ""
    when (statusType) {
        "SHARED" -> {
            partyColor = "#F36B16"
        }
        "DRAFT" -> {
            partyColor = "#9B9B9B"

        }
        "EXECUTED" -> {
            partyColor = "#00CB97"

        }
        "EXPIRED" -> {
            partyColor = "#DD5252"

        }
        "PARTIALLY SIGNED" -> {
            partyColor = "#F36B16"
        }

        else -> partyColor = "#286AAE"

    }
    return partyColor
}






