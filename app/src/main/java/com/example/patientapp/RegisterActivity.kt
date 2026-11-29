package com.example.patientapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientapp.models.RegisterRequest
import com.example.patientapp.services.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class RegisterActivity : AppCompatActivity() {

    private var fechaIsoSeleccionada: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etNombre = findViewById<EditText>(R.id.etRegNombre)
        val etApellidos = findViewById<EditText>(R.id.etRegApellidos)
        val etCurp = findViewById<EditText>(R.id.etRegCurp)
        val etCorreo = findViewById<EditText>(R.id.etRegCorreo)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilRegPassword)
        val etPassword = findViewById<TextInputEditText>(R.id.etRegPassword)
        val tilConfirmPassword = findViewById<TextInputLayout>(R.id.tilRegConfirmPassword)
        val etConfirmPassword = findViewById<TextInputEditText>(R.id.etRegConfirmPassword)
        val spSexo = findViewById<Spinner>(R.id.spRegSexo)
        val etFechaNac = findViewById<EditText>(R.id.etRegFechaNac)
        val etTelefono = findViewById<EditText>(R.id.etRegTelefono)
        val etDireccion = findViewById<EditText>(R.id.etRegDireccion)
        val etEmergencia = findViewById<EditText>(R.id.etRegEmergencia)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnBackToLogin = findViewById<Button>(R.id.btnBackToLogin)

        // Spinner de sexo
        val opcionesSexo = listOf("Hombre", "Mujer")
        spSexo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opcionesSexo)

        // Selector de Fecha de Nacimiento (DatePickerDialog)
        etFechaNac.setOnClickListener {
            val cal = Calendar.getInstance()
            val anio = cal.get(Calendar.YEAR) - 20 // Inicia ~20 años atrás para mayor comodidad
            val mes = cal.get(Calendar.MONTH)
            val dia = cal.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val mesReal = month + 1
                // Formato legible para el usuario (DD/MM/AAAA)
                etFechaNac.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, mesReal, year))
                etFechaNac.error = null
                // Formato ISO-8601 para la API de .NET
                fechaIsoSeleccionada = String.format(Locale.US, "%04d-%02d-%02dT00:00:00.000Z", year, mesReal, dayOfMonth)
            }, anio, mes, dia)

            // Evita seleccionar fechas futuras
            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }

        // Botón regresar al Login
        btnBackToLogin.setOnClickListener {
            finish()
        }

        // Botón Registrarme con validaciones
        btnRegister.setOnClickListener {
            // Limpiar errores previos en contraseñas
            tilPassword.error = null
            tilConfirmPassword.error = null

            val nombre = etNombre.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val curp = etCurp.text.toString().trim().uppercase()
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()
            val sexo = spSexo.selectedItem.toString()
            val telefono = etTelefono.text.toString().trim()
            val direccion = etDireccion.text.toString().trim()
            val emergencia = etEmergencia.text.toString().trim()

            // Validaciones campo por campo
            if (nombre.isEmpty()) {
                etNombre.error = "Ingresa tu nombre"
                etNombre.requestFocus()
                return@setOnClickListener
            }

            if (apellidos.isEmpty()) {
                etApellidos.error = "Ingresa tus apellidos"
                etApellidos.requestFocus()
                return@setOnClickListener
            }

            if (curp.isEmpty()) {
                etCurp.error = "Ingresa tu CURP"
                etCurp.requestFocus()
                return@setOnClickListener
            }

            if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                etCorreo.error = "Ingresa un correo válido (ej. nombre@dominio.com)"
                etCorreo.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                tilPassword.error = "Ingresa una contraseña"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (confirmPassword.isEmpty()) {
                tilConfirmPassword.error = "Confirma tu contraseña"
                etConfirmPassword.requestFocus()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                tilConfirmPassword.error = "Las contraseñas no coinciden"
                etConfirmPassword.requestFocus()
                return@setOnClickListener
            }

            if (fechaIsoSeleccionada.isEmpty()) {
                etFechaNac.error = "Selecciona tu fecha de nacimiento"
                Toast.makeText(this, "Selecciona tu fecha de nacimiento", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (telefono.length != 10) {
                etTelefono.error = "El teléfono debe tener exactamente 10 dígitos"
                etTelefono.requestFocus()
                return@setOnClickListener
            }

            if (direccion.isEmpty()) {
                etDireccion.error = "Ingresa tu dirección"
                etDireccion.requestFocus()
                return@setOnClickListener
            }

            if (emergencia.length != 10) {
                etEmergencia.error = "El contacto de emergencia debe tener 10 dígitos"
                etEmergencia.requestFocus()
                return@setOnClickListener
            }

            val request = RegisterRequest(
                nombre = nombre,
                apellidos = apellidos,
                curp = curp,
                correo = correo,
                password = password,
                sexo = sexo,
                fechaNacimiento = fechaIsoSeleccionada,
                telefono = telefono,
                direccion = direccion,
                contactoEmergencia = emergencia
            )

            btnRegister.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.register(request)
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "¡Registro exitoso! Ahora inicia sesión.", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        val errorMsg = response.errorBody()?.string() ?: "Error al registrar"
                        Toast.makeText(this@RegisterActivity, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@RegisterActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    btnRegister.isEnabled = true
                }
            }
        }
    }
}