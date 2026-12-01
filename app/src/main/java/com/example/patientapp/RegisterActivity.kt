package com.example.patientapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.patientapp.models.EnviarCodigoRequest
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

        val opcionesSexo = listOf("Hombre", "Mujer")
        spSexo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opcionesSexo)

        etFechaNac.setOnClickListener {
            val cal = Calendar.getInstance()
            val anio = cal.get(Calendar.YEAR) - 20
            val mes = cal.get(Calendar.MONTH)
            val dia = cal.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val mesReal = month + 1
                etFechaNac.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, mesReal, year))
                etFechaNac.error = null
                fechaIsoSeleccionada = String.format(Locale.US, "%04d-%02d-%02dT00:00:00.000Z", year, mesReal, dayOfMonth)
            }, anio, mes, dia)

            datePicker.datePicker.maxDate = System.currentTimeMillis()
            datePicker.show()
        }

        btnBackToLogin.setOnClickListener {
            finish()
        }

        btnRegister.setOnClickListener {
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

            btnRegister.isEnabled = false
            btnRegister.text = "Enviando código..."

            lifecycleScope.launch {
                try {
                    val codigoRequest = EnviarCodigoRequest(correo = correo, nombre = nombre)
                    val response = RetrofitClient.api.enviarCodigo(codigoRequest)

                    if (response.isSuccessful) {
                        Toast.makeText(this@RegisterActivity, "Código enviado a $correo", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@RegisterActivity, VerifyCodeActivity::class.java).apply {
                            putExtra("nombre", nombre)
                            putExtra("apellidos", apellidos)
                            putExtra("curp", curp)
                            putExtra("correo", correo)
                            putExtra("password", password)
                            putExtra("sexo", sexo)
                            putExtra("fechaNacimiento", fechaIsoSeleccionada)
                            putExtra("telefono", telefono)
                            putExtra("direccion", direccion)
                            putExtra("contactoEmergencia", emergencia)
                        }
                        startActivity(intent)
                    } else {
                        val errorMsg = response.errorBody()?.string() ?: "Error ${response.code()}"
                        Toast.makeText(this@RegisterActivity, "No se pudo enviar el código: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@RegisterActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    btnRegister.isEnabled = true
                    btnRegister.text = "Enviar código"
                }
            }
        }
    }
}