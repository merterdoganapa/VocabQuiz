package com.mea.core_data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Date.today(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(this)
}