package com.example.patientapp.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.ClinicDetailsActivity
import com.example.patientapp.R
import com.example.patientapp.ScheduleAppointmentActivity
import com.example.patientapp.adapters.ClinicsAdapter
import com.example.patientapp.models.ClinicaPublica
import com.example.patientapp.services.RetrofitClient
import kotlinx.coroutines.launch

class ExploreFragment : Fragment() {

    private var todasLasClinicas: List<ClinicaPublica> = emptyList()
    private var opcionesEspecialidades: List<String> = listOf("Todas las especialidades")
    private lateinit var adapter: ClinicsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_explore, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etBuscar = view.findViewById<EditText>(R.id.etBuscarClinica)
        val spEspecialidad = view.findViewById<Spinner>(R.id.spFiltroEspecialidad)
        val pbLoading = view.findViewById<ProgressBar>(R.id.pbLoadingClinics)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyClinics)
        val rvClinics = view.findViewById<RecyclerView>(R.id.rvClinics)

        adapter = ClinicsAdapter(
            clinicas = emptyList(),
            onVerDetallesClick = { clinicaSeleccionada ->
                val intent = Intent(requireContext(), ClinicDetailsActivity::class.java)
                intent.putExtra("CLINICA", clinicaSeleccionada)
                startActivity(intent)
            },
            onAgendarCitaClick = { clinicaSeleccionada ->
                val intent = Intent(requireContext(), ScheduleAppointmentActivity::class.java)
                intent.putExtra("CLINICA", clinicaSeleccionada)
                startActivity(intent)
            }
        )

        rvClinics.layoutManager = LinearLayoutManager(requireContext())
        rvClinics.adapter = adapter

        // Función que combina ambos filtros (texto + especialidad)
        fun aplicarFiltros() {
            val query = etBuscar.text.toString().trim().lowercase()
            val posicionEsp = spEspecialidad.selectedItemPosition
            val espSeleccionada = if (posicionEsp > 0 && posicionEsp < opcionesEspecialidades.size) {
                opcionesEspecialidades[posicionEsp]
            } else {
                null
            }

            val filtradas = todasLasClinicas.filter { clinica ->
                val coincideTexto = clinica.nombre.lowercase().contains(query) ||
                        clinica.descripcion.lowercase().contains(query)

                val coincideEsp = espSeleccionada == null || clinica.especialidades.any { esp ->
                    esp.estado.equals("Activa", ignoreCase = true) &&
                            esp.nombre.equals(espSeleccionada, ignoreCase = true)
                }

                coincideTexto && coincideEsp
            }

            adapter.updateList(filtradas)

            val estaVacia = filtradas.isEmpty() && pbLoading.visibility != View.VISIBLE
            tvEmpty.visibility = if (estaVacia) View.VISIBLE else View.GONE
            rvClinics.visibility = if (estaVacia) View.GONE else View.VISIBLE
        }

        // Estado inicial del Spinner
        spEspecialidad.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            opcionesEspecialidades
        )

        spEspecialidad.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                aplicarFiltros()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                aplicarFiltros()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Cargar clínicas desde la API
        pbLoading.visibility = View.VISIBLE
        tvEmpty.visibility = View.GONE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getClinicasPublicas()
                if (response.isSuccessful && response.body() != null) {
                    todasLasClinicas = response.body()!!

                    // Extraer especialidades activas únicas de todas las clínicas
                    val unicas = todasLasClinicas
                        .flatMap { it.especialidades }
                        .filter { it.estado.equals("Activa", ignoreCase = true) }
                        .map { it.nombre }
                        .distinct()
                        .sorted()

                    opcionesEspecialidades = listOf("Todas las especialidades") + unicas
                    spEspecialidad.adapter = ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        opcionesEspecialidades
                    )
                } else {
                    Toast.makeText(requireContext(), "Error al cargar clínicas", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                pbLoading.visibility = View.GONE
                aplicarFiltros()
            }
        }
    }
}