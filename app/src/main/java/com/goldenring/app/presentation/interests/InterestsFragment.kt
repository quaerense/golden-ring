package com.goldenring.app.presentation.interests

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
import com.google.android.material.chip.Chip
import com.goldenring.app.R
import com.goldenring.app.databinding.FragmentInterestsBinding
import com.goldenring.app.domain.model.Category
import kotlinx.coroutines.launch

class InterestsFragment : Fragment() {

    private var _binding: FragmentInterestsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: InterestsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentInterestsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Category.entries.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = category.title
                isCheckable = true
                setOnClickListener { viewModel.process(InterestsIntent.Toggle(category)) }
            }
            binding.chipGroup.addView(chip)
        }
        binding.sliderDays.addOnChangeListener { _, value, _ ->
            viewModel.process(InterestsIntent.SetDays(value.toInt()))
        }
        binding.btnGenerate.setOnClickListener { viewModel.process(InterestsIntent.Generate) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.effects.collect { handle(it) } }
            }
        }
    }

    private fun render(state: InterestsState) {
        binding.tvDays.text = getString(R.string.days_value, state.days)
    }

    private fun handle(effect: InterestsEffect) {
        if (effect is InterestsEffect.NavigateToRoute) {
            val args = Bundle().apply {
                putStringArray("categories", effect.categories.map { it.name }.toTypedArray())
                putInt("days", effect.days)
            }
            findNavController().navigate(R.id.action_interests_to_route, args)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
