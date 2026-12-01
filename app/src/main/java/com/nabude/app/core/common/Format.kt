package com.nabude.app.core.common

import java.text.DateFormat
import java.util.Date

fun formatDateTime(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))
