package com.manuromero.smartfridge.ui.inventory

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.manuromero.smartfridge.R
import com.manuromero.smartfridge.databinding.FragmentInventoryBinding
import com.manuromero.smartfridge.domain.model.CategoriaAlimento
import com.manuromero.smartfridge.ui.auth.AuthViewModel

/**
 * Fragment de inventario — UI "tonta" que solo observa ViewModel y muestra datos.
 */
class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private lateinit var adapter: AlimentoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupCategoryChips()
        setupSearch()
        setupFab()
        observeViewModel()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = AlimentoAdapter { alimento ->
            // Navegar a editar, pasando el ID como argumento
            val bundle = Bundle().apply { putString("alimentoId", alimento.id.toString()) }
            findNavController().navigate(R.id.action_inventory_to_addEditFood, bundle)
        }
        binding.foodRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.foodRecyclerView.adapter = adapter
    }

    private fun setupCategoryChips() {
        // Chip "Todos" seleccionado por defecto
        val allChip = createChip(getString(R.string.category_all), true)
        allChip.setOnClickListener { inventoryViewModel.filterByCategory(null) }
        binding.categoryChipGroup.addView(allChip)

        CategoriaAlimento.entries.forEach { category ->
            val chip = createChip(category.displayName, false)
            chip.setOnClickListener { inventoryViewModel.filterByCategory(category) }
            binding.categoryChipGroup.addView(chip)
        }
    }

    private fun createChip(text: String, isChecked: Boolean): Chip {
        return Chip(requireContext()).apply {
            this.text = text
            this.isCheckable = true
            this.isChecked = isChecked
            chipCornerRadius = resources.getDimension(R.dimen.radius_pill)
        }
    }

    private fun setupSearch() {
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                inventoryViewModel.searchByName(s.toString())
            }
        })
    }

    private fun setupFab() {
        binding.addFoodFab.setOnClickListener {
            findNavController().navigate(R.id.action_inventory_to_addEditFood)
        }
        binding.scannerFab.setOnClickListener {
            findNavController().navigate(R.id.action_inventory_to_scanner)
        }
    }

    private fun observeViewModel() {
        inventoryViewModel.filteredAlimentos.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.foodRecyclerView.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }

        inventoryViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        inventoryViewModel.proximosACaducar.observe(viewLifecycleOwner) { list ->
            if (list.isNotEmpty()) {
                binding.expirationAlertCard.visibility = View.VISIBLE
                binding.expirationAlertText.text =
                    "${getString(R.string.expiring_soon_title)} (${list.size} alimentos)"
            } else {
                binding.expirationAlertCard.visibility = View.GONE
            }
        }
    }

    private fun loadData() {
        val userId = authViewModel.getCurrentUserId() ?: return
        inventoryViewModel.loadAlimentos(userId)
        inventoryViewModel.loadProximosACaducar(userId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
