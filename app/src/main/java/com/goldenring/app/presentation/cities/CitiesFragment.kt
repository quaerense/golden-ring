package com.goldenring.app.presentation.cities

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
import kotlinx.coroutines.launch

class CitiesFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CitiesViewModel by viewModels {
        ViewModelFactory { CitiesViewModel(requireContext().app().container.getCities) }
    }

    private val adapter = CitiesAdapter { viewModel.process(CitiesIntent.OpenCity(it)) }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvTitle.text = getString(R.string.tab_cities)
        binding.recycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.effects.collect { handle(it) } }
            }
        }
    }

    private fun render(state: CitiesState) {
        binding.progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        adapter.submitList(state.cities)
    }

    private fun handle(effect: CitiesEffect) {
        when (effect) {
            is CitiesEffect.NavigateToCity -> {
                val args = Bundle().apply {
                    putLong("cityId", effect.cityId)
                    putString("cityName", effect.cityName)
                }
                findNavController().navigate(R.id.action_cities_to_detail, args)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
