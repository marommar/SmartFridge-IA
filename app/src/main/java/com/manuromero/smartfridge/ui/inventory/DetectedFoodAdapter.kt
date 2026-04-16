package com.manuromero.smartfridge.ui.inventory

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.manuromero.smartfridge.databinding.ItemDetectedFoodBinding
import com.manuromero.smartfridge.domain.model.CategoriaAlimento
import com.manuromero.smartfridge.domain.model.DetectedFood

/**
 * Adapter para la lista de alimentos detectados por la IA.
 * Cada item tiene un checkbox para que el usuario seleccione cuáles añadir.
 */
class DetectedFoodAdapter :
    ListAdapter<DetectedFood, DetectedFoodAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDetectedFoodBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getSelectedItems(): List<DetectedFood> =
        currentList.filter { it.isSelected }

    inner class ViewHolder(
        private val binding: ItemDetectedFoodBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DetectedFood) {
            binding.foodNameText.text = item.nombre
            binding.categoryText.text = try {
                CategoriaAlimento.valueOf(item.categoria.uppercase()).displayName
            } catch (_: Exception) {
                item.categoria
            }
            binding.quantityText.text = "${item.cantidad} ${item.unidad}"
            binding.selectCheckbox.isChecked = item.isSelected

            binding.selectCheckbox.setOnCheckedChangeListener { _, isChecked ->
                item.isSelected = isChecked
            }

            binding.root.setOnClickListener {
                binding.selectCheckbox.toggle()
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<DetectedFood>() {
        override fun areItemsTheSame(a: DetectedFood, b: DetectedFood) =
            a.nombre == b.nombre && a.categoria == b.categoria

        override fun areContentsTheSame(a: DetectedFood, b: DetectedFood) = a == b
    }
}
