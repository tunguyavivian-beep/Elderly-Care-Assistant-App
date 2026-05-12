package com.example.elderlycareassistantapp.model

data class Drug(
    val name: String,
    val defaultDosage: String,
    val category: String,
    val description: String
)

val commonDrugs = listOf(
    Drug("Aspirin", "81mg", "Pain Relief", "Used to reduce pain, fever, or inflammation."),
    Drug("Metformin", "500mg", "Diabetes", "Helps control blood sugar levels."),
    Drug("Lisinopril", "10mg", "Blood Pressure", "Used to treat high blood pressure."),
    Drug("Atorvastatin", "20mg", "Cholesterol", "Lowers high cholesterol and triglyceride levels."),
    Drug("Amlodipine", "5mg", "Blood Pressure", "Treats high blood pressure and chest pain."),
    Drug("Levothyroxine", "50mcg", "Thyroid", "Replaces a hormone normally produced by your thyroid gland."),
    Drug("Omeprazole", "20mg", "Stomach", "Treats heartburn and stomach ulcers."),
    Drug("Losartan", "50mg", "Blood Pressure", "Used to treat high blood pressure."),
    Drug("Albuterol", "90mcg", "Asthma", "Used to prevent and treat wheezing and shortness of breath."),
    Drug("Gabapentin", "300mg", "Nerve Pain", "Used to treat nerve pain and seizures.")
)
