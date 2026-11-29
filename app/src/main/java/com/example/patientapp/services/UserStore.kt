package com.example.patientapp.services

import com.example.patientapp.models.Appointment
import com.example.patientapp.models.Clinic
import com.example.patientapp.models.UserProfile

object UserStore {
    var currentUser: UserProfile? = null

    val clinics = listOf(
        Clinic(
            name = "Clínica San José",
            location = "Calle Miguel Alemán #123, Col. Centro, Ciudad Obregón.",
            locality = "Centro",
            specialties = listOf("Medicina General", "Pediatría", "Cardiología"),
            schedule = "Lunes a Viernes: 08:00 AM - 07:00 PM\nSábados: 09:00 AM - 02:00 PM\nDomingos: Cerrado"
        ),
        Clinic(
            name = "Dental Care Plus",
            location = "Blvd. Rodolfo Elías Calles #450, Zona Norte, Ciudad Obregón.",
            locality = "Norte",
            specialties = listOf("Odontología General", "Ortodoncia", "Endodoncia"),
            schedule = "Lunes a Viernes: 09:00 AM - 08:00 PM\nSábados: 10:00 AM - 03:00 PM\nDomingos: Cerrado"
        )
    )

    val users = mutableListOf(
        UserProfile(
            email = "oswaldo@test.com",
            password = "123",
            firstName = "Jesús Oswaldo",
            lastNameP = "Vega",
            lastNameM = "Tona",
            phone = "644 123 4567",
            age = "22",
            allergies = "Ninguna",
            conditions = "",
            pastAppointments = mutableListOf(
                Appointment(
                    folio = "#00098",
                    patientName = "Jesús Oswaldo Vega",
                    specialty = "Medicina General",
                    clinicName = "Clínica San José",
                    date = "25/10/2026",
                    time = "04:00 PM a 04:30 PM",
                    status = "FINALIZADA"
                )
            )
        ),
        UserProfile(
            email = "maria@test.com",
            password = "123",
            firstName = "María",
            lastNameP = "López",
            lastNameM = "García",
            phone = "644 987 6543",
            age = "28",
            allergies = "Penicilina",
            conditions = "Asma leve",
            pastAppointments = mutableListOf(
                Appointment(
                    folio = "#00074",
                    patientName = "María López",
                    specialty = "Odontología",
                    clinicName = "Dental Care Plus",
                    date = "10/09/2026",
                    time = "10:00 AM a 10:30 AM",
                    status = "FINALIZADA"
                )
            )
        )
    )

    // Horarios disponibles compartidos para agendar y reprogramar
    fun getHoursForDate(date: String): List<String> = when (date) {
        "19/11/2026" -> listOf("10:00 AM a 10:30 AM", "12:45 PM a 01:10 PM", "04:00 PM a 04:30 PM")
        "20/11/2026" -> listOf("09:00 AM a 09:30 AM", "11:30 AM a 12:00 PM")
        "21/11/2026" -> listOf("09:30 AM a 10:00 AM", "10:30 AM a 11:00 AM", "01:00 PM a 01:30 PM")
        else -> emptyList()
    }
}