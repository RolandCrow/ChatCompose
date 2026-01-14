package com.example.chatcompose.data.model

import kotlinx.datetime.LocalDateTime

fun LocalDateTime.toIso8601String(): String {
    var dateString = this.toString()
    val dateParts = dateString.split(".")
    dateString = dateParts[0]
    dateString += "Z"
    return dateString
}