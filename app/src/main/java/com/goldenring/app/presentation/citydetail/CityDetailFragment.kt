package com.goldenring.app.presentation.citydetail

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
import androidx.recyclerview.widget.ConcatAdapter
import com.goldenring.app.R
import com.goldenring.app.app
import com.goldenring.app.core.ViewModelFactory
import com.goldenring.app.databinding.FragmentCityDetailBinding
import com.goldenring.app.presentation.detail.AttractionArg
import kotlinx.coroutines.launch

class CityDetailFragment : Fragment() {

    private var _binding: FragmentCityDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CityDetailViewModel by viewModels {
        ViewModelFactory {
            val c = requireContext().app().container
            CityDetailViewModel(c.getCity, c.getAttractions)
        }
    }

    private val headerAdapter = CityHeaderAdapter()
    private val listAdapter = AttractionAdapter { attraction ->
        val args = Bundle().apply {
            putParcelable(AttractionArg.KEY, AttractionArg.from(attraction))
        }
        findNavController().navigate(R.id.action_to_attraction_detail, args)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentCityDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recycler.adapter = ConcatAdapter(headerAdapter, listAdapter)
        val cityId = requireArguments().getLong("cityId")
        viewModel.process(CityDetailIntent.Load(cityId))

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: CityDetailState) {
        binding.progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        headerAdapter.update(state)
        listAdapter.submitList(state.attractions)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
