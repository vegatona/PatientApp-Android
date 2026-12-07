package com.example.patientapp.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.R
import com.example.patientapp.models.Appointment

class AppointmentsAdapter(
    private var citas: List<Appointment>
) : RecyclerView.Adapter<AppointmentsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvStatus: TextView = view.findViewById(R.id.tvAppStatus)
        val tvFolio: TextView = view.findViewById(R.id.tvAppFolio)
        val tvDateTime: TextView = view.findViewById(R.id.tvAppDateTime)
        val tvClinic: TextView = view.findViewById(R.id.tvAppClinic)
        val tvSpecialty: TextView = view.findViewById(R.id.tvAppSpecialty)
        val tvStatusNote: TextView = view.findViewById(R.id.tvAppStatusNote)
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
        holder.tvSpecialty.text = "Motivo: ${cita.specialty}"

        when (cita.status.uppercase().trim()) {
            "AGENDADA", "ACEPTADA", "APROBADA", "CONFIRMADA" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#D1FAE5"))
                holder.tvStatus.setTextColor(Color.parseColor("#059669"))
                holder.tvStatusNote.text = "✓ Cita agendada y a la espera de su cita en la clinica."
                holder.tvStatusNote.setBackgroundColor(Color.parseColor("#ECFDF5"))
                holder.tvStatusNote.setTextColor(Color.parseColor("#065F46"))
                holder.tvStatusNote.visibility = View.VISIBLE
            }
            "CANCELADA", "RECHAZADA" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEE2E2"))
                holder.tvStatus.setTextColor(Color.parseColor("#DC2626"))
                val motivo = if (cita.cancelReason.isNotBlank()) "Motivo: ${cita.cancelReason}" else "Cancelada por la clínica."
                holder.tvStatusNote.text = motivo
                holder.tvStatusNote.setBackgroundColor(Color.parseColor("#FEF2F2"))
                holder.tvStatusNote.setTextColor(Color.parseColor("#991B1B"))
                holder.tvStatusNote.visibility = View.VISIBLE
            }
            "FINALIZADA", "COMPLETADA" -> {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#E5E7EB"))
                holder.tvStatus.setTextColor(Color.parseColor("#374151"))
                holder.tvStatusNote.visibility = View.GONE
            }
            else -> { // PENDIENTE / SOLICITADA
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FEF3C7"))
                holder.tvStatus.setTextColor(Color.parseColor("#D97706"))
                holder.tvStatusNote.text = "⏳ En espera de confirmación del doctor."
                holder.tvStatusNote.setBackgroundColor(Color.parseColor("#FFFBEB"))
                holder.tvStatusNote.setTextColor(Color.parseColor("#92400E"))
                holder.tvStatusNote.visibility = View.VISIBLE
            }
        }
    }

    override fun getItemCount() = citas.size

    fun updateData(nuevasCitas: List<Appointment>) {
        citas = nuevasCitas
        notifyDataSetChanged()
    }
}