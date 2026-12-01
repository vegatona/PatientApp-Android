package com.example.patientapp.models

data class SolicitarCitaRequest(
    val clinicaId: Int,
    val doctorId: Int,
    val fechaHora: String,
    val motivoConsulta: String,
    val notasPaciente: String
)