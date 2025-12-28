package com.mymood.ui.screens

import java.time.LocalDate
import java.time.format.DateTimeFormatter

val MOODS = listOf(
    "Happy", "Sad", "Angry", "Anxious", "Calm", "Excited", "Tired", "Nervous"
)

private val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

fun formatEpochDay(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(formatter)

fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
