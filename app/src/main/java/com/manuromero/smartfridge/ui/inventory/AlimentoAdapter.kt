package com.manuromero.smartfridge.ui.inventory

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.manuromero.smartfridge.R
import com.manuromero.smartfridge.databinding.ItemAlimentoBinding
import com.manuromero.smartfridge.domain.model.Alimento
import com.manuromero.smartfridge.domain.model.CategoriaAlimento

/**
 * Adapter para la lista de alimentos con DiffUtil para rendimiento.
 */
class AlimentoAdapter(
    private val onItemClick: (Alimento) -> Unit
) : ListAdapter<Alimento, AlimentoAdapter.AlimentoViewHolder>(AlimentoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlimentoViewHolder {
        val binding = ItemAlimentoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AlimentoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlimentoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AlimentoViewHolder(
        private val binding: ItemAlimentoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(alimento: Alimento) {
            binding.foodName.text = alimento.nombre
            binding.quantityText.text = "${alimento.cantidad} ${alimento.unidad}"

            val context = binding.root.context
            
            // Fecha de caducidad
            if (!alimento.fechaCaducidad.isNullOrEmpty()) {
                if (alimento.isExpired()) {
                    binding.expiryText.text = "Caducado: ${alimento.fechaCaducidad}"
                    binding.expiryText.setTextColor(ContextCompat.getColor(context, R.color.danger))
                } else {
                    binding.expiryText.text = "Caduca: ${alimento.fechaCaducidad}"
                    binding.expiryText.setTextColor(ContextCompat.getColor(context, R.color.on_surface_secondary))
                }
            } else {
                binding.expiryText.text = ""
            }

            // Category badge con colores semánticos
            val categoria = CategoriaAlimento.fromString(alimento.categoria)
            binding.categoryBadge.text = categoria.displayName

            val (bgColor, textColor) = getCategoryColors(categoria)
            binding.categoryBadge.setBackgroundColor(ContextCompat.getColor(context, bgColor))
            binding.categoryBadge.setTextColor(ContextCompat.getColor(context, textColor))

            binding.root.setOnClickListener { onItemClick(alimento) }
        }

        private fun getCategoryColors(categoria: CategoriaAlimento): Pair<Int, Int> {
            return when (categoria) {
                CategoriaAlimento.LACTEOS -> R.color.category_lacteos to R.color.category_lacteos_text
                CategoriaAlimento.CARNES -> R.color.category_carnes to R.color.category_carnes_text
                CategoriaAlimento.FRUTAS -> R.color.category_frutas to R.color.category_frutas_text
                CategoriaAlimento.VERDURAS -> R.color.category_verduras to R.color.category_verduras_text
                CategoriaAlimento.CEREALES -> R.color.category_cereales to R.color.category_cereales_text
                CategoriaAlimento.BEBIDAS -> R.color.category_bebidas to R.color.category_bebidas_text
                CategoriaAlimento.OTROS -> R.color.category_otros to R.color.category_otros_text
            }
        }
    }

    private class AlimentoDiffCallback : DiffUtil.ItemCallback<Alimento>() {
        override fun areItemsTheSame(oldItem: Alimento, newItem: Alimento) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Alimento, newItem: Alimento) = oldItem == newItem
    }
}
