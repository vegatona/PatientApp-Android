package com.example.patientapp

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.patientapp.adapters.ClinicsAdapter
import com.example.patientapp.models.ClinicaPublica
import android.content.Intent

class ClinicDetailsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clinic_details)

        // Flecha de regresar
        findViewById<ImageButton>(R.id.btnBackDetails).setOnClickListener {
            finish()
        }

        @Suppress("DEPRECATION")
        val clinica = intent.getSerializableExtra("CLINICA") as? ClinicaPublica ?: return

        val ivLogo = findViewById<ImageView>(R.id.ivDetailLogo)
        val tvNombre = findViewById<TextView>(R.id.tvDetailNombre)
        val tvPlan = findViewById<TextView>(R.id.tvDetailPlan)
        val tvDescripcion = findViewById<TextView>(R.id.tvDetailDescripcion)
        val tvDireccion = findViewById<TextView>(R.id.tvDetailDireccion)
        val tvTelefono = findViewById<TextView>(R.id.tvDetailTelefono)
        val llEspecialidades = findViewById<LinearLayout>(R.id.llEspecialidadesContainer)
        val btnAgendar = findViewById<Button>(R.id.btnAgendarCita)

        tvNombre.text = clinica.nombre
        tvPlan.text = "Plan ${clinica.plan}"
        tvDescripcion.text = clinica.descripcion
        tvDireccion.text = clinica.direccion
        tvTelefono.text = clinica.telefono

        val bitmap = ClinicsAdapter.decodeBase64Image(clinica.logo)
        if (bitmap != null) {
            ivLogo.setImageBitmap(bitmap)
        } else {
            ivLogo.setImageResource(android.R.drawable.ic_menu_gallery)
            ivLogo.scaleType = ImageView.ScaleType.CENTER_INSIDE
        }

        // Llenar la lista de especialidades
        if (clinica.especialidades.isEmpty()) {
            val tvVacio = TextView(this).apply {
                text = "Sin especialidades registradas."
                setTextColor(Color.GRAY)
            }
            llEspecialidades.addView(tvVacio)
        } else {
            for (esp in clinica.especialidades) {
                val fila = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setBackgroundColor(Color.WHITE)
                    setPadding(30, 24, 30, 24)
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.bottomMargin = 16
                    layoutParams = params
                }

                val tvNombreEsp = TextView(this).apply {
                    text = "${esp.icono}  ${esp.nombre}"
                    textSize = 15f
                    setTextColor(Color.parseColor("#111111"))
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }

                val esActiva = esp.estado.equals("Activa", ignoreCase = true)
                val tvEstado = TextView(this).apply {
                    text = esp.estado
                    textSize = 12f
                    setPadding(20, 8, 20, 8)
                    setTextColor(if (esActiva) Color.parseColor("#059669") else Color.parseColor("#DC2626"))
                    setBackgroundColor(if (esActiva) Color.parseColor("#D1FAE5") else Color.parseColor("#FEE2E2"))
                }

                fila.addView(tvNombreEsp)
                fila.addView(tvEstado)
                llEspecialidades.addView(fila)
            }
        }

        // Botón Agendar Cita (listo para conectar a tu API)
        btnAgendar.setOnClickListener {
            val intent = Intent(this, ScheduleAppointmentActivity::class.java)
            intent.putExtra("CLINICA", clinica)
            startActivity(intent)
        }
    }
}