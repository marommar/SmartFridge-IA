package com.manuromero.smartfridge.ui.inventory

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.manuromero.smartfridge.R
import com.manuromero.smartfridge.databinding.FragmentAddEditFoodBinding
import com.manuromero.smartfridge.domain.model.Alimento
import com.manuromero.smartfridge.domain.model.CategoriaAlimento
import com.manuromero.smartfridge.ui.auth.AuthViewModel
import java.util.Calendar

/**
 * Fragment para añadir o editar un alimento.
 * Detecta si es edición (recibe alimentoId) o creación.
 */
class AddEditFoodFragment : Fragment() {

    private var _binding: FragmentAddEditFoodBinding? = null
    private val binding get() = _binding!!

    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    private var selectedCategory: CategoriaAlimento = CategoriaAlimento.OTROS
    private var editingAlimentoId: Long? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditFoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editingAlimentoId = arguments?.getString("alimentoId")?.toLongOrNull()

        setupCategoryChips()
        setupDatePicker()
        setupUnitDropdown()
        setupButtons()
        observeViewModel()

        if (editingAlimentoId != null) {
            binding.titleText.text = getString(R.string.edit_food)
            binding.deleteButton.visibility = View.VISIBLE
            loadExistingFood()
        }
    }

    private fun setupCategoryChips() {
        CategoriaAlimento.entries.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = category.displayName
                isCheckable = true
                isChecked = category == CategoriaAlimento.OTROS
                chipCornerRadius = resources.getDimension(R.dimen.radius_pill)
            }
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) selectedCategory = category
            }
            binding.categoryChipGroup.addView(chip)
        }
    }

    private fun setupDatePicker() {
        binding.expiryInput.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val date = "%04d-%02d-%02d".format(year, month + 1, day)
                    binding.expiryInput.setText(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupUnitDropdown() {
        val units = arrayOf(
            getString(R.string.unit_units),
            getString(R.string.unit_grams),
            getString(R.string.unit_kg),
            getString(R.string.unit_ml),
            getString(R.string.unit_liters)
        )
        val adapter = android.widget.ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, units)
        binding.unitInput.setAdapter(adapter)

        // Select first by default if empty (only for new creations)
        if (editingAlimentoId == null && binding.unitInput.text.isBlank()) {
            binding.unitInput.setText(units[0], false)
        }
    }

    private fun setupButtons() {
        binding.backButton.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.saveButton.setOnClickListener { saveFood() }

        binding.deleteButton.setOnClickListener {
            val userId = authViewModel.getCurrentUserId() ?: return@setOnClickListener
            editingAlimentoId?.let { id ->
                inventoryViewModel.deleteAlimento(id, userId)
            }
        }
    }

    private fun saveFood() {
        val nombre = binding.nameInput.text.toString().trim()
        val cantidadStr = binding.quantityInput.text.toString().trim()
        val unidad = binding.unitInput.text.toString().trim()
        val fechaCaducidad = binding.expiryInput.text.toString().trim().ifEmpty { null }

        // Validación early return
        if (nombre.isBlank()) {
            binding.nameInputLayout.error = "Campo obligatorio"
            return
        }
        if (cantidadStr.isBlank()) {
            binding.quantityInputLayout.error = "Campo obligatorio"
            return
        }

        val cantidad = cantidadStr.toFloatOrNull()
        if (cantidad == null || cantidad <= 0) {
            binding.quantityInputLayout.error = "Cantidad inválida"
            return
        }

        val userId = authViewModel.getCurrentUserId() ?: return

        val alimento = Alimento(
            id = editingAlimentoId ?: 0,
            userId = userId,
            nombre = nombre,
            cantidad = cantidad,
            unidad = unidad.ifBlank { "uds." },
            categoria = selectedCategory.name,
            fechaCaducidad = fechaCaducidad
        )

        if (editingAlimentoId != null) {
            inventoryViewModel.updateAlimento(alimento, userId)
        } else {
            inventoryViewModel.addAlimento(alimento, userId)
        }
    }

    private fun loadExistingFood() {
        // Buscar el alimento en la lista actual del ViewModel
        inventoryViewModel.alimentos.observe(viewLifecycleOwner) { list ->
            val alimento = list.find { it.id == editingAlimentoId } ?: return@observe
            binding.nameInput.setText(alimento.nombre)
            binding.quantityInput.setText(alimento.cantidad.toString())
            binding.unitInput.setText(alimento.unidad)
            binding.expiryInput.setText(alimento.fechaCaducidad ?: "")
            selectedCategory = CategoriaAlimento.fromString(alimento.categoria)
        }
    }

    private fun observeViewModel() {
        inventoryViewModel.operationSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                inventoryViewModel.resetOperationSuccess()
                findNavController().popBackStack()
            }
        }

        inventoryViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.loadingIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.saveButton.isEnabled = !isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
