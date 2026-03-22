package com.manuromero.smartfridge.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.manuromero.smartfridge.databinding.FragmentFavoritesBinding
import com.manuromero.smartfridge.ui.auth.AuthViewModel
import com.manuromero.smartfridge.ui.recipes.RecipeViewModel

/**
 * Fragment de recetas favoritas.
 */
class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val recipeViewModel: RecipeViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()
    private lateinit var adapter: FavoritaAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        loadFavorites()
    }

    private fun setupRecyclerView() {
        val userId = authViewModel.getCurrentUserId() ?: ""
        adapter = FavoritaAdapter(
            onDeleteClick = { favorita ->
                recipeViewModel.removeFavorite(favorita.id, userId)
            }
        )
        binding.favoritesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.favoritesRecyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        recipeViewModel.favorites.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.emptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.favoritesRecyclerView.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun loadFavorites() {
        val userId = authViewModel.getCurrentUserId() ?: return
        recipeViewModel.loadFavorites(userId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
