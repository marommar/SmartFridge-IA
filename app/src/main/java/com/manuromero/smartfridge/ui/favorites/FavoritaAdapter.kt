package com.manuromero.smartfridge.ui.favorites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.manuromero.smartfridge.databinding.ItemRecetaBinding
import com.manuromero.smartfridge.domain.model.RecetaFavorita

/**
 * Adapter para la lista de recetas favoritas.
 * Reutiliza el layout item_receta.xml.
 */
class FavoritaAdapter(
    private val onDeleteClick: (RecetaFavorita) -> Unit
) : ListAdapter<RecetaFavorita, FavoritaAdapter.FavoritaViewHolder>(FavoritaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritaViewHolder {
        val binding = ItemRecetaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FavoritaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoritaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class FavoritaViewHolder(
        private val binding: ItemRecetaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(favorita: RecetaFavorita) {
            binding.recipeTitleText.text = favorita.titulo
            binding.caloriesText.text = "${favorita.calorias?.toInt() ?: "—"} kcal"
            binding.timeText.text = ""
            binding.dietText.text = "❤️ Favorita"

            binding.root.setOnLongClickListener {
                onDeleteClick(favorita)
                true
            }
        }
    }

    private class FavoritaDiffCallback : DiffUtil.ItemCallback<RecetaFavorita>() {
        override fun areItemsTheSame(oldItem: RecetaFavorita, newItem: RecetaFavorita) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: RecetaFavorita, newItem: RecetaFavorita) =
            oldItem == newItem
    }
}
