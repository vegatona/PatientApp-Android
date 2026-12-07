package com.example.patientapp.fragments

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.R
import com.example.patientapp.adapters.AppointmentsAdapter
import com.example.patientapp.models.Appointment
import com.example.patientapp.services.NotificationHelper
import com.example.patientapp.services.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class MyAppointmentsFragment : Fragment() {

    companion object {
        fun newInstance(abrirHistorial: Boolean = false): MyAppointmentsFragment {
            return MyAppointmentsFragment().apply {
                arguments = Bundle().apply {
                    putBoolean("ABRIR_HISTORIAL", abrirHistorial)
                }
            }
        }
    }

    private val proximas = mutableListOf<Appointment>()
    private val historial = mutableListOf<Appointment>()

    private var viendoHistorial = false
    private var pollingJob: Job? = null
    private var estaCargando = false

    private lateinit var adapter: AppointmentsAdapter
    private lateinit var btnProximas: Button
    private lateinit var btnHistorial: Button
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var rvAppointments: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_my_appointments, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnRefresh = view.findViewById<ImageButton>(R.id.btnRefreshAppointments)
        btnProximas = view.findViewById(R.id.btnTabProximas)
        btnHistorial = view.findViewById(R.id.btnTabHistorial)
        pbLoading = view.findViewById(R.id.pbLoadingAppointments)
        tvEmpty = view.findViewById(R.id.tvEmptyAppointments)
        rvAppointments = view.findViewById(R.id.rvAppointments)

        // Si viene desde una notificación de cita cancelada, abre directo en Historial
        viendoHistorial = arguments?.getBoolean("ABRIR_HISTORIAL", false) ?: false
        actualizarEstiloPestanas()

        adapter = AppointmentsAdapter(if (viendoHistorial) historial else proximas)
        rvAppointments.layoutManager = LinearLayoutManager(requireContext())
        rvAppointments.adapter = adapter

        // Botón de actualizar manual
        btnRefresh.setOnClickListener {
            cargarCitasDesdeApi(mostrarCarga = true)
        }

        // Pestañas Próximas / Historial
        btnProximas.setOnClickListener {
            viendoHistorial = false
            actualizarEstiloPestanas()
            refrescarLista()
        }

        btnHistorial.setOnClickListener {
            viendoHistorial = true
            actualizarEstiloPestanas()
            refrescarLista()
        }
    }

    override fun onResume() {
        super.onResume()
        cargarCitasDesdeApi(mostrarCarga = true)
        iniciarActualizacionAutomatica()
    }

    override fun onPause() {
        super.onPause()
        pollingJob?.cancel()
    }

    // Consulta la API cada 4 segundos en silencio para detectar cambios rápido
    private fun iniciarActualizacionAutomatica() {
        pollingJob?.cancel()
        pollingJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                delay(4_000L)
                cargarCitasDesdeApi(mostrarCarga = false)
            }
        }
    }

    private fun actualizarEstiloPestanas() {
        if (!viendoHistorial) {
            btnProximas.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2563EB"))
            btnProximas.setTextColor(Color.WHITE)
            btnHistorial.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            btnHistorial.setTextColor(Color.parseColor("#6B7280"))
        } else {
            btnHistorial.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2563EB"))
            btnHistorial.setTextColor(Color.WHITE)
            btnProximas.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            btnProximas.setTextColor(Color.parseColor("#6B7280"))
        }
    }

    private fun actualizarContadores() {
        btnProximas.text = "Próximas (${proximas.size})"
        btnHistorial.text = "Historial (${historial.size})"
    }

    private fun cargarCitasDesdeApi(mostrarCarga: Boolean = true) {
        if (estaCargando) return
        estaCargando = true

        if (mostrarCarga) {
            pbLoading.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }

        viewLifecycleOwner.lifecycleScope.launch {
            try {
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

                    proximas.clear()
                    historial.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)

                        val id = obj.optInt("id", 0)
                        val folio = obj.optString("folio").ifBlank { "#$id" }

                        val clinicaObj = obj.optJSONObject("clinica")
                        val clinicaNombre = obj.optString("clinicaNombre")
                            .ifBlank { clinicaObj?.optString("nombre") ?: "" }
                            .ifBlank { "Clínica #${obj.optInt("clinicaId", 1)}" }

                        val motivo = obj.optString("motivoConsulta")
                            .ifBlank { obj.optString("especialidad") }
                            .ifBlank { "Consulta General" }

                        val fechaHoraIso = obj.optString("fechaHora", "")
                        val (fechaFormateada, horaFormateada) = formatearFechaHora(fechaHoraIso)

                        val estado = obj.optString("estado", "PENDIENTE").uppercase()
                        val motivoCancelacion = obj.optString("motivoCancelacion", "")

                        val cita = Appointment(
                            folio = folio,
                            patientName = obj.optString("pacienteNombre", "Paciente"),
                            specialty = motivo,
                            clinicName = clinicaNombre,
                            date = fechaFormateada,
                            time = horaFormateada,
                            status = estado,
                            cancelReason = motivoCancelacion
                        )

                        if (estado in listOf("CANCELADA", "FINALIZADA", "COMPLETADA", "RECHAZADA")) {
                            historial.add(cita)
                        } else {
                            proximas.add(cita)
                        }
                    }

                    // Detectar cambios de estado y disparar notificaciones
                    verificarCambiosDeEstado(proximas + historial)

                    actualizarContadores()
                    refrescarLista()
                } else if (mostrarCarga) {
                    if (response.code() == 401) {
                        tvEmpty.text = "Sesión expirada. Cierra sesión y vuelve a entrar."
                    } else {
                        tvEmpty.text = "Error al cargar citas (${response.code()})"
                    }
                    tvEmpty.visibility = View.VISIBLE
                    rvAppointments.visibility = View.GONE
                }
            } catch (e: Exception) {
                if (mostrarCarga) {
                    tvEmpty.text = "Error de conexión: ${e.message}"
                    tvEmpty.visibility = View.VISIBLE
                    rvAppointments.visibility = View.GONE
                }
            } finally {
                estaCargando = false
                if (mostrarCarga) {
                    pbLoading.visibility = View.GONE
                }
            }
        }
    }

    private fun formatearFechaHora(iso: String): Pair<String, String> {
        if (!iso.contains("T")) return Pair(iso.ifBlank { "Sin fecha" }, "")
        return try {
            val limpio = iso.substringBefore(".").removeSuffix("Z")
            val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = sdfUtc.parse(limpio) ?: return Pair(iso, "")

            val sdfFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()
            }
            val sdfHora = SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()
            }
            Pair(sdfFecha.format(date), sdfHora.format(date))
        } catch (e: Exception) {
            val partes = iso.split("T")
            Pair(partes[0], partes.getOrElse(1) { "" }.take(5))
        }
    }

    private fun refrescarLista() {
        val lista = if (viendoHistorial) historial else proximas
        adapter.updateData(lista)
        val estaVacia = lista.isEmpty()
        tvEmpty.text = if (viendoHistorial) {
            "No tienes citas en tu historial."
        } else {
            "No tienes citas próximas agendadas."
        }
        tvEmpty.visibility = if (estaVacia) View.VISIBLE else View.GONE
        rvAppointments.visibility = if (estaVacia) View.GONE else View.VISIBLE
    }

    private fun verificarCambiosDeEstado(citas: List<Appointment>) {
        val prefs = requireContext().getSharedPreferences("estados_citas_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()

        for (cita in citas) {
            val key = "cita_${cita.folio}"
            val estadoAnterior = prefs.getString(key, null)
            val estadoActual = cita.status.trim()

            // Si ya existía un estado guardado y cambió:
            if (estadoAnterior != null && !estadoAnterior.equals(estadoActual, ignoreCase = true)) {
                when {
                    estadoActual.equals("AGENDADA", ignoreCase = true) ||
                            estadoActual.equals("APROBADA", ignoreCase = true) ||
                            estadoActual.equals("CONFIRMADA", ignoreCase = true) -> {
                        NotificationHelper.mostrarNotificacionCita(
                            context = requireContext(),
                            citaId = cita.folio.hashCode(),
                            titulo = "¡Cita Confirmada!",
                            mensaje = "Hola ${cita.patientName}, confirmamos que tu cita en ${cita.clinicName} quedó agendada para el ${cita.date} a las ${cita.time}.",
                            abrirHistorial = false
                        )
                    }

                    estadoActual.equals("CANCELADA", ignoreCase = true) -> {
                        val motivoExtra = if (cita.cancelReason.isNotBlank()) " Motivo: ${cita.cancelReason}." else ""
                        NotificationHelper.mostrarNotificacionCita(
                            context = requireContext(),
                            citaId = cita.folio.hashCode(),
                            titulo = "Cita Cancelada",
                            mensaje = "Hola ${cita.patientName}, lamentamos los inconvenientes. Tu cita en ${cita.clinicName} del ${cita.date} a las ${cita.time} fue cancelada.$motivoExtra Te invitamos a reagendar cuando gustes.",
                            abrirHistorial = true
                        )
                    }
                }
            }

            // Guardar el estado actual para la próxima comparación
            editor.putString(key, estadoActual)
        }

        editor.apply()
    }
}