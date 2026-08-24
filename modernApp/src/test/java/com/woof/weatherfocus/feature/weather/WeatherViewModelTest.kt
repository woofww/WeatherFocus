package com.woof.weatherfocus.feature.weather

import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial load exposes content from repository`() = runTest(dispatcher) {
        val expected = PreviewWeatherRepository().weatherFor(FeaturedLocations.default)
        val viewModel = WeatherViewModel(repository = SuccessRepository(expected))
        viewModel.start(FeaturedLocations.default)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Content)
        assertEquals(expected, (state as WeatherUiState.Content).weather)
    }

    @Test
    fun `repository failure becomes readable error state`() = runTest(dispatcher) {
        val viewModel = WeatherViewModel(repository = FailingRepository)
        viewModel.start(FeaturedLocations.default)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Error)
        assertEquals("暂时无法获取天气，请稍后重试", (state as WeatherUiState.Error).message)
    }
}

private class SuccessRepository(
    private val snapshot: WeatherSnapshot,
) : WeatherRepository {
    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot = snapshot
}

private data object FailingRepository : WeatherRepository {
    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot = error("network unavailable")
}
