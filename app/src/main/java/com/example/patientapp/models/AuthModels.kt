package com.example.patientapp.models

data class LoginRequest(
    val correo: String,
    val password: String
)

data class RegisterRequest(
    val nombre: String,
    val apellidos: String,
    val curp: String,
    val correo: String,
    val password: String,
    val sexo: String,
    val fechaNacimiento: String,
    val telefono: String,
    val direccion: String,
    val contactoEmergencia: String
)