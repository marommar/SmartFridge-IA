package com.manuromero.smartfridge.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.manuromero.smartfridge.data.supabase.SupabaseClientProvider
import com.manuromero.smartfridge.databinding.FragmentProfileBinding
import com.manuromero.smartfridge.ui.auth.AuthViewModel
import com.manuromero.smartfridge.ui.auth.LoginActivity
import com.manuromero.smartfridge.ui.inventory.InventoryViewModel
import com.manuromero.smartfridge.ui.recipes.RecipeViewModel
import io.github.jan.supabase.auth.auth

/**
 * Fragment de perfil del usuario.
 * Muestra email, estadísticas, y botón de cerrar sesión.
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()
    private val inventoryViewModel: InventoryViewModel by activityViewModels()
    private val recipeViewModel: RecipeViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        displayUserInfo()
        observeStats()
        setupLogout()
    }

    private fun displayUserInfo() {
        try {
            val user = SupabaseClientProvider.getClient().auth.currentUserOrNull()
            binding.emailText.text = user?.email ?: "Usuario"
        } catch (e: Exception) {
            binding.emailText.text = "Usuario"
        }
    }

    private fun observeStats() {
        inventoryViewModel.alimentos.observe(viewLifecycleOwner) { list ->
            binding.inventoryCount.text = list.size.toString()
        }

        recipeViewModel.favorites.observe(viewLifecycleOwner) { list ->
            binding.favoritesCount.text = list.size.toString()
        }
    }

    private fun setupLogout() {
        binding.logoutButton.setOnClickListener {
            authViewModel.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
