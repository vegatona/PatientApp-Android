package com.example.patientapp.services

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.json.JSONArray
import org.json.JSONObject

class AppointmentCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        SessionManager.init(applicationContext)

        // Verifica que exista una sesión iniciada (ajusta el método si en tu SessionManager se llama distinto)
        val token = SessionManager.getToken()
        if (token.isNullOrBlank()) {
            return Result.success()
        }

        return try {
            val response = RetrofitClient.api.getMisCitas()
            if (response.isSuccessful) {
                val raw = response.body()?.string()?.trim() ?: "[]"
                val jsonArray = if (raw.startsWith("[")) {
                    JSONArray(raw)
                } else {
                    JSONObject(raw).optJSONArray("data")
                        ?: JSONObject(raw).optJSONArray("citas")
                        ?: JSONArray()
                }

                val prefs = applicationContext.getSharedPreferences("estados_citas_prefs", Context.MODE_PRIVATE)
                val editor = prefs.edit()

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val id = obj.optInt("id", 0)
                    val folio = obj.optString("folio").ifBlank { "#$id" }
                    val paciente = obj.optString("pacienteNombre", "Paciente")

                    val clinicaObj = obj.optJSONObject("clinica")
                    val clinicaNombre = obj.optString("clinicaNombre")
                        .ifBlank { clinicaObj?.optString("nombre") ?: "" }
                        .ifBlank { "Clínica #${obj.optInt("clinicaId", 1)}" }

                    val fechaHoraIso = obj.optString("fechaHora", "")
                    val (fecha, hora) = formatearFechaHora(fechaHoraIso)
                    val estadoActual = obj.optString("estado", "PENDIENTE").uppercase().trim()
                    val motivoCancelacion = obj.optString("motivoCancelacion", "")

                    val key = "cita_$folio"
                    val estadoAnterior = prefs.getString(key, null)

                    if (estadoAnterior != null && !estadoAnterior.equals(estadoActual, ignoreCase = true)) {
                        when {
                            estadoActual in listOf("AGENDADA", "APROBADA", "CONFIRMADA") -> {
                                NotificationHelper.mostrarNotificacionCita(
                                    context = applicationContext,
                                    citaId = folio.hashCode(),
                                    titulo = "¡Cita Confirmada!",
                                    mensaje = "Hola $paciente, confirmamos que tu cita en $clinicaNombre quedó agendada para el $fecha a las $hora.",
                                    abrirHistorial = false
                                )
                            }
                            estadoActual == "CANCELADA" -> {
                                val motivoExtra = if (motivoCancelacion.isNotBlank()) " Motivo: $motivoCancelacion." else ""
                                NotificationHelper.mostrarNotificacionCita(
                                    context = applicationContext,
                                    citaId = folio.hashCode(),
                                    titulo = "Cita Cancelada",
                                    mensaje = "Hola $paciente, lamentamos los inconvenientes. Tu cita en $clinicaNombre del $fecha a las $hora fue cancelada.$motivoExtra Te invitamos a reagendar cuando gustes.",
                                    abrirHistorial = true
                                )
                            }
                        }
                    }

                    editor.putString(key, estadoActual)
                }

                editor.apply()
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun formatearFechaHora(iso: String): Pair<String, String> {
        if (!iso.contains("T")) return Pair(iso.ifBlank { "Sin fecha" }, "")
        val partes = iso.split("T")
        val fechaPartes = partes[0].split("-")
        val fecha = if (fechaPartes.size == 3) "${fechaPartes[2]}/${fechaPartes[1]}/${fechaPartes[0]}" else partes[0]
        return Pair(fecha, partes[1].take(5))
    }
}