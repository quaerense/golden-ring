package com.goldenring.app.presentation.detail

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import com.goldenring.app.app
import com.goldenring.app.core.ViewModelFactory
import com.goldenring.app.databinding.FragmentAttractionDetailBinding
import com.goldenring.app.presentation.Images.setByName
import kotlinx.coroutines.launch

class AttractionDetailFragment : Fragment() {

    private var _binding: FragmentAttractionDetailBinding? = null
    private val binding get() = _binding!!

    private val arg: AttractionArg by lazy {
        requireArguments().getParcelable(AttractionArg.KEY)!!
    }

    private val viewModel: AttractionDetailViewModel by viewModels {
        ViewModelFactory {
            val c = requireContext().app().container
            AttractionDetailViewModel(arg, c.toggleFavorite, c.checkIn, c.validateCheckIn, c.observeVisited)
        }
    }

    private val locationPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) {
                requestLocationAndCheckIn()
            } else {
                toast("Для отметки о посещении нужен доступ к геолокации")
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentAttractionDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.imgPhoto.setByName(arg.imageName)
        binding.tvName.text = arg.name
        binding.tvMeta.text = "${arg.categoryTitle} · ${arg.cityName} · ★ ${arg.rating}"
        binding.tvTime.text = "Время на осмотр: ~${arg.visitDurationMin} мин"
        binding.tvDesc.text = arg.description

        binding.btnFavorite.setOnClickListener {
            viewModel.process(AttractionDetailIntent.ToggleFavorite)
        }
        binding.btnCheckIn.setOnClickListener { startCheckIn() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch {
                    viewModel.effects.collect { effect ->
                        when (effect) {
                            is AttractionDetailEffect.Message -> toast(effect.text)
                            AttractionDetailEffect.RequestLocation -> startCheckIn()
                        }
                    }
                }
            }
        }
    }

    private fun render(state: AttractionDetailState) {
        binding.btnFavorite.text = if (state.isFavorite) "★ В избранном" else "☆ В избранное"
        binding.btnCheckIn.isEnabled = !state.isChecking && !state.isVisited
        binding.btnCheckIn.text = when {
            state.isVisited -> "✓ Посещено"
            state.isChecking -> "Проверяем…"
            else -> "Я здесь был"
        }
    }

    private fun startCheckIn() {
        val ctx = requireContext()
        val hasPermission =
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            requestLocationAndCheckIn()
        } else {
            locationPermission.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    @Suppress("MissingPermission")
    private fun requestLocationAndCheckIn() {
        val client = LocationServices.getFusedLocationProviderClient(requireContext())
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    viewModel.process(
                        AttractionDetailIntent.AttemptCheckIn(location.latitude, location.longitude),
                    )
                } else {
                    toast("Не удалось определить местоположение. Попробуйте ещё раз на открытом воздухе.")
                }
            }
            .addOnFailureListener {
                toast("Ошибка получения геолокации: ${it.localizedMessage}")
            }
    }

    private fun toast(text: String) {
        Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
