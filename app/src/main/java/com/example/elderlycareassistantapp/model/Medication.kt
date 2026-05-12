package com.example.elderlycareassistantapp.model

data class Medication(
    val id: String = "",
    val name: String = "",
    val dosage: String = "",
    val time: String = "", // Stored as "HH:mm"
    val isTaken: Boolean = false,
    val instructions: String = ""
)
