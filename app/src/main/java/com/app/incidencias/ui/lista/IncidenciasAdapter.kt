package com.app.incidencias.ui.lista

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.app.incidencias.data.model.Incidencia
import com.app.incidencias.databinding.ItemIncidenciaBinding

class IncidenciasAdapter(
    private val alPulsar: (Incidencia) -> Unit,
    private val alMantener: (Incidencia) -> Unit
) : ListAdapter<Incidencia, IncidenciasAdapter.ViewHolder>(Diff) {

    inner class ViewHolder(private val b: ItemIncidenciaBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Incidencia) {
            b.tvCodigo.text = item.codigo
            b.tvTitulo.text = item.titulo
            b.tvDetalle.text = "${item.categoria} · Prioridad ${item.prioridad}"
            b.tvEstado.text = item.estado
            b.tvReportado.text = item.reportadoPor
            b.root.setOnClickListener { alPulsar(item) }
            b.root.setOnLongClickListener { alMantener(item); true }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemIncidenciaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<Incidencia>() {
        override fun areItemsTheSame(a: Incidencia, b: Incidencia) = a.id == b.id
        override fun areContentsTheSame(a: Incidencia, b: Incidencia) = a == b
    }
}
