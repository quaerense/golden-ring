package com.goldenring.app.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import com.goldenring.app.data.local.AppDatabase
import com.goldenring.app.data.local.SeedData
import com.goldenring.app.data.repository.CityRepositoryImpl
import com.goldenring.app.data.repository.FavoriteRepositoryImpl
import com.goldenring.app.data.repository.VisitRepositoryImpl
import com.goldenring.app.domain.repository.CityRepository
import com.goldenring.app.domain.repository.FavoriteRepository
import com.goldenring.app.domain.repository.VisitRepository
import com.goldenring.app.domain.usecase.CheckInUseCase
import com.goldenring.app.domain.usecase.GenerateRouteUseCase
import com.goldenring.app.domain.usecase.GetAttractionsUseCase
import com.goldenring.app.domain.usecase.GetCitiesUseCase
import com.goldenring.app.domain.usecase.GetCityUseCase
import com.goldenring.app.domain.usecase.GetFavoritesUseCase
import com.goldenring.app.domain.usecase.ObserveVisitedUseCase
import com.goldenring.app.domain.usecase.ToggleFavoriteUseCase
import com.goldenring.app.domain.usecase.ValidateCheckInUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Лёгкий ручной DI-контейнер (Service Locator).
 * Для MVP выбран вместо Hilt: меньше кодогенерации, прозрачнее граф зависимостей.
 */
class AppContainer(context: Context) {

    private val database: AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME)
            .fallbackToDestructiveMigration()
            .addCallback(
                object : androidx.room.RoomDatabase.Callback() {
                    // Первый запуск (БД создаётся с нуля).
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        SeedData.populate(db)
                    }

                    // При деструктивной миграции таблицы пересоздаются пустыми —
                    // onCreate НЕ вызывается, поэтому заполняем данные здесь.
                    override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                        SeedData.populate(db)
                    }
                },
            )
            .build()

    // Репозитории
    private val cityRepository: CityRepository =
        CityRepositoryImpl(database.cityDao(), database.attractionDao(), database.favoriteDao())

    private val favoriteRepository: FavoriteRepository =
        FavoriteRepositoryImpl(database.favoriteDao(), database.attractionDao(), database.cityDao())

    private val visitRepository: VisitRepository =
        VisitRepositoryImpl(database.visitDao())

    // Use cases
    val getCities = GetCitiesUseCase(cityRepository)
    val getCity = GetCityUseCase(cityRepository)
    val getAttractions = GetAttractionsUseCase(cityRepository)
    val getAllAttractions: suspend () -> List<com.goldenring.app.domain.model.Attraction> =
        { cityRepository.getAllAttractions() }
    val generateRoute = GenerateRouteUseCase(cityRepository)
    val toggleFavorite = ToggleFavoriteUseCase(favoriteRepository)
    val getFavorites = GetFavoritesUseCase(favoriteRepository)
    val checkIn = CheckInUseCase(visitRepository)
    val validateCheckIn = ValidateCheckInUseCase()
    val observeVisited = ObserveVisitedUseCase(visitRepository)

    init {
        // Самовосстановление: если база пустая (например, осталась пустой после
        // деструктивной миграции с предыдущей версии) — заполняем демо-данными.
        CoroutineScope(Dispatchers.IO).launch {
            if (database.cityDao().count() == 0) {
                SeedData.populate(database.openHelper.writableDatabase)
            }
        }
    }
}
