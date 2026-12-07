package com.example.patientapp.fragments

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.patientapp.MainActivity
import com.example.patientapp.R
import com.example.patientapp.models.ActualizarPerfilRequest
import com.example.patientapp.services.RetrofitClient
import com.example.patientapp.services.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.URL
import android.content.Context
import androidx.work.WorkManager

class ProfileFragment : Fragment() {

    private var enModoEdicion = false

    private var origNombre = ""
    private var origApellidos = ""
    private var origCurp = ""
    private var origSexo = ""
    private var origFechaNacIso = "2000-01-01T00:00:00Z"
    private var origTelefono = ""
    private var origDireccion = ""
    private var origEmergencia = ""
    private var origFotoUrl: String? = null
    private var fotoEditadaUrl: String? = null

    private var origAlergias = "Ninguna"
    private var origAntHeredo = "Negados"
    private var origAntPatologicos = "Negados"
    private var origAntNoPatologicos = "Negados"

    private lateinit var layoutLoading: View
    private lateinit var svContent: View

    private lateinit var ivAvatar: ImageView
    private lateinit var tvCambiarFoto: TextView
    private lateinit var tvNombreCompleto: TextView
    private lateinit var tvCorreo: TextView
    private lateinit var etNombre: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etCurp: EditText
    private lateinit var etSexo: EditText
    private lateinit var etFechaNac: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etDireccion: EditText
    private lateinit var etEmergencia: EditText

    private lateinit var etAlergias: EditText
    private lateinit var etAntHeredo: EditText
    private lateinit var etAntPatologicos: EditText
    private lateinit var etAntNoPatologicos: EditText

    private lateinit var btnEdit: ImageButton
    private lateinit var btnCancelEdit: ImageButton
    private lateinit var btnGuardar: Button
    private lateinit var btnCerrarSesion: Button

    // Selector de imagen desde la galería del celular
    private val seleccionarFotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            procesarFotoSeleccionada(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        layoutLoading = view.findViewById(R.id.layoutLoadingProfile)
        svContent = view.findViewById(R.id.svProfileContent)

        btnEdit = view.findViewById(R.id.btnEditProfile)
        btnCancelEdit = view.findViewById(R.id.btnCancelEdit)
        ivAvatar = view.findViewById(R.id.ivProfAvatar)
        tvCambiarFoto = view.findViewById(R.id.tvCambiarFoto)
        tvNombreCompleto = view.findViewById(R.id.tvProfNombreCompleto)
        tvCorreo = view.findViewById(R.id.tvProfCorreo)

        etNombre = view.findViewById(R.id.etProfNombre)
        etApellidos = view.findViewById(R.id.etProfApellidos)
        etCurp = view.findViewById(R.id.etProfCurp)
        etSexo = view.findViewById(R.id.etProfSexo)
        etFechaNac = view.findViewById(R.id.etProfFechaNac)
        etTelefono = view.findViewById(R.id.etProfTelefono)
        etDireccion = view.findViewById(R.id.etProfDireccion)
        etEmergencia = view.findViewById(R.id.etProfEmergencia)

        etAlergias = view.findViewById(R.id.etProfAlergias)
        etAntHeredo = view.findViewById(R.id.etProfAntHeredo)
        etAntPatologicos = view.findViewById(R.id.etProfAntPatologicos)
        etAntNoPatologicos = view.findViewById(R.id.etProfAntNoPatologicos)

        btnGuardar = view.findViewById(R.id.btnGuardarPerfil)
        btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion)

        tvCorreo.text = SessionManager.getCorreo(requireContext())
        setModoEdicion(false)
        cargarPerfilDesdeApi()

        // Tocar la foto o el texto en modo edición abre la galería
        val abrirGaleria = View.OnClickListener {
            if (enModoEdicion) {
                seleccionarFotoLauncher.launch("image/*")
            }
        }
        ivAvatar.setOnClickListener(abrirGaleria)
        tvCambiarFoto.setOnClickListener(abrirGaleria)

        btnEdit.setOnClickListener {
            fotoEditadaUrl = origFotoUrl
            setModoEdicion(true)
        }

        btnCancelEdit.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cancelar Edición")
                .setMessage("Los datos no se guardarán. ¿Estás seguro de que deseas salir de la edición?")
                .setPositiveButton("Sí") { _, _ ->
                    fotoEditadaUrl = origFotoUrl
                    mostrarValoresOriginales()
                    setModoEdicion(false)
                }
                .setNegativeButton("No", null)
                .show()
        }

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
                    actualizarPerfilEnApi(nombre, apellidos, telefono, direccion, emergencia)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        btnCerrarSesion.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí, salir") { _, _ ->
                    // Cancelar WorkManager y limpiar estados de citas del usuario anterior
                    WorkManager.getInstance(requireContext()).cancelUniqueWork("check_appointments_work")
                    requireContext().getSharedPreferences("estados_citas_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .clear()
                        .apply()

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

    private fun cargarPerfilDesdeApi() {
        layoutLoading.visibility = View.VISIBLE
        svContent.visibility = View.GONE
        btnEdit.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getMiPerfil()
                if (response.isSuccessful && response.body() != null) {
                    val perfil = response.body()!!
                    origNombre = perfil.nombre
                    origApellidos = perfil.apellidos
                    origCurp = perfil.curp ?: ""
                    origSexo = perfil.sexo ?: ""
                    origFechaNacIso = perfil.fechaNacimiento ?: "2000-01-01T00:00:00Z"
                    origTelefono = perfil.telefono ?: ""
                    origDireccion = perfil.direccion ?: ""
                    origEmergencia = perfil.contactoEmergencia ?: ""
                    origFotoUrl = perfil.fotoUrl
                    fotoEditadaUrl = perfil.fotoUrl

                    origAlergias = perfil.alergias.orEmpty().ifBlank { "Ninguna" }
                    origAntHeredo = perfil.antecedentesHeredoFamiliares.orEmpty().ifBlank { "Negados" }
                    origAntPatologicos = perfil.antecedentesPatologicos.orEmpty().ifBlank { "Negados" }
                    origAntNoPatologicos = perfil.antecedentesNoPatologicos.orEmpty().ifBlank { "Negados" }

                    mostrarValoresOriginales()
                } else if (response.code() == 401) {
                    Toast.makeText(requireContext(), "Sesión expirada. Vuelve a iniciar sesión.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(requireContext(), "Error al cargar perfil (${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                layoutLoading.visibility = View.GONE
                svContent.visibility = View.VISIBLE
                btnEdit.isEnabled = true
            }
        }
    }

    private fun actualizarPerfilEnApi(
        nombre: String,
        apellidos: String,
        telefono: String,
        direccion: String,
        emergencia: String
    ) {
        btnGuardar.isEnabled = false

        val request = ActualizarPerfilRequest(
            nombre = nombre,
            apellidos = apellidos,
            sexo = origSexo,
            fechaNacimiento = origFechaNacIso,
            telefono = telefono,
            direccion = direccion,
            contactoEmergencia = emergencia,
            fotoUrl = fotoEditadaUrl
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.actualizarMiPerfil(request)
                if (response.isSuccessful) {
                    origNombre = nombre
                    origApellidos = apellidos
                    origTelefono = telefono
                    origDireccion = direccion
                    origEmergencia = emergencia
                    origFotoUrl = fotoEditadaUrl

                    mostrarValoresOriginales()
                    setModoEdicion(false)
                    Toast.makeText(requireContext(), "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Error ${response.code()}"
                    Toast.makeText(requireContext(), "No se pudo actualizar: $errorMsg", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                btnGuardar.isEnabled = true
            }
        }
    }

    private fun mostrarValoresOriginales() {
        etNombre.setText(origNombre)
        etApellidos.setText(origApellidos)
        etCurp.setText(origCurp)
        etSexo.setText(origSexo)
        etFechaNac.setText(formatearFechaVisual(origFechaNacIso))
        etTelefono.setText(origTelefono)
        etDireccion.setText(origDireccion)
        etEmergencia.setText(origEmergencia)
        tvNombreCompleto.text = "$origNombre $origApellidos".trim()

        etAlergias.setText(origAlergias)
        etAntHeredo.setText(origAntHeredo)
        etAntPatologicos.setText(origAntPatologicos)
        etAntNoPatologicos.setText(origAntNoPatologicos)

        cargarFotoEnAvatar(origFotoUrl)
    }

    private fun procesarFotoSeleccionada(uri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(uri)
                val original = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (original != null) {
                    // Redimensionar a 300x300 máx. para que el JSON no sea pesado
                    val scaled = Bitmap.createScaledBitmap(original, 300, 300, true)
                    val baos = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 75, baos)
                    val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                    fotoEditadaUrl = "data:image/jpeg;base64,$base64"

                    withContext(Dispatchers.Main) {
                        ivAvatar.setImageBitmap(scaled)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun cargarFotoEnAvatar(fotoUrl: String?) {
        if (fotoUrl.isNullOrBlank() || fotoUrl == "string") {
            ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            return
        }

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val bitmap: Bitmap? = try {
                when {
                    fotoUrl.startsWith("data:image") -> {
                        val base64Part = fotoUrl.substringAfter("base64,")
                        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    }
                    fotoUrl.startsWith("http") -> {
                        URL(fotoUrl).openStream().use { BitmapFactory.decodeStream(it) }
                    }
                    else -> null
                }
            } catch (e: Exception) {
                null
            }

            withContext(Dispatchers.Main) {
                if (bitmap != null) {
                    ivAvatar.setImageBitmap(bitmap)
                } else {
                    ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
                }
            }
        }
    }

    private fun formatearFechaVisual(iso: String): String {
        val soloFecha = iso.substringBefore("T")
        val partes = soloFecha.split("-")
        return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else soloFecha
    }

    private fun setModoEdicion(activo: Boolean) {
        enModoEdicion = activo
        val camposEditables = listOf(etNombre, etApellidos, etTelefono, etDireccion, etEmergencia)
        val bgColor = if (activo) Color.WHITE else Color.parseColor("#E5E7EB")
        for (campo in camposEditables) {
            campo.isEnabled = activo
            campo.setBackgroundColor(bgColor)
            campo.error = null
        }
        tvCambiarFoto.visibility = if (activo) View.VISIBLE else View.GONE
        btnEdit.visibility = if (activo) View.GONE else View.VISIBLE
        btnCancelEdit.visibility = if (activo) View.VISIBLE else View.GONE
        btnGuardar.visibility = if (activo) View.VISIBLE else View.GONE
        btnCerrarSesion.visibility = if (activo) View.GONE else View.VISIBLE
    }
}