package com.example.elderlycareassistantapp.model

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val role: String = "Elder", // "Caregiver" or "Elder"
    // Care Receiver Profile Data
    val dob: String = "",
    val medicalConditions: String = "",
    val dailyMedications: String = "",
    val mobilityLevel: String = "",
    // Emergency Contacts
    val emergencyContactName: String = "",
    val emergencyPhone: String = ""
)
