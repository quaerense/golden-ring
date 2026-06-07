package com.goldenring.app.presentation.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.goldenring.app.R
import com.goldenring.app.app
import com.goldenring.app.core.Geo
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.presentation.MainActivity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Фоновый foreground-сервис: отслеживает геопозицию и уведомляет пользователя,
 * когда он входит в зону контрольной точки (можно отметить посещение).
 */
class CheckpointProximityService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val fused by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private var checkpoints: List<Attraction> = emptyList()
    private val notifiedIds = mutableSetOf<Long>()

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            checkpoints.forEach { a ->
                if (a.id !in notifiedIds &&
                    Geo.isWithinRadius(loc.latitude, loc.longitude, a.latitude, a.longitude)
                ) {
                    notifiedIds.add(a.id)
                    notifyNearby(a)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannels()
        startForegroundCompat()
        scope.launch {
            checkpoints = runCatching { app().container.getAllAttractions() }.getOrDefault(emptyList())
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startLocationUpdates()
        return START_STICKY
    }

    private fun startLocationUpdates() {
        val granted =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) {
            stopSelf()
            return
        }
        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, UPDATE_INTERVAL_MS)
            .setMinUpdateDistanceMeters(50f)
            .build()
        runCatching { fused.requestLocationUpdates(request, callback, mainLooper) }
            .onFailure { stopSelf() }
    }

    private fun notifyNearby(a: Attraction) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            return
        }
        val openApp = PendingIntent.getActivity(
            this,
            a.id.toInt(),
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(this, ALERT_CHANNEL)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle("Вы рядом с достопримечательностью")
            .setContentText("«${a.name}» — можно отметить посещение в приложении!")
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        runCatching { NotificationManagerCompat.from(this).notify(a.id.toInt(), n) }
    }

    private fun startForegroundCompat() {
        val notification: Notification = NotificationCompat.Builder(this, ONGOING_CHANNEL)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle("Сопровождение маршрута активно")
            .setContentText("Подскажем, когда вы окажетесь рядом с контрольной точкой.")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(ONGOING_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(ONGOING_ID, notification)
        }
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(ONGOING_CHANNEL, "Сопровождение маршрута", NotificationManager.IMPORTANCE_LOW),
        )
        manager.createNotificationChannel(
            NotificationChannel(ALERT_CHANNEL, "Контрольные точки", NotificationManager.IMPORTANCE_HIGH),
        )
    }

    override fun onDestroy() {
        runCatching { fused.removeLocationUpdates(callback) }
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val ONGOING_CHANNEL = "checkpoint_ongoing"
        private const val ALERT_CHANNEL = "checkpoint_alert"
        private const val ONGOING_ID = 1001
        private const val UPDATE_INTERVAL_MS = 30_000L

        fun start(context: Context) {
            val intent = Intent(context, CheckpointProximityService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, CheckpointProximityService::class.java))
        }
    }
}
