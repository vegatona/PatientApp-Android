package com.example.patientapp.models

data class EnviarCodigoRequest(
    val correo: String,
    val nombre: String
)

data class ValidarCodigoRequest(
    val correo: String,
    val codigo: String
)