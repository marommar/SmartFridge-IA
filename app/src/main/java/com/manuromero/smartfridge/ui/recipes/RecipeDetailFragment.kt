package com.manuromero.smartfridge.ui.recipes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.manuromero.smartfridge.R
import com.manuromero.smartfridge.databinding.FragmentRecipeDetailBinding
import com.manuromero.smartfridge.domain.model.Receta
import com.manuromero.smartfridge.ui.auth.AuthViewModel
import com.manuromero.smartfridge.utils.TextToSpeechHelper

import com.manuromero.smartfridge.ui.inventory.InventoryViewModel

/**
 * Fragment de detalle de receta.
 * Muestra ingredientes, pasos, macros, botones de TTS y favorito.
 */
class RecipeDetailFragment : Fragment() {

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!

    private val recipeViewModel: RecipeViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private var ttsHelper: TextToSpeechHelper? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.topAppBar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        val recipeIndex = arguments?.getInt("recipeIndex", 0) ?: 0
        val receta = recipeViewModel.getRecipeAt(recipeIndex)

        if (receta != null) {
            displayRecipe(receta)
            setupButtons(receta)
        }

        ttsHelper = TextToSpeechHelper(requireContext())
        observeViewModel()
    }

    private fun displayRecipe(receta: Receta) {
        binding.recipeTitleText.text = receta.titulo
        binding.timeChip.text = "${receta.tiempoEstimado} min"
        binding.dietChip.text = receta.tipoDieta.ifEmpty { "—" }

        // Macros
        binding.caloriesValue.text = "${receta.calorias?.toInt() ?: "—"}"
        binding.proteinValue.text = "${receta.proteinas?.toInt() ?: "—"}g"
        binding.carbsValue.text = "${receta.carbohidratos?.toInt() ?: "—"}g"
        binding.fatValue.text = "${receta.grasas?.toInt() ?: "—"}g"

        // Ingredientes
        binding.ingredientsText.text = receta.ingredientes.joinToString("\n") { "• $it" }

        // Pasos
        binding.stepsText.text = receta.pasos.mapIndexed { index, step ->
            "${index + 1}. $step"
        }.joinToString("\n\n")
    }

    private fun setupButtons(receta: Receta) {
        // TTS
        binding.ttsButton.setOnClickListener {
            val tts = ttsHelper ?: return@setOnClickListener
            if (tts.isSpeaking()) {
                tts.stop()
                binding.ttsButton.text = getString(R.string.tts_play)
            } else {
                val textToRead = receta.pasos.joinToString(". ")
                tts.speak(textToRead)
                binding.ttsButton.text = getString(R.string.tts_stop)
            }
        }

        // Favorito
        binding.favoriteButton.setOnClickListener {
            val userId = authViewModel.getCurrentUserId() ?: return@setOnClickListener
            recipeViewModel.saveToFavorites(receta, userId)
        }

        // Cocinar (descuento de stock)
        binding.cookButton.setOnClickListener {
            val userId = authViewModel.getCurrentUserId() ?: return@setOnClickListener
            inventoryViewModel.deductIngredientsFromRecipe(receta.ingredientes, userId)
            binding.cookButton.isEnabled = false
            Toast.makeText(requireContext(), getString(R.string.stock_deducted), Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        recipeViewModel.isFavoriteSaved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                binding.favoriteButton.text = getString(R.string.remove_from_favorites)
                binding.favoriteButton.isEnabled = false
                Toast.makeText(requireContext(), "Guardado en favoritos ❤️", Toast.LENGTH_SHORT).show()
                recipeViewModel.resetFavoriteSaved()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        ttsHelper?.shutdown()
        _binding = null
    }
}
