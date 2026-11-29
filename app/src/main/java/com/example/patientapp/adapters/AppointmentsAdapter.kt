package com.example.patientapp.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.R
import com.example.patientapp.models.Appointment

class AppointmentsAdapter(
    private var citas: List<Appointment>,
    private var esHistorial: Boolean,
    private val onReprogramar: (Appointment) -> Unit,
    private val onCancelar: (Appointment) -> Unit
) : RecyclerView.Adapter<AppointmentsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvStatus: TextView = view.findViewById(R.id.tvAppStatus)
        val tvFolio: TextView = view.findViewById(R.id.tvAppFolio)
        val tvDateTime: TextView = view.findViewById(R.id.tvAppDateTime)
        val tvClinic: TextView = view.findViewById(R.id.tvAppClinic)
        val tvSpecialty: TextView = view.findViewById(R.id.tvAppSpecialty)
        val tvCancelReason: TextView = view.findViewById(R.id.tvAppCancelReason)
        val llActions: LinearLayout = view.findViewById(R.id.llAppActions)
        val btnReschedule: Button = view.findViewById(R.id.btnAppReschedule)
        val btnCancel: Button = view.findViewById(R.id.btnAppCancel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_appointment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val cita = citas[position]
        holder.tvStatus.text = cita.status
        holder.tvFolio.text = cita.folio
        holder.tvDateTime.text = "${cita.date} • ${cita.time}"
        holder.tvClinic.text = cita.clinicName
        holder.tvSpecialty.text = cita.specialty

        when (cita.status) {
            "CANCELADA" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEE2E2"))
                holder.tvStatus.setTextColor(Color.parseColor("#DC2626"))
            }
            "FINALIZADA" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#D1FAE5"))
                holder.tvStatus.setTextColor(Color.parseColor("#059669"))
            }
            else -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEF3C7"))
                holder.tvStatus.setTextColor(Color.parseColor("#D97706"))
            }
        }

        if (cita.cancelReason.isNotBlank()) {
            holder.tvCancelReason.text = "Motivo: ${cita.cancelReason}"
            holder.tvCancelReason.visibility = View.VISIBLE
        } else {
            holder.tvCancelReason.visibility = View.GONE
        }

        holder.llActions.visibility = if (esHistorial) View.GONE else View.VISIBLE
        holder.btnReschedule.setOnClickListener { onReprogramar(cita) }
        holder.btnCancel.setOnClickListener { onCancelar(cita) }
    }

    override fun getItemCount() = citas.size

    fun updateData(nuevasCitas: List<Appointment>, historial: Boolean) {
        citas = nuevasCitas
        esHistorial = historial
        notifyDataSetChanged()
    }
}