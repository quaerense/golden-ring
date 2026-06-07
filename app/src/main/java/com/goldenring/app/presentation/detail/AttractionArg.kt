package com.goldenring.app.presentation.detail

import android.os.Parcelable
import com.goldenring.app.domain.model.Attraction
import kotlinx.parcelize.Parcelize

/**
 * Параметры экрана подробной информации о достопримечательности.
 * Презентационный DTO (Parcelable) — доменная модель остаётся «чистой».
 */
@Parcelize
data class AttractionArg(
    val id: Long,
    val name: String,
    val cityName: String,
    val categoryTitle: String,
    val description: String,
    val rating: Double,
    val visitDurationMin: Int,
    val latitude: Double,
    val longitude: Double,
    val imageName: String,
    val isFavorite: Boolean,
) : Parcelable {

    companion object {
        const val KEY = "attractionArg"

        fun from(a: Attraction): AttractionArg =
            AttractionArg(
                id = a.id,
                name = a.name,
                cityName = a.cityName,
                categoryTitle = a.category.title,
                description = a.description,
                rating = a.rating,
                visitDurationMin = a.visitDurationMin,
                latitude = a.latitude,
                longitude = a.longitude,
                imageName = a.imageName,
                isFavorite = a.isFavorite,
            )
    }
}
