package com.example.patientapp.fragments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.R
import com.example.patientapp.adapters.AppointmentsAdapter
import com.example.patientapp.models.Appointment
import com.example.patientapp.services.AppointmentStore

class MyAppointmentsFragment : Fragment() {

    private var viendoHistorial = false
    private var citaSeleccionada: Appointment? = null
    private lateinit var adapter: AppointmentsAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_my_appointments, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnProximas = view.findViewById<Button>(R.id.btnTabProximas)
        val btnHistorial = view.findViewById<Button>(R.id.btnTabHistorial)
        tvEmpty = view.findViewById(R.id.tvEmptyAppointments)
        val rv = view.findViewById<RecyclerView>(R.id.rvAppointments)

        // Modal de cancelación
        val flCancelModal = view.findViewById<FrameLayout>(R.id.flCancelModal)
        val tvCancelInfo = view.findViewById<TextView>(R.id.tvModalCancelInfo)
        val etReason = view.findViewById<EditText>(R.id.etModalCancelReason)
        val tvError = view.findViewById<TextView>(R.id.tvModalCancelError)
        val btnCancelVolver = view.findViewById<Button>(R.id.btnModalVolver)
        val btnCancelConfirmar = view.findViewById<Button>(R.id.btnModalConfirmar)

        // Modal de reprogramación
        val flRescheduleModal = view.findViewById<FrameLayout>(R.id.flRescheduleModal)
        val tvRescheduleInfo = view.findViewById<TextView>(R.id.tvModalRescheduleInfo)
        val spDia = view.findViewById<Spinner>(R.id.spModalDia)
        val spHora = view.findViewById<Spinner>(R.id.spModalHora)
        val btnRescheduleVolver = view.findViewById<Button>(R.id.btnRescheduleVolver)
        val btnRescheduleGuardar = view.findViewById<Button>(R.id.btnRescheduleGuardar)

        // Configurar Spinners del modal de reprogramación
        val dias = AppointmentStore.diasDisponibles
        spDia.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, dias)

        fun cargarHorasModal(dia: String) {
            val horas = AppointmentStore.getHorasPorDia(dia)
            spHora.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, horas)
            spHora.setSelection(0)
            spHora.isEnabled = (dia != dias[0])
        }

        spDia.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                cargarHorasModal(dias[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        adapter = AppointmentsAdapter(
            citas = AppointmentStore.proximas,
            esHistorial = false,
            onReprogramar = { cita ->
                citaSeleccionada = cita
                tvRescheduleInfo.text = "${cita.clinicName} • ${cita.specialty} (${cita.folio})\nActual: ${cita.date} • ${cita.time}"
                spDia.setSelection(0)
                cargarHorasModal(dias[0])
                flRescheduleModal.visibility = View.VISIBLE
            },
            onCancelar = { cita ->
                citaSeleccionada = cita
                tvCancelInfo.text = "¿Estás seguro de cancelar tu cita del ${cita.date} (${cita.time})?\nExplica brevemente el motivo:"
                etReason.setText("")
                tvError.visibility = View.VISIBLE
                btnCancelConfirmar.isEnabled = false
                btnCancelConfirmar.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1D5DB"))
                btnCancelConfirmar.setTextColor(Color.parseColor("#6B7280"))
                flCancelModal.visibility = View.VISIBLE
            }
        )

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        refrescarLista()

        // Pestañas Próximas / Historial
        btnProximas.setOnClickListener {
            viendoHistorial = false
            btnProximas.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2563EB"))
            btnProximas.setTextColor(Color.WHITE)
            btnHistorial.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            btnHistorial.setTextColor(Color.parseColor("#6B7280"))
            refrescarLista()
        }

        btnHistorial.setOnClickListener {
            viendoHistorial = true
            btnHistorial.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2563EB"))
            btnHistorial.setTextColor(Color.WHITE)
            btnProximas.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            btnProximas.setTextColor(Color.parseColor("#6B7280"))
            refrescarLista()
        }

        // Eventos del modal de reprogramación
        btnRescheduleVolver.setOnClickListener {
            flRescheduleModal.visibility = View.GONE
            citaSeleccionada = null
        }

        btnRescheduleGuardar.setOnClickListener {
            if (spDia.selectedItemPosition == 0) {
                Toast.makeText(requireContext(), "Selecciona un nuevo día", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (spHora.selectedItemPosition == 0) {
                Toast.makeText(requireContext(), "Selecciona una nueva hora", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val cita = citaSeleccionada ?: return@setOnClickListener
            cita.date = spDia.selectedItem.toString()
            cita.time = spHora.selectedItem.toString()

            flRescheduleModal.visibility = View.GONE
            citaSeleccionada = null
            refrescarLista()
            Toast.makeText(requireContext(), "Cita reprogramada correctamente", Toast.LENGTH_SHORT).show()
        }

        // Eventos del modal de cancelación
        etReason.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val tieneTexto = !s.isNullOrBlank()
                tvError.visibility = if (tieneTexto) View.GONE else View.VISIBLE
                btnCancelConfirmar.isEnabled = tieneTexto
                if (tieneTexto) {
                    btnCancelConfirmar.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DC2626"))
                    btnCancelConfirmar.setTextColor(Color.WHITE)
                } else {
                    btnCancelConfirmar.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D1D5DB"))
                    btnCancelConfirmar.setTextColor(Color.parseColor("#6B7280"))
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnCancelVolver.setOnClickListener {
            flCancelModal.visibility = View.GONE
            citaSeleccionada = null
        }

        btnCancelConfirmar.setOnClickListener {
            val cita = citaSeleccionada ?: return@setOnClickListener
            cita.status = "CANCELADA"
            cita.cancelReason = etReason.text.toString().trim()
            AppointmentStore.proximas.remove(cita)
            AppointmentStore.historial.add(0, cita)
            flCancelModal.visibility = View.GONE
            citaSeleccionada = null
            refrescarLista()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            refrescarLista()
        }
    }

    private fun refrescarLista() {
        val lista = if (viendoHistorial) AppointmentStore.historial else AppointmentStore.proximas
        adapter.updateData(lista, viendoHistorial)
        tvEmpty.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
    }
}