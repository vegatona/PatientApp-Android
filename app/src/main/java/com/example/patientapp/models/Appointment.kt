package com.example.patientapp.models

import java.io.Serializable

data class Appointment(
    val folio: String,
    val patientName: String,
    val specialty: String,
    val clinicName: String,
    var date: String,
    var time: String,
    var status: String = "PENDIENTE",
    var cancelReason: String = ""
) : Serializable