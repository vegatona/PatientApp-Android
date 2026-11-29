package com.example.patientapp.fragments

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.patientapp.MainActivity
import com.example.patientapp.R
import com.example.patientapp.services.SessionManager

class ProfileFragment : Fragment() {

    // Respaldo de valores originales para restaurar si cancela la edición
    private var origNombre = "Jesús"
    private var origApellidos = "Vega Tona"
    private var origTelefono = "6444101036"
    private var origDireccion = "Ciudad Obregón, Sonora"
    private var origEmergencia = "6441023256"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnEdit = view.findViewById<ImageButton>(R.id.btnEditProfile)
        val btnCancelEdit = view.findViewById<ImageButton>(R.id.btnCancelEdit)
        val tvNombreCompleto = view.findViewById<TextView>(R.id.tvProfNombreCompleto)
        val tvCorreo = view.findViewById<TextView>(R.id.tvProfCorreo)

        val etNombre = view.findViewById<EditText>(R.id.etProfNombre)
        val etApellidos = view.findViewById<EditText>(R.id.etProfApellidos)
        val etCurp = view.findViewById<EditText>(R.id.etProfCurp)
        val etSexo = view.findViewById<EditText>(R.id.etProfSexo)
        val etFechaNac = view.findViewById<EditText>(R.id.etProfFechaNac)
        val etTelefono = view.findViewById<EditText>(R.id.etProfTelefono)
        val etDireccion = view.findViewById<EditText>(R.id.etProfDireccion)
        val etEmergencia = view.findViewById<EditText>(R.id.etProfEmergencia)

        val btnGuardar = view.findViewById<Button>(R.id.btnGuardarPerfil)
        val btnCerrarSesion = view.findViewById<Button>(R.id.btnCerrarSesion)

        val camposEditables = listOf(etNombre, etApellidos, etTelefono, etDireccion, etEmergencia)

        fun cargarValoresOriginales() {
            etNombre.setText(origNombre)
            etApellidos.setText(origApellidos)
            etCurp.setText("ROTH020414MQRJMLA1")
            etSexo.setText("Hombre")
            etFechaNac.setText("14/04/2002")
            etTelefono.setText(origTelefono)
            etDireccion.setText(origDireccion)
            etEmergencia.setText(origEmergencia)
            tvNombreCompleto.text = "$origNombre $origApellidos"
            tvCorreo.text = SessionManager.getCorreo(requireContext())
        }

        fun setModoEdicion(activo: Boolean) {
            val bgColor = if (activo) Color.WHITE else Color.parseColor("#E5E7EB")
            for (campo in camposEditables) {
                campo.isEnabled = activo
                campo.setBackgroundColor(bgColor)
                campo.error = null
            }
            btnEdit.visibility = if (activo) View.GONE else View.VISIBLE
            btnCancelEdit.visibility = if (activo) View.VISIBLE else View.GONE
            btnGuardar.visibility = if (activo) View.VISIBLE else View.GONE
            btnCerrarSesion.visibility = if (activo) View.GONE else View.VISIBLE
        }

        // Estado inicial estático
        cargarValoresOriginales()
        setModoEdicion(false)

        // Activar modo edición
        btnEdit.setOnClickListener {
            setModoEdicion(true)
        }

        // Botón "X" Cancelar edición con alerta
        btnCancelEdit.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cancelar Edición")
                .setMessage("Los datos no se guardarán. ¿Estás seguro de que deseas salir de la edición?")
                .setPositiveButton("Sí") { _, _ ->
                    cargarValoresOriginales()
                    setModoEdicion(false)
                }
                .setNegativeButton("No", null)
                .show()
        }

        // Botón Guardar Datos con validación y alerta de confirmación
        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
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
            if (telefono.length != 10) {
                etTelefono.error = "Debe tener exactamente 10 dígitos"
                etTelefono.requestFocus()
                return@setOnClickListener
            }
            if (direccion.isEmpty()) {
                etDireccion.error = "Ingresa tu dirección"
                etDireccion.requestFocus()
                return@setOnClickListener
            }
            if (emergencia.length != 10) {
                etEmergencia.error = "Debe tener exactamente 10 dígitos"
                etEmergencia.requestFocus()
                return@setOnClickListener
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Guardar Datos")
                .setMessage("¿Estás seguro de que deseas guardar los cambios en tu perfil?")
                .setPositiveButton("Confirmar") { _, _ ->
                    origNombre = nombre
                    origApellidos = apellidos
                    origTelefono = telefono
                    origDireccion = direccion
                    origEmergencia = emergencia

                    tvNombreCompleto.text = "$origNombre $origApellidos"
                    setModoEdicion(false)
                    Toast.makeText(requireContext(), "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // Cerrar Sesión (limpia SharedPreferences y regresa al Login)
        btnCerrarSesion.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí, salir") { _, _ ->
                    SessionManager.clearSession(requireContext())
                    val intent = Intent(requireContext(), MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}