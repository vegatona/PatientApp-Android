package com.example.patientapp.models

import java.io.Serializable

data class ClinicaPublica(
    val id: Int,
    val nombre: String,
    val logo: String?,
    val direccion: String,
    val telefono: String,
    val descripcion: String,
    val plan: String,
    val limiteEspecialidades: Int,
    val totalEspecialistas: Int,
    val especialidades: List<Especialidad> = emptyList()
) : Serializable

data class Especialidad(
    val id: Int,
    val nombre: String,
    val icono: String,
    val estado: String
) : Serializable