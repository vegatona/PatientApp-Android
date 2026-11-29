package com.example.patientapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.patientapp.models.ClinicaPublica
import com.example.patientapp.models.Appointment
import com.example.patientapp.services.AppointmentStore

class ScheduleAppointmentActivity : AppCompatActivity() {

    private var esMenorDeEdad = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_appointment)

        @Suppress("DEPRECATION")
        val clinica = intent.getSerializableExtra("CLINICA") as? ClinicaPublica

        // Flecha de regresar a Detalles
        findViewById<ImageButton>(R.id.btnBackSchedule).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.tvScheduleClinicName).text = clinica?.nombre ?: "Clínica"

        val rgTipo = findViewById<RadioGroup>(R.id.rgTipoPaciente)
        val tvTituloPaciente = findViewById<TextView>(R.id.tvTituloPaciente)
        val etPacNombre = findViewById<EditText>(R.id.etPacNombre)
        val etPacApellidos = findViewById<EditText>(R.id.etPacApellidos)
        val etPacEdad = findViewById<EditText>(R.id.etPacEdad)
        val etPacContacto = findViewById<EditText>(R.id.etPacContacto)

        val llSeccionTutor = findViewById<LinearLayout>(R.id.llSeccionTutor)
        val etTutorNombre = findViewById<EditText>(R.id.etTutorNombre)
        val etTutorApellidos = findViewById<EditText>(R.id.etTutorApellidos)
        val etTutorEdad = findViewById<EditText>(R.id.etTutorEdad)
        val etTutorContacto = findViewById<EditText>(R.id.etTutorContacto)

        val spEspecialidad = findViewById<Spinner>(R.id.spEspecialidadCita)

        val especialidadesActivas = clinica?.especialidades
            ?.filter { it.estado.equals("Activa", ignoreCase = true) }
            ?: emptyList()

        val opcionesEspecialidad = if (especialidadesActivas.isNotEmpty()) {
            listOf("Selecciona una especialidad...") + especialidadesActivas.map { "${it.icono} ${it.nombre}" }
        } else {
            listOf("Consulta General")
        }

        spEspecialidad.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            opcionesEspecialidad
        )

        val spDia = findViewById<Spinner>(R.id.spDiaCita)
        val spHora = findViewById<Spinner>(R.id.spHoraCita)
        val btnConfirmar = findViewById<Button>(R.id.btnConfirmarCita)

        // Cambiar campos según si es mayor o menor de edad
        rgTipo.setOnCheckedChangeListener { _, checkedId ->
            esMenorDeEdad = (checkedId == R.id.rbMenorEdad)
            etPacEdad.error = null
            etTutorEdad.error = null

            if (esMenorDeEdad) {
                tvTituloPaciente.text = "Datos del Menor"
                etPacContacto.visibility = View.GONE
                llSeccionTutor.visibility = View.VISIBLE
            } else {
                tvTituloPaciente.text = "Datos del Paciente"
                etPacContacto.visibility = View.VISIBLE
                llSeccionTutor.visibility = View.GONE
            }
        }

        // Configurar días disponibles
        val dias = listOf("Selecciona un día...", "02/12/2026", "04/12/2026")
        spDia.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dias)

        // Estado inicial de horas
        fun cargarHoras(lista: List<String>, habilitado: Boolean) {
            spHora.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, lista)
            spHora.setSelection(0) // Siempre reinicia la selección al cambiar de día
            spHora.isEnabled = habilitado
        }

        cargarHoras(listOf("Primero elige un día..."), false)

        // Al cambiar de día, borra la hora anterior y carga los horarios de ese día
        spDia.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (dias[position]) {
                    "02/12/2026" -> cargarHoras(
                        listOf("Selecciona un horario...", "5:00 PM a 5:30 PM", "6:00 PM a 6:15 PM"),
                        true
                    )
                    "04/12/2026" -> cargarHoras(
                        listOf("Selecciona un horario...", "10:00 AM a 10:30 AM", "11:30 AM a 12:00 PM", "4:00 PM a 4:30 PM"),
                        true
                    )
                    else -> cargarHoras(listOf("Primero elige un día..."), false)
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Validar y confirmar cita
        btnConfirmar.setOnClickListener {
            if (etPacNombre.text.isNullOrBlank()) {
                etPacNombre.error = "Ingresa el nombre"
                etPacNombre.requestFocus()
                return@setOnClickListener
            }
            if (etPacApellidos.text.isNullOrBlank()) {
                etPacApellidos.error = "Ingresa los apellidos"
                etPacApellidos.requestFocus()
                return@setOnClickListener
            }

            val edadPaciente = etPacEdad.text.toString().trim().toIntOrNull()
            if (edadPaciente == null || edadPaciente <= 0) {
                etPacEdad.error = "Ingresa una edad válida"
                etPacEdad.requestFocus()
                return@setOnClickListener
            }

            if (esMenorDeEdad) {
                if (edadPaciente >= 18) {
                    etPacEdad.error = "Un menor de edad debe tener menos de 18 años"
                    etPacEdad.requestFocus()
                    return@setOnClickListener
                }
                if (etTutorNombre.text.isNullOrBlank()) {
                    etTutorNombre.error = "Ingresa el nombre del tutor"
                    etTutorNombre.requestFocus()
                    return@setOnClickListener
                }
                if (etTutorApellidos.text.isNullOrBlank()) {
                    etTutorApellidos.error = "Ingresa los apellidos del tutor"
                    etTutorApellidos.requestFocus()
                    return@setOnClickListener
                }
                val edadTutor = etTutorEdad.text.toString().trim().toIntOrNull()
                if (edadTutor == null || edadTutor < 18) {
                    etTutorEdad.error = "El tutor debe tener 18 años o más"
                    etTutorEdad.requestFocus()
                    return@setOnClickListener
                }
                if (etTutorContacto.text.toString().trim().length != 10) {
                    etTutorContacto.error = "El contacto debe tener 10 dígitos"
                    etTutorContacto.requestFocus()
                    return@setOnClickListener
                }
            } else {
                if (edadPaciente < 18) {
                    etPacEdad.error = "Un mayor de edad debe tener 18 años o más"
                    etPacEdad.requestFocus()
                    return@setOnClickListener
                }
                if (etPacContacto.text.toString().trim().length != 10) {
                    etPacContacto.error = "El contacto debe tener 10 dígitos"
                    etPacContacto.requestFocus()
                    return@setOnClickListener
                }
            }

            if (especialidadesActivas.isNotEmpty() && spEspecialidad.selectedItemPosition == 0) {
                Toast.makeText(this, "Selecciona una especialidad", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (spDia.selectedItemPosition == 0) {
                Toast.makeText(this, "Selecciona un día disponible", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (spHora.selectedItemPosition == 0) {
                Toast.makeText(this, "Selecciona un horario disponible", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val diaElegido = spDia.selectedItem.toString()
            val horaElegida = spHora.selectedItem.toString()

            val nombreCompleto = "${etPacNombre.text.toString().trim()} ${etPacApellidos.text.toString().trim()}"
            val folioGenerado = "#${(10000..99999).random()}"
            val especialidadElegida = if (especialidadesActivas.isNotEmpty()) {
                especialidadesActivas[spEspecialidad.selectedItemPosition - 1].nombre
            } else {
                "Consulta General"
            }

            AppointmentStore.proximas.add(
                0,
                Appointment(
                    folio = folioGenerado,
                    patientName = nombreCompleto,
                    specialty = especialidadElegida,
                    clinicName = clinica?.nombre ?: "Clínica",
                    date = diaElegido,
                    time = horaElegida,
                    status = "PENDIENTE"
                )
            )

            Toast.makeText(
                this,
                "¡Cita confirmada para el $diaElegido ($horaElegida)!",
                Toast.LENGTH_LONG
            ).show()

            // Regresar directo a Explorar (HomeActivity)
            val intent = Intent(this, HomeActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}