package com.example.elderlycareassistantapp.ui

import androidx.lifecycle.ViewModel
import com.example.elderlycareassistantapp.model.Appointment
import com.example.elderlycareassistantapp.model.HealthRecord
import com.example.elderlycareassistantapp.model.Medication
import com.example.elderlycareassistantapp.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class ElderlyCareViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private val _medications = MutableStateFlow<List<Medication>>(emptyList())
    val medications: StateFlow<List<Medication>> = _medications.asStateFlow()

    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()

    private val _healthRecords = MutableStateFlow<List<HealthRecord>>(emptyList())
    val healthRecords: StateFlow<List<HealthRecord>> = _healthRecords.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser = _currentUser.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    init {
        auth.addAuthStateListener {
            _currentUser.value = it.currentUser
            if (it.currentUser != null) {
                fetchUserProfile(it.currentUser!!.uid)
                listenToUserData(it.currentUser!!.uid)
            } else {
                _medications.value = emptyList()
                _appointments.value = emptyList()
                _healthRecords.value = emptyList()
            }
        }
    }

    private fun fetchUserProfile(uid: String) {
        database.child("users").child(uid).child("profile").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _userProfile.value = snapshot.getValue(UserProfile::class.java)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun listenToUserData(uid: String) {
        // Listen to medications
        database.child("users").child(uid).child("medications").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Medication>()
                snapshot.children.forEach { child ->
                    child.getValue(Medication::class.java)?.let { list.add(it) }
                }
                _medications.value = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Listen to appointments
        database.child("users").child(uid).child("appointments").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Appointment>()
                snapshot.children.forEach { child ->
                    child.getValue(Appointment::class.java)?.let { list.add(it) }
                }
                _appointments.value = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Listen to health records
        database.child("users").child(uid).child("healthRecords").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<HealthRecord>()
                snapshot.children.forEach { child ->
                    child.getValue(HealthRecord::class.java)?.let { list.add(it) }
                }
                _healthRecords.value = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun register(profile: UserProfile, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        _isLoading.value = true
        auth.createUserWithEmailAndPassword(profile.email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: ""
                val updatedProfile = profile.copy(uid = uid)
                database.child("users").child(uid).child("profile").setValue(updatedProfile)
                    .addOnSuccessListener {
                        _isLoading.value = false
                        onSuccess()
                    }
                    .addOnFailureListener {
                        _isLoading.value = false
                        onError(it.message ?: "Failed to save profile")
                    }
            }
            .addOnFailureListener {
                _isLoading.value = false
                onError(it.message ?: "Registration failed")
            }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        _isLoading.value = true
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess()
            }
            .addOnFailureListener {
                _isLoading.value = false
                onError(it.message ?: "Login failed")
            }
    }

    fun logout() {
        auth.signOut()
        _userProfile.value = null
    }

    fun toggleMedicationTaken(medicationId: String) {
        val uid = auth.currentUser?.uid ?: return
        val medication = _medications.value.find { it.id == medicationId }
        medication?.let {
            database.child("users").child(uid).child("medications").child(medicationId).child("isTaken").setValue(!it.isTaken)
        }
    }

    fun addMedication(name: String, dosage: String, time: LocalTime, instructions: String) {
        val uid = auth.currentUser?.uid ?: return
        val id = database.child("users").child(uid).child("medications").push().key ?: UUID.randomUUID().toString()
        val newMed = Medication(id, name, dosage, time.format(DateTimeFormatter.ofPattern("HH:mm")), false, instructions)
        database.child("users").child(uid).child("medications").child(id).setValue(newMed)
    }

    fun addHealthRecord(type: String, value: String, unit: String) {
        val uid = auth.currentUser?.uid ?: return
        val id = database.child("users").child(uid).child("healthRecords").push().key ?: UUID.randomUUID().toString()
        val newRecord = HealthRecord(id, type, value, unit, LocalDateTime.now().toString())
        database.child("users").child(uid).child("healthRecords").child(id).setValue(newRecord)
    }

    fun triggerEmergencyAlert() {
        val uid = auth.currentUser?.uid ?: return
        val id = database.child("users").child(uid).child("emergencies").push().key ?: UUID.randomUUID().toString()
        database.child("users").child(uid).child("emergencies").child(id).setValue(mapOf(
            "timestamp" to LocalDateTime.now().toString(),
            "status" to "ACTIVE"
        ))
    }
}
