package com.goldenring.app.presentation.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.goldenring.app.R
import com.goldenring.app.app
import com.goldenring.app.core.ViewModelFactory
import com.goldenring.app.databinding.FragmentListBinding
import com.goldenring.app.presentation.citydetail.AttractionAdapter
import com.goldenring.app.presentation.detail.AttractionArg
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoritesViewModel by viewModels {
        ViewModelFactory {
            val c = requireContext().app().container
            FavoritesViewModel(c.getFavorites, c.toggleFavorite)
        }
    }

    private val adapter = AttractionAdapter { attraction ->
        val args = Bundle().apply {
            putParcelable(AttractionArg.KEY, AttractionArg.from(attraction))
        }
        findNavController().navigate(R.id.action_to_attraction_detail, args)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvTitle.text = getString(R.string.tab_favorites)
        binding.progress.visibility = View.GONE
        binding.recycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { list ->
                    binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    adapter.submitList(list)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
