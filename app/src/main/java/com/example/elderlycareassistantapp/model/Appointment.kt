package com.example.elderlycareassistantapp.model

data class Appointment(
    val id: String = "",
    val title: String = "",
    val doctorName: String = "",
    val dateTime: String = "", // Stored as ISO string
    val location: String = "",
    val notes: String = ""
)
