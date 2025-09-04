package xyz.utils.validator

import android.widget.EditText
import android.widget.TextView

data class ValidatorTextViewModel(
    val field: TextView,
    val validator: (String) -> Boolean,
    val errorMessage: String
)
