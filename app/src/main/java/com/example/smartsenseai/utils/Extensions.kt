package com.example.smartsenseai.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toFormattedDate(pattern: String = "MMM dd, HH:mm"): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(this))

fun Double.format(decimals: Int = 1): String = "%.${decimals}f".format(this)
