package com.example.patientapp.models

data class PerfilPacienteResponse(
    val id: Int,
    val usuarioId: Int,
    val fotoUrl: String?,
    val nombre: String,
    val apellidos: String,
    val curp: String?,
    val sexo: String?,
    val fechaNacimiento: String?,
    val direccion: String?,
    val telefono: String?,
    val contactoEmergencia: String?,
    val antecedentesHeredoFamiliares: String?,
    val antecedentesPatologicos: String?,
    val alergias: String?,
    val antecedentesNoPatologicos: String?
)

data class ActualizarPerfilRequest(
    val nombre: String,
    val apellidos: String,
    val sexo: String,
    val fechaNacimiento: String,
    val telefono: String,
    val direccion: String,
    val contactoEmergencia: String,
    val fotoUrl: String?
)