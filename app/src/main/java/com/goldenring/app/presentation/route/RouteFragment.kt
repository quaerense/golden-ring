package com.goldenring.app.presentation.route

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
import com.goldenring.app.databinding.FragmentRouteBinding
import com.goldenring.app.domain.model.RoutePlan
import com.goldenring.app.presentation.MapsLauncher
import com.goldenring.app.presentation.detail.AttractionArg
import kotlinx.coroutines.launch

class RouteFragment : Fragment() {

    private var _binding: FragmentRouteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RouteViewModel by viewModels {
        ViewModelFactory { RouteViewModel(requireContext().app().container.generateRoute) }
    }

    private val adapter = RouteAdapter { attraction ->
        val args = Bundle().apply {
            putParcelable(AttractionArg.KEY, AttractionArg.from(attraction))
        }
        findNavController().navigate(R.id.action_to_attraction_detail, args)
    }

    private var currentPlan: RoutePlan? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentRouteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.recycler.adapter = adapter
        binding.fabMap.setOnClickListener {
            currentPlan?.let { MapsLauncher.openRoute(requireContext(), it) }
        }

        val categories = requireArguments().getStringArray("categories")?.toSet().orEmpty()
        val days = requireArguments().getInt("days", 2)
        viewModel.process(RouteIntent.Generate(categories, days))

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: RouteState) {
        binding.progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        state.plan?.let { plan ->
            currentPlan = plan
            binding.tvTitle.text = plan.title
            binding.tvSummary.text =
                "Дней: ${plan.days.size} · мест: ${plan.totalAttractions} · " +
                "время: ≈ ${plan.totalDurationMin / 60} ч"
            adapter.submit(plan.days)
            binding.fabMap.visibility =
                if (plan.totalAttractions > 0) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
