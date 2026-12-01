package com.example.patientapp

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientapp.models.ClinicaPublica
import com.example.patientapp.models.SolicitarCitaRequest
import com.example.patientapp.services.RetrofitClient
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class ScheduleAppointmentActivity : AppCompatActivity() {

    private var selectedYear = -1
    private var selectedMonth = -1
    private var selectedDay = -1
    private var selectedHour = -1
    private var selectedMinute = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_appointment)

        @Suppress("DEPRECATION")
        val clinica = intent.getSerializableExtra("CLINICA") as? ClinicaPublica
        val clinicaId = clinica?.id ?: 1

        findViewById<ImageButton>(R.id.btnBackSchedule).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvScheduleClinicName).text = clinica?.nombre ?: "Clínica"

        val etFechaCita = findViewById<EditText>(R.id.etFechaCita)
        val etHoraCita = findViewById<EditText>(R.id.etHoraCita)
        val etMotivo = findViewById<EditText>(R.id.etMotivoConsulta)
        val etNotas = findViewById<EditText>(R.id.etNotasPaciente)
        val pbLoading = findViewById<ProgressBar>(R.id.pbSolicitarCita)
        val btnConfirmar = findViewById<Button>(R.id.btnConfirmarCita)

        // Abrir Calendario (bloquea fechas pasadas)
        etFechaCita.setOnClickListener {
            val cal = Calendar.getInstance()
            val dialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    selectedYear = year
                    selectedMonth = month + 1
                    selectedDay = dayOfMonth
                    etFechaCita.setText(
                        String.format(Locale.getDefault(), "%02d/%02d/%04d", selectedDay, selectedMonth, selectedYear)
                    )
                    etFechaCita.error = null
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.minDate = System.currentTimeMillis() - 1000
            dialog.show()
        }

        // Abrir Reloj
        etHoraCita.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    selectedHour = hourOfDay
                    selectedMinute = minute
                    etHoraCita.setText(
                        String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
                    )
                    etHoraCita.error = null
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                true
            ).show()
        }

        // Enviar solicitud a POST /api/Citas/solicitar
        btnConfirmar.setOnClickListener {
            val motivo = etMotivo.text.toString().trim()
            val notas = etNotas.text.toString().trim()

            if (selectedYear == -1) {
                etFechaCita.error = "Elige una fecha"
                Toast.makeText(this, "Selecciona una fecha en el calendario", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedHour == -1) {
                etHoraCita.error = "Elige una hora"
                Toast.makeText(this, "Selecciona una hora en el reloj", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (motivo.isEmpty()) {
                etMotivo.error = "Ingresa el motivo de la consulta"
                etMotivo.requestFocus()
                return@setOnClickListener
            }

            val fechaHoraIso = String.format(
                Locale.US,
                "%04d-%02d-%02dT%02d:%02d:00.000Z",
                selectedYear, selectedMonth, selectedDay, selectedHour, selectedMinute
            )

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
                            "¡Cita solicitada correctamente!",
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
}