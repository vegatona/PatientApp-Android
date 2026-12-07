package com.example.patientapp.adapters

import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.patientapp.R
import com.example.patientapp.models.ClinicaPublica

class ClinicsAdapter(
    private var clinicas: List<ClinicaPublica>,
    private val onVerDetallesClick: (ClinicaPublica) -> Unit,
    private val onAgendarCitaClick: (ClinicaPublica) -> Unit
) : RecyclerView.Adapter<ClinicsAdapter.ClinicViewHolder>() {

    class ClinicViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivLogo: ImageView = view.findViewById(R.id.ivClinicLogo)
        val tvName: TextView = view.findViewById(R.id.tvClinicName)
        val tvDesc: TextView = view.findViewById(R.id.tvClinicDesc)
        val btnDetalles: Button = view.findViewById(R.id.btnVerDetalles)
        val btnAgendar: Button = view.findViewById(R.id.btnAgendarCitaItem)
        val tvSpecialties: TextView = view.findViewById(R.id.tvClinicSpecialties)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClinicViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_clinic, parent, false)
        return ClinicViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClinicViewHolder, position: Int) {
        val clinica = clinicas[position]
        holder.tvName.text = clinica.nombre
        holder.tvDesc.text = clinica.descripcion

        // Decodificar logo Base64 de forma segura
        val bitmap = decodeBase64Image(clinica.logo)
        if (bitmap != null) {
            holder.ivLogo.setImageBitmap(bitmap)
            holder.ivLogo.scaleType = ImageView.ScaleType.CENTER_CROP
        } else {
            holder.ivLogo.setImageResource(android.R.drawable.ic_menu_gallery)
            holder.ivLogo.scaleType = ImageView.ScaleType.CENTER_INSIDE
        }

        holder.btnDetalles.setOnClickListener {
            onVerDetallesClick(clinica)
        }

        val activas = clinica.especialidades
            .filter { it.estado.equals("Activa", ignoreCase = true) }
            .map { it.nombre }

        val tieneEspecialistas = clinica.totalEspecialistas > 0

        if (!tieneEspecialistas) {
            holder.btnAgendar.isEnabled = false
            holder.btnAgendar.text = "Sin especialistas activos"
            holder.btnAgendar.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
            holder.btnAgendar.setOnClickListener(null)

            holder.tvSpecialties.text = "No hay especialistas activos todavía asignados"
            holder.tvSpecialties.setTextColor(Color.parseColor("#B91C1C"))
            holder.tvSpecialties.visibility = View.VISIBLE
        } else {
            holder.btnAgendar.isEnabled = true
            holder.btnAgendar.text = "Agendar Cita"
            holder.btnAgendar.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#10B981"))
            holder.btnAgendar.setOnClickListener {
                onAgendarCitaClick(clinica)
            }

            if (activas.isNotEmpty()) {
                holder.tvSpecialties.text = activas.joinToString(" • ")
                holder.tvSpecialties.setTextColor(Color.parseColor("#2563EB"))
                holder.tvSpecialties.visibility = View.VISIBLE
            } else {
                holder.tvSpecialties.visibility = View.GONE
            }
        }
    }

    override fun getItemCount() = clinicas.size

    fun updateList(nuevaLista: List<ClinicaPublica>) {
        clinicas = nuevaLista
        notifyDataSetChanged()
    }

    companion object {
        fun decodeBase64Image(base64Str: String?): android.graphics.Bitmap? {
            if (base64Str.isNullOrBlank() || base64Str == "string") return null
            return try {
                val pureBase64 = if (base64Str.contains(",")) {
                    base64Str.substringAfter(",")
                } else {
                    base64Str
                }
                val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }
}