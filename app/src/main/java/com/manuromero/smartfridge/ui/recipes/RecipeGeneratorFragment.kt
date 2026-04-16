package com.manuromero.smartfridge.ui.recipes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.manuromero.smartfridge.R
import com.manuromero.smartfridge.databinding.FragmentRecipeGeneratorBinding
import com.manuromero.smartfridge.domain.model.TipoDieta
import com.manuromero.smartfridge.ui.auth.AuthViewModel
import com.manuromero.smartfridge.ui.inventory.InventoryViewModel

/**
 * Fragment para generar recetas con IA.
 * Lee ingredientes del inventario y envía a Gemini con filtros.
 */
class RecipeGeneratorFragment : Fragment() {

    private var _binding: FragmentRecipeGeneratorBinding? = null
    private val binding get() = _binding!!

    private val recipeViewModel: RecipeViewModel by activityViewModels()
    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private lateinit var adapter: RecetaAdapter

    private var selectedDiet: TipoDieta? = null
    private var selectedTime: Int? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRecipeGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupDietChips()
        setupTimeChips()
        setupRecyclerView()
        setupGenerateButton()
        observeViewModel()

        // Cargar inventario si no se ha cargado aún
        val userId = authViewModel.getCurrentUserId() ?: return
        inventoryViewModel.loadAlimentos(userId)
    }

    private fun setupDietChips() {
        TipoDieta.entries.forEach { dieta ->
            val chip = Chip(requireContext()).apply {
                text = dieta.displayName
                isCheckable = true
                chipCornerRadius = resources.getDimension(R.dimen.radius_pill)
            }
            chip.setOnCheckedChangeListener { _, isChecked ->
                selectedDiet = if (isChecked) dieta else null
            }
            binding.dietChipGroup.addView(chip)
        }
    }

    private fun setupTimeChips() {
        val timeOptions = listOf(15, 30, 45, 60, 90)
        timeOptions.forEach { minutes ->
            val chip = Chip(requireContext()).apply {
                text = "$minutes min"
                isCheckable = true
                chipCornerRadius = resources.getDimension(R.dimen.radius_pill)
            }
            chip.setOnCheckedChangeListener { _, isChecked ->
                selectedTime = if (isChecked) minutes else null
            }
            binding.timeChipGroup.addView(chip)
        }
    }

    private fun setupRecyclerView() {
        adapter = RecetaAdapter { index ->
            val bundle = Bundle().apply { putInt("recipeIndex", index) }
            findNavController().navigate(R.id.action_recipes_to_detail, bundle)
        }
        binding.recipesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recipesRecyclerView.adapter = adapter
    }

    private fun setupGenerateButton() {
        binding.generateButton.setOnClickListener {
            val ingredientes = inventoryViewModel.alimentos.value
                ?.filter { !it.isExpired() }
                ?.map { "${it.nombre} (usa esta unidad obligatoriamente: ${it.unidad})" } ?: emptyList()
            recipeViewModel.generateRecipes(ingredientes, selectedDiet, selectedTime)
        }
    }

    private fun observeViewModel() {
        recipeViewModel.generatedRecipes.observe(viewLifecycleOwner) { recipes ->
            adapter.submitList(recipes)
            binding.recipesRecyclerView.visibility = if (recipes.isNotEmpty()) View.VISIBLE else View.GONE
            binding.emptyState.visibility = if (recipes.isEmpty() && recipeViewModel.isGenerating.value != true) View.VISIBLE else View.GONE
            
            binding.generateButton.text = if (recipes.isNotEmpty()) {
                getString(R.string.generate_more_button)
            } else {
                getString(R.string.generate_button)
            }
        }

        recipeViewModel.isGenerating.observe(viewLifecycleOwner) { isGenerating ->
            binding.loadingState.visibility = if (isGenerating) View.VISIBLE else View.GONE
            binding.generateButton.isEnabled = !isGenerating
            
            if (isGenerating) {
                binding.recipesRecyclerView.visibility = View.GONE
                binding.emptyState.visibility = View.GONE
                binding.errorText.visibility = View.GONE
            } else {
                binding.recipesRecyclerView.visibility = if (recipeViewModel.generatedRecipes.value?.isNotEmpty() == true) View.VISIBLE else View.GONE
            }
        }

        recipeViewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage != null) {
                binding.errorText.visibility = View.VISIBLE
                binding.errorText.text = errorMessage
                binding.emptyState.visibility = View.GONE
                binding.recipesRecyclerView.visibility = View.GONE
            } else {
                binding.errorText.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
