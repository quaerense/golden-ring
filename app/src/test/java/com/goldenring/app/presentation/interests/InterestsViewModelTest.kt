package com.goldenring.app.presentation.interests

import app.cash.turbine.test
import com.goldenring.app.domain.model.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Тесты MVI-редьюсера экрана выбора интересов. */
class InterestsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `повторное нажатие категории включает и выключает её`() {
        val vm = InterestsViewModel()
        vm.process(InterestsIntent.Toggle(Category.MUSEUM))
        assertTrue(Category.MUSEUM in vm.state.value.selected)
        vm.process(InterestsIntent.Toggle(Category.MUSEUM))
        assertFalse(Category.MUSEUM in vm.state.value.selected)
    }

    @Test
    fun `число дней ограничивается диапазоном 1 по 8`() {
        val vm = InterestsViewModel()
        vm.process(InterestsIntent.SetDays(99))
        assertEquals(8, vm.state.value.days)
        vm.process(InterestsIntent.SetDays(0))
        assertEquals(1, vm.state.value.days)
    }

    @Test
    fun `Generate испускает эффект навигации с текущим выбором`() = runTest {
        val vm = InterestsViewModel()
        vm.process(InterestsIntent.Toggle(Category.NATURE))
        vm.process(InterestsIntent.SetDays(3))

        vm.effects.test {
            vm.process(InterestsIntent.Generate)
            val effect = awaitItem()
            assertTrue(effect is InterestsEffect.NavigateToRoute)
            effect as InterestsEffect.NavigateToRoute
            assertEquals(setOf(Category.NATURE), effect.categories)
            assertEquals(3, effect.days)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
