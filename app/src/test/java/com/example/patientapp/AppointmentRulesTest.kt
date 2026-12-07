package com.example.patientapp

import com.example.patientapp.models.Especialidad
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class AppointmentRulesTest {

    // 1. Probar que miércoles y domingo están cerrados
    @Test
    fun `miercoles y domingo deben estar cerrados`() {
        val esMiercolesCerrado = esDiaCerrado(Calendar.WEDNESDAY)
        val esDomingoCerrado = esDiaCerrado(Calendar.SUNDAY)
        val esLunesCerrado = esDiaCerrado(Calendar.MONDAY)

        assertTrue(esMiercolesCerrado)
        assertTrue(esDomingoCerrado)
        assertFalse(esLunesCerrado)
    }

    // 2. Probar que una clínica sin especialistas no permite agendar
    @Test
    fun `clinica con cero especialistas no permite agendar`() {
        val totalEspecialistas = 0
        val puedeAgendar = totalEspecialistas > 0

        assertFalse(puedeAgendar)
    }

    // 3. Probar validación de teléfono a 10 dígitos
    @Test
    fun `telefono debe tener exactamente 10 digitos`() {
        assertTrue(esTelefonoValido("6441234567"))
        assertFalse(esTelefonoValido("644123"))
        assertFalse(esTelefonoValido("644123456789"))
    }

    // 4. Probar clasificación de citas en Historial vs Próximas
    @Test
    fun `cita cancelada debe ir al historial`() {
        val estado = "CANCELADA"
        val vaAlHistorial = estado in listOf("CANCELADA", "FINALIZADA", "COMPLETADA", "RECHAZADA")

        assertTrue(vaAlHistorial)
        assertEquals("CANCELADA", estado)
    }

    // 5. Probar conversión de hora AM/PM a formato 24 horas
    @Test
    fun `conversion de hora AM PM a 24 horas debe manejar mediodia y medianoche`() {
        assertEquals(Pair(0, 0), parsearHora24("12:00 AM"))
        assertEquals(Pair(12, 30), parsearHora24("12:30 PM"))
        assertEquals(Pair(15, 0), parsearHora24("03:00 PM"))
        assertEquals(Pair(8, 30), parsearHora24("08:30 AM"))
    }

    // 6. Probar que solo se notifique cuando realmente cambió el estado
    @Test
    fun `notificacion solo se dispara si el estado cambio y existia estado previo`() {
        assertFalse(debeNotificar(estadoAnterior = null, estadoActual = "PENDIENTE"))
        assertFalse(debeNotificar(estadoAnterior = "PENDIENTE", estadoActual = "PENDIENTE"))
        assertTrue(debeNotificar(estadoAnterior = "PENDIENTE", estadoActual = "AGENDADA"))
        assertTrue(debeNotificar(estadoAnterior = "PENDIENTE", estadoActual = "CANCELADA"))
    }

    // 7. Probar filtro de especialidades activas en ClinicaPublica
    @Test
    fun `solo deben mostrarse especialidades con estado Activa`() {
        val especialidades = listOf(
            Especialidad(1, "Cardiología", "", "Activa"),
            Especialidad(2, "Pediatría", "", "Inactiva"),
            Especialidad(3, "Dental", "", "activa")
        )

        val activas = especialidades
            .filter { it.estado.equals("Activa", ignoreCase = true) }
            .map { it.nombre }

        assertEquals(listOf("Cardiología", "Dental"), activas)
    }

    // 8. Probar horario de cierre según día de la semana
    @Test
    fun `sabado debe cerrar a las 21 horas y lunes a las 22 30`() {
        val horarioSabado = obtenerRangoMinutos(Calendar.SATURDAY)
        val horarioLunes = obtenerRangoMinutos(Calendar.MONDAY)

        assertEquals(Pair(8 * 60, 21 * 60), horarioSabado)
        assertEquals(Pair(7 * 60, 22 * 60 + 30), horarioLunes)
    }

    // 9. Probar conversión de fecha ISO UTC a hora local y manejo de fecha vacía
    @Test
    fun `formateo de fecha UTC debe convertir a hora local y manejar cadena vacia`() {
        val zonaSonora = TimeZone.getTimeZone("GMT-7")
        val resultado = formatearFechaHora("2026-12-23T19:00:00.000Z", zonaSonora)
        val resultadoVacio = formatearFechaHora("", zonaSonora)

        assertEquals(Pair("23/12/2026", "12:00"), resultado)
        assertEquals(Pair("Sin fecha", ""), resultadoVacio)
    }

    // --- Funciones auxiliares ---
    private fun esDiaCerrado(dayOfWeek: Int): Boolean {
        return dayOfWeek == Calendar.WEDNESDAY || dayOfWeek == Calendar.SUNDAY
    }

    private fun esTelefonoValido(telefono: String): Boolean {
        return telefono.length == 10 && telefono.all { it.isDigit() }
    }

    private fun parsearHora24(horaTexto: String): Pair<Int, Int> {
        val partes = horaTexto.trim().split(" ")
        val hm = partes[0].split(":")
        var hora = hm[0].toInt()
        val minuto = hm[1].toInt()
        val periodo = partes[1].uppercase()

        if (periodo == "PM" && hora != 12) hora += 12
        if (periodo == "AM" && hora == 12) hora = 0
        return Pair(hora, minuto)
    }

    private fun debeNotificar(estadoAnterior: String?, estadoActual: String): Boolean {
        return estadoAnterior != null && !estadoAnterior.equals(estadoActual, ignoreCase = true)
    }

    private fun obtenerRangoMinutos(dayOfWeek: Int): Pair<Int, Int> {
        return when (dayOfWeek) {
            Calendar.SATURDAY -> Pair(8 * 60, 21 * 60)
            else -> Pair(7 * 60, 22 * 60 + 30)
        }
    }

    private fun formatearFechaHora(
        iso: String,
        zonaDestino: TimeZone = TimeZone.getDefault()
    ): Pair<String, String> {
        if (!iso.contains("T")) return Pair(iso.ifBlank { "Sin fecha" }, "")
        return try {
            val limpio = iso.substringBefore(".").removeSuffix("Z")
            val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = sdfUtc.parse(limpio) ?: return Pair(iso, "")

            val sdfFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                timeZone = zonaDestino
            }
            val sdfHora = SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
                timeZone = zonaDestino
            }
            Pair(sdfFecha.format(date), sdfHora.format(date))
        } catch (e: Exception) {
            val partes = iso.split("T")
            Pair(partes[0], partes.getOrElse(1) { "" }.take(5))
        }
    }
}