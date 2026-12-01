package com.example.patientapp.services

import com.example.patientapp.models.ClinicaPublica
import com.example.patientapp.models.LoginRequest
import com.example.patientapp.models.RegisterRequest
import com.example.patientapp.models.SolicitarCitaRequest
import com.example.patientapp.models.PerfilPacienteResponse
import com.example.patientapp.models.ActualizarPerfilRequest
import com.example.patientapp.models.EnviarCodigoRequest
import com.example.patientapp.models.ValidarCodigoRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface ApiService {
    @POST("api/Usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<ResponseBody>

    @POST("api/Usuarios/registro-paciente")
    suspend fun register(@Body request: RegisterRequest): Response<ResponseBody>

    @GET("api/Clinicas/publicas")
    suspend fun getClinicasPublicas(): Response<List<ClinicaPublica>>

    @POST("api/Citas/solicitar")
    suspend fun solicitarCita(@Body request: SolicitarCitaRequest): Response<ResponseBody>

    @GET("api/Citas/mis-citas")
    suspend fun getMisCitas(): Response<ResponseBody>

    @GET("api/Pacientes/mi-perfil")
    suspend fun getMiPerfil(): Response<PerfilPacienteResponse>

    @PUT("api/Pacientes/mi-perfil")
    suspend fun actualizarMiPerfil(@Body request: ActualizarPerfilRequest): Response<ResponseBody>

    @POST("api/Verificacion/enviar-codigo")
    suspend fun enviarCodigo(@Body request: EnviarCodigoRequest): Response<ResponseBody>

    @POST("api/Verificacion/validar-codigo")
    suspend fun validarCodigo(@Body request: ValidarCodigoRequest): Response<ResponseBody>
}