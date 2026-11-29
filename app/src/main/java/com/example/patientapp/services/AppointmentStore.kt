package com.example.patientapp.services

import com.example.patientapp.models.Appointment

object AppointmentStore {
    val proximas = mutableListOf(
        Appointment(
            folio = "#10245",
            patientName = "Jesús Vega",
            specialty = "Medicina General",
            clinicName = "Clinica EIrene",
            date = "02/12/2026",
            time = "5:00 PM a 5:30 PM",
            status = "PENDIENTE"
        )
    )

    val historial = mutableListOf(
        Appointment(
            folio = "#00098",
            patientName = "Jesús Vega",
            specialty = "Dentista",
            clinicName = "Clinica EIrene",
            date = "25/10/2026",
            time = "04:00 PM a 04:30 PM",
            status = "FINALIZADA"
        )
    )

    val diasDisponibles = listOf("Selecciona un día...", "02/12/2026", "04/12/2026", "06/12/2026")

    fun getHorasPorDia(dia: String): List<String> = when (dia) {
        "02/12/2026" -> listOf("Selecciona un horario...", "5:00 PM a 5:30 PM", "6:00 PM a 6:15 PM")
        "04/12/2026" -> listOf("Selecciona un horario...", "10:00 AM a 10:30 AM", "11:30 AM a 12:00 PM", "4:00 PM a 4:30 PM")
        "06/12/2026" -> listOf("Selecciona un horario...", "09:00 AM a 09:30 AM", "01:00 PM a 01:30 PM")
        else -> listOf("Primero elige un día...")
    }
}