package com.goldenring.app.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.goldenring.app.R
import com.goldenring.app.databinding.ActivityMainBinding
import com.goldenring.app.presentation.service.CheckpointProximityService

/**
 * Единственная Activity приложения (Single Activity).
 * Навигация между экранами выполняется через Navigation Component.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    /** Текущая выбранная вкладка нижней навигации (для подсветки на под-экранах). */
    private var selectedTabId = R.id.citiesFragment

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val locationGranted =
                result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (locationGranted) {
                CheckpointProximityService.start(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)

        // Подсветка вкладки для экранов, которых нет в самом меню (детали, маршрут).
        // routeFragment относится к вкладке «Маршрут» (interestsFragment),
        // cityDetailFragment — к «Города», attractionDetail — к текущей вкладке.
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val tabId = when (destination.id) {
                R.id.citiesFragment, R.id.cityDetailFragment -> R.id.citiesFragment
                R.id.interestsFragment, R.id.routeFragment -> R.id.interestsFragment
                R.id.favoritesFragment -> R.id.favoritesFragment
                else -> selectedTabId
            }
            selectedTabId = tabId
            binding.bottomNav.menu.findItem(tabId)?.isChecked = true
        }

        ensurePermissionsAndStartService()
    }

    private fun ensurePermissionsAndStartService() {
        val needed = mutableListOf<String>()
        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) &&
            !hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
        ) {
            needed += Manifest.permission.ACCESS_FINE_LOCATION
            needed += Manifest.permission.ACCESS_COARSE_LOCATION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasPermission(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }

        if (needed.isEmpty()) {
            CheckpointProximityService.start(this)
        } else {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}
