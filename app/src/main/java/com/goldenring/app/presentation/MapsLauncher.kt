package com.goldenring.app.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.goldenring.app.domain.model.RoutePlan
import java.util.Locale

/**
 * Открывает сформированный маршрут в приложении «Google Карты» (или любом
 * обработчике geo-ссылок): точки маршрута наносятся как промежуточные.
 * Google Maps universal URL выбран как наиболее простой и кроссплатформенный.
 *
 * Важно: на Android 11+ нельзя «увидеть» чужие приложения через resolveActivity
 * без объявления <queries> (package visibility), поэтому здесь мы не проверяем
 * наличие приложения заранее, а просто пытаемся запустить Intent и ловим
 * ActivityNotFoundException.
 */
object MapsLauncher {

    private const val MAPS_PACKAGE = "com.google.android.apps.maps"

    fun openRoute(context: Context, plan: RoutePlan) {
        val points = plan.days.flatMap { it.attractions }
        if (points.isEmpty()) {
            Toast.makeText(context, "В маршруте нет точек для отображения", Toast.LENGTH_SHORT).show()
            return
        }

        fun coord(lat: Double, lon: Double) = String.format(Locale.US, "%.6f,%.6f", lat, lon)

        val url = if (points.size == 1) {
            val p = points.first()
            "https://www.google.com/maps/search/?api=1&query=${coord(p.latitude, p.longitude)}"
        } else {
            val origin = points.first()
            val destination = points.last()
            val waypoints = points.drop(1).dropLast(1)
                .joinToString("|") { coord(it.latitude, it.longitude) }
            buildString {
                append("https://www.google.com/maps/dir/?api=1")
                append("&origin=").append(coord(origin.latitude, origin.longitude))
                append("&destination=").append(coord(destination.latitude, destination.longitude))
                if (waypoints.isNotEmpty()) append("&waypoints=").append(Uri.encode(waypoints, "|,"))
                append("&travelmode=driving")
            }
        }

        val uri = Uri.parse(url)

        // 1) Пытаемся открыть именно в приложении Google Карты.
        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).setPackage(MAPS_PACKAGE)
        if (tryStart(context, mapsIntent)) return

        // 2) Иначе — системный выбор (другое приложение карт или браузер).
        val anyIntent = Intent(Intent.ACTION_VIEW, uri)
        if (tryStart(context, anyIntent)) return

        Toast.makeText(context, "Не удалось открыть карты на этом устройстве", Toast.LENGTH_SHORT).show()
    }

    private fun tryStart(context: Context, intent: Intent): Boolean =
        try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        }
}
