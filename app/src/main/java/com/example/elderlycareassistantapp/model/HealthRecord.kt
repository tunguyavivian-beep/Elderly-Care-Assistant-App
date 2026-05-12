package com.example.elderlycareassistantapp.model

data class HealthRecord(
    val id: String = "",
    val type: String = "", // e.g., "Blood Pressure", "Blood Sugar"
    val value: String = "",
    val unit: String = "",
    val timestamp: String = "" // Stored as ISO string
)
