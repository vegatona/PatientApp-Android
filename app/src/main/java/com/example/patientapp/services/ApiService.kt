package com.example.patientapp.services

import com.example.patientapp.models.ClinicaPublica
import com.example.patientapp.models.LoginRequest
import com.example.patientapp.models.RegisterRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("api/Usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<ResponseBody>

    @POST("api/Usuarios/registro-paciente")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>

    @GET("api/Clinicas/publicas")
    suspend fun getClinicasPublicas(): Response<List<ClinicaPublica>>
}