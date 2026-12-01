package com.example.patientapp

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
import com.example.patientapp.models.EnviarCodigoRequest
import com.example.patientapp.models.RegisterRequest
import com.example.patientapp.models.ValidarCodigoRequest
import com.example.patientapp.services.RetrofitClient
import kotlinx.coroutines.launch

class VerifyCodeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_code)

        val nombre = intent.getStringExtra("nombre") ?: ""
        val apellidos = intent.getStringExtra("apellidos") ?: ""
        val curp = intent.getStringExtra("curp") ?: ""
        val correo = intent.getStringExtra("correo") ?: ""
        val password = intent.getStringExtra("password") ?: ""
        val sexo = intent.getStringExtra("sexo") ?: "Hombre"
        val fechaNacimiento = intent.getStringExtra("fechaNacimiento") ?: ""
        val telefono = intent.getStringExtra("telefono") ?: ""
        val direccion = intent.getStringExtra("direccion") ?: ""
        val contactoEmergencia = intent.getStringExtra("contactoEmergencia") ?: ""

        val btnBack = findViewById<ImageButton>(R.id.btnBackVerify)
        val tvSubtitle = findViewById<TextView>(R.id.tvVerifySubtitle)
        val etCodigo = findViewById<EditText>(R.id.etCodigoVerificacion)
        val pbVerify = findViewById<ProgressBar>(R.id.pbVerify)
        val btnConfirmar = findViewById<Button>(R.id.btnConfirmarCodigo)
        val btnReenviar = findViewById<Button>(R.id.btnReenviarCodigo)

        tvSubtitle.text = "Enviamos un código de verificación a:\n$correo"

        btnBack.setOnClickListener {
            finish()
        }

        // Botón Confirmar: valida el código y luego registra al paciente
        btnConfirmar.setOnClickListener {
            val codigo = etCodigo.text.toString().trim()
            if (codigo.isEmpty()) {
                etCodigo.error = "Ingresa el código que llegó a tu correo"
                etCodigo.requestFocus()
                return@setOnClickListener
            }

            btnConfirmar.isEnabled = false
            btnReenviar.isEnabled = false
            pbVerify.visibility = View.VISIBLE

            lifecycleScope.launch {
                try {
                    // 1. Validar código
                    val validarResponse = RetrofitClient.api.validarCodigo(
                        ValidarCodigoRequest(correo = correo, codigo = codigo)
                    )

                    if (validarResponse.isSuccessful) {
                        // 2. Si el código es correcto, completar el registro
                        val registerRequest = RegisterRequest(
                            nombre = nombre,
                            apellidos = apellidos,
                            curp = curp,
                            correo = correo,
                            password = password,
                            sexo = sexo,
                            fechaNacimiento = fechaNacimiento,
                            telefono = telefono,
                            direccion = direccion,
                            contactoEmergencia = contactoEmergencia
                        )

                        val registerResponse = RetrofitClient.api.register(registerRequest)

                        if (registerResponse.isSuccessful) {
                            Toast.makeText(
                                this@VerifyCodeActivity,
                                "¡Registro exitoso! Ahora inicia sesión.",
                                Toast.LENGTH_LONG
                            ).show()

                            val intent = Intent(this@VerifyCodeActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            val errorMsg = registerResponse.errorBody()?.string() ?: "Error ${registerResponse.code()}"
                            Toast.makeText(
                                this@VerifyCodeActivity,
                                "Código válido, pero falló el registro: $errorMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        val errorMsg = validarResponse.errorBody()?.string() ?: "Código incorrecto o expirado"
                        Toast.makeText(this@VerifyCodeActivity, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@VerifyCodeActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    btnConfirmar.isEnabled = true
                    btnReenviar.isEnabled = true
                    pbVerify.visibility = View.GONE
                }
            }
        }

        // Botón Reenviar código
        btnReenviar.setOnClickListener {
            btnReenviar.isEnabled = false
            pbVerify.visibility = View.VISIBLE

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.enviarCodigo(
                        EnviarCodigoRequest(correo = correo, nombre = nombre)
                    )
                    if (response.isSuccessful) {
                        Toast.makeText(this@VerifyCodeActivity, "Código reenviado a $correo", Toast.LENGTH_SHORT).show()
                    } else {
                        val errorMsg = response.errorBody()?.string() ?: "Error ${response.code()}"
                        Toast.makeText(this@VerifyCodeActivity, "No se pudo reenviar: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@VerifyCodeActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
                } finally {
                    btnReenviar.isEnabled = true
                    pbVerify.visibility = View.GONE
                }
            }
        }
    }
}