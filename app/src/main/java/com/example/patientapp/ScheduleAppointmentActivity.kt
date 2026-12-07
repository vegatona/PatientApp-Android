package com.example.patientapp

import android.app.DatePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientapp.models.ClinicaPublica
import com.example.patientapp.models.SolicitarCitaRequest
import com.example.patientapp.services.RetrofitClient
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.TimeZone

class ScheduleAppointmentActivity : AppCompatActivity() {

    private var selectedYear = -1
    private var selectedMonth = -1
    private var selectedDay = -1
    private var selectedDayOfWeek = Calendar.MONDAY
    private var esAm = true

    private lateinit var btnAm: Button
    private lateinit var btnPm: Button
    private lateinit var spHorarios: Spinner
    private lateinit var pbLoading: ProgressBar
    private lateinit var btnConfirmar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_appointment)

        @Suppress("DEPRECATION")
        val clinica = intent.getSerializableExtra("CLINICA") as? ClinicaPublica
        val clinicaId = clinica?.id ?: 1
        val clinicaNombre = clinica?.nombre ?: "Clínica"

        findViewById<ImageButton>(R.id.btnBackSchedule).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvScheduleClinicName).text = clinicaNombre

        val etFechaCita = findViewById<EditText>(R.id.etFechaCita)
        btnAm = findViewById(R.id.btnAm)
        btnPm = findViewById(R.id.btnPm)
        spHorarios = findViewById(R.id.spHorarios)
        val etMotivo = findViewById<EditText>(R.id.etMotivoConsulta)
        val etNotas = findViewById<EditText>(R.id.etNotasPaciente)
        pbLoading = findViewById(R.id.pbSolicitarCita)
        btnConfirmar = findViewById(R.id.btnConfirmarCita)

        // Configurar botones AM / PM y cargar horarios iniciales
        actualizarEstiloAmPm()
        actualizarHorariosDisponibles()

        btnAm.setOnClickListener {
            esAm = true
            actualizarEstiloAmPm()
            actualizarHorariosDisponibles()
        }

        btnPm.setOnClickListener {
            esAm = false
            actualizarEstiloAmPm()
            actualizarHorariosDisponibles()
        }

        // Abrir Calendario (bloquea fechas anteriores a 2 semanas / 14 días)
        etFechaCita.setOnClickListener {
            val calMinimo = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 14)
                // Si el día mínimo cae en miércoles o domingo, avanzamos al siguiente día abierto
                while (get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY ||
                    get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val initYear = if (selectedYear != -1) selectedYear else calMinimo.get(Calendar.YEAR)
            val initMonth = if (selectedMonth != -1) selectedMonth - 1 else calMinimo.get(Calendar.MONTH)
            val initDay = if (selectedDay != -1) selectedDay else calMinimo.get(Calendar.DAY_OF_MONTH)

            val dialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val calElegida = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth)
                    }
                    val diaSemana = calElegida.get(Calendar.DAY_OF_WEEK)

                    // Bloquear miércoles y domingo
                    if (diaSemana == Calendar.WEDNESDAY || diaSemana == Calendar.SUNDAY) {
                        selectedYear = -1
                        selectedMonth = -1
                        selectedDay = -1
                        etFechaCita.setText("")
                        etFechaCita.error = "Cerrado miércoles y domingos"
                        Toast.makeText(
                            this,
                            "La clínica permanece cerrada los miércoles y domingos. Elige otro día.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@DatePickerDialog
                    }

                    selectedYear = year
                    selectedMonth = month + 1
                    selectedDay = dayOfMonth
                    selectedDayOfWeek = diaSemana

                    etFechaCita.setText(
                        String.format(Locale.getDefault(), "%02d/%02d/%04d", selectedDay, selectedMonth, selectedYear)
                    )
                    etFechaCita.error = null
                    actualizarHorariosDisponibles()
                },
                initYear,
                initMonth,
                initDay
            )
            dialog.datePicker.minDate = calMinimo.timeInMillis
            dialog.show()
        }

        // Bloquear agendamiento si la clínica no tiene especialistas activos
        val tieneEspecialistas = (clinica?.totalEspecialistas ?: 0) > 0
        if (!tieneEspecialistas) {
            btnConfirmar.isEnabled = false
            btnConfirmar.text = "Sin especialistas activos"
            btnConfirmar.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
            etFechaCita.isEnabled = false
            btnAm.isEnabled = false
            btnPm.isEnabled = false
            spHorarios.isEnabled = false
            etMotivo.isEnabled = false
            etNotas.isEnabled = false

            Toast.makeText(
                this,
                "No hay especialistas activos todavía asignados a esta clínica.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Validar y mostrar diálogo de confirmación antes de agendar
        btnConfirmar.setOnClickListener {
            val motivo = etMotivo.text.toString().trim()
            val notas = etNotas.text.toString().trim()

            if (selectedYear == -1) {
                etFechaCita.error = "Elige una fecha"
                Toast.makeText(this, "Selecciona una fecha en el calendario", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val horaTexto = spHorarios.selectedItem?.toString()
            if (horaTexto.isNullOrBlank()) {
                Toast.makeText(this, "Selecciona un horario disponible", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (motivo.isEmpty()) {
                etMotivo.error = "Ingresa el motivo de la consulta"
                etMotivo.requestFocus()
                return@setOnClickListener
            }

            val fechaTexto = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                selectedDay, selectedMonth, selectedYear
            )

            AlertDialog.Builder(this)
                .setTitle("Confirmar solicitud de cita")
                .setMessage(
                    "¿Deseas agendar tu cita con los siguientes datos?\n\n" +
                            "Clínica: $clinicaNombre\n" +
                            "Fecha: $fechaTexto\n" +
                            "Hora: $horaTexto\n" +
                            "Motivo: $motivo"
                )
                .setPositiveButton("Sí, agendar") { _, _ ->
                    val (hora24, minuto) = parsearHora24(horaTexto)
                    enviarSolicitudCita(clinicaId, hora24, minuto, motivo, notas)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun actualizarEstiloAmPm() {
        val azul = ColorStateList.valueOf(Color.parseColor("#2563EB"))
        val gris = ColorStateList.valueOf(Color.parseColor("#E5E7EB"))

        if (esAm) {
            btnAm.backgroundTintList = azul
            btnAm.setTextColor(Color.WHITE)
            btnPm.backgroundTintList = gris
            btnPm.setTextColor(Color.parseColor("#374151"))
        } else {
            btnPm.backgroundTintList = azul
            btnPm.setTextColor(Color.WHITE)
            btnAm.backgroundTintList = gris
            btnAm.setTextColor(Color.parseColor("#374151"))
        }
    }

    private fun actualizarHorariosDisponibles() {
        val (inicioMinutos, finMinutos) = when (selectedDayOfWeek) {
            Calendar.SATURDAY -> Pair(8 * 60, 21 * 60) // Sábado: 8:00 AM a 9:00 PM
            else -> Pair(7 * 60, 22 * 60 + 30)         // Lun, Mar, Jue, Vie: 7:00 AM a 10:30 PM
        }

        val horarios = mutableListOf<String>()
        var actual = inicioMinutos

        while (actual <= finMinutos) {
            val hora24 = actual / 60
            val minuto = actual % 60
            val esHorarioAm = hora24 < 12

            if (esHorarioAm == esAm) {
                val hora12 = when {
                    hora24 == 0 -> 12
                    hora24 > 12 -> hora24 - 12
                    else -> hora24
                }
                val sufijo = if (esHorarioAm) "AM" else "PM"
                horarios.add(String.format(Locale.getDefault(), "%d:%02d %s", hora12, minuto, sufijo))
            }
            actual += 30
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, horarios)
        spHorarios.adapter = adapter
    }

    private fun parsearHora24(horaTexto: String): Pair<Int, Int> {
        val partes = horaTexto.split(" ")
        val hm = partes[0].split(":")
        var hora = hm[0].toInt()
        val minuto = hm[1].toInt()
        val sufijo = partes[1]

        if (sufijo == "PM" && hora != 12) hora += 12
        if (sufijo == "AM" && hora == 12) hora = 0

        return Pair(hora, minuto)
    }

    private fun enviarSolicitudCita(
        clinicaId: Int,
        hora24: Int,
        minuto: Int,
        motivo: String,
        notas: String
    ) {
        // Convierte tu hora local a UTC antes de enviarla a la API
        val calLocal = Calendar.getInstance().apply {
            set(selectedYear, selectedMonth - 1, selectedDay, hora24, minuto, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val fechaHoraIso = sdfUtc.format(calLocal.time)

        val request = SolicitarCitaRequest(
            clinicaId = clinicaId,
            doctorId = 1, // Asignado automáticamente
            fechaHora = fechaHoraIso,
            motivoConsulta = motivo,
            notasPaciente = notas
        )

        btnConfirmar.isEnabled = false
        pbLoading.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.solicitarCita(request)
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@ScheduleAppointmentActivity,
                        "¡Cita agendada! En espera de la confirmación del doctor.",
                        Toast.LENGTH_LONG
                    ).show()

                    val intent = Intent(this@ScheduleAppointmentActivity, HomeActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                    finish()
                } else if (response.code() == 401) {
                    Toast.makeText(
                        this@ScheduleAppointmentActivity,
                        "Sesión expirada o sin token. Cierra sesión y vuelve a entrar.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Error ${response.code()}"
                    Toast.makeText(
                        this@ScheduleAppointmentActivity,
                        "No se pudo agendar: $errorMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ScheduleAppointmentActivity,
                    "Error de conexión: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                btnConfirmar.isEnabled = true
                pbLoading.visibility = View.GONE
            }
        }
    }
}