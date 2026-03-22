package com.manuromero.smartfridge.ui.recipes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.manuromero.smartfridge.databinding.ItemRecetaBinding
import com.manuromero.smartfridge.domain.model.Receta

/**
 * Adapter para la lista de recetas generadas por IA.
 */
class RecetaAdapter(
    private val onItemClick: (Int) -> Unit
) : ListAdapter<Receta, RecetaAdapter.RecetaViewHolder>(RecetaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecetaViewHolder {
        val binding = ItemRecetaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecetaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecetaViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class RecetaViewHolder(
        private val binding: ItemRecetaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(receta: Receta, position: Int) {
            binding.recipeTitleText.text = receta.titulo
            binding.timeText.text = "${receta.tiempoEstimado} min"
            binding.caloriesText.text = "${receta.calorias?.toInt() ?: "—"} kcal"
            binding.dietText.text = receta.tipoDieta.ifEmpty { "—" }

            binding.root.setOnClickListener { onItemClick(position) }
        }
    }

    private class RecetaDiffCallback : DiffUtil.ItemCallback<Receta>() {
        override fun areItemsTheSame(oldItem: Receta, newItem: Receta) =
            oldItem.titulo == newItem.titulo
        override fun areContentsTheSame(oldItem: Receta, newItem: Receta) =
            oldItem == newItem
    }
}
