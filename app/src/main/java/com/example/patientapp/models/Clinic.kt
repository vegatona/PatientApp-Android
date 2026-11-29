package com.example.patientapp.models

import java.io.Serializable

data class Clinic(
    val name: String,
    val location: String,
    val locality: String, // Norte, Centro, Sur (para el filtro)
    val specialties: List<String>,
    val schedule: String
) : Serializable