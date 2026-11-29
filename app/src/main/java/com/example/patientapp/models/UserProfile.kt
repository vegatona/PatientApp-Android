package com.example.patientapp.models

data class UserProfile(
    val email: String,
    val password: String,
    var firstName: String,
    var lastNameP: String,
    var lastNameM: String,
    var phone: String,
    var age: String,
    var allergies: String,
    var conditions: String = "",
    val upcomingAppointments: MutableList<Appointment> = mutableListOf(),
    val pastAppointments: MutableList<Appointment> = mutableListOf()
) {
    val fullName: String
        get() = "$firstName $lastNameP $lastNameM".trim()
}