package com.example.medical.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val document: String,
    val age: Int,
    val diagnosis: String,
    val treatment: String,
    val medicalHistory: String,
    val doctorNote: String,
    val admissionDate: String,
    val admissionTime: String,
    val venueEntryWindow: String
)
