package com.woof.weatherfocus.feature.weather

import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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

        assertTrue(viewModel.uiState.value is WeatherUiState.Error)
    }

    @Test
    fun `refresh keeps previous content visible while a newer request is in flight`() = runTest(dispatcher) {
        val expected = PreviewWeatherRepository().weatherFor(FeaturedLocations.default)
        val viewModel = WeatherViewModel(repository = DelayedRepository(expected))
        viewModel.start(FeaturedLocations.default)
        advanceUntilIdle()

        viewModel.refresh()
        advanceTimeBy(100)

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Content)
        assertTrue((state as WeatherUiState.Content).isRefreshing)

        advanceUntilIdle()
        val settled = viewModel.uiState.value
        assertTrue(settled is WeatherUiState.Content)
        assertTrue((settled as WeatherUiState.Content).isRefreshing.not())
    }

    @Test
    fun `new request cancels the previous in-flight request`() = runTest(dispatcher) {
        val repository = GatedRepository()
        val viewModel = WeatherViewModel(repository)
        val first = snapshotFor("first")
        val second = snapshotFor("second")

        viewModel.start(FeaturedLocations.default)
        advanceUntilIdle()
        assertEquals(1, repository.calls.size)

        viewModel.selectLocation(FeaturedLocations.all[1])
        advanceUntilIdle()
        assertEquals(2, repository.calls.size)

        repository.calls[0].complete(first)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is WeatherUiState.Loading)

        repository.calls[1].complete(second)
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Content)
        assertEquals(second, (state as WeatherUiState.Content).weather)
    }

    private suspend fun snapshotFor(name: String): WeatherSnapshot =
        PreviewWeatherRepository().weatherFor(FeaturedLocations.default).copy(location = name)
}

private class SuccessRepository(
    private val snapshot: WeatherSnapshot,
) : WeatherRepository {
    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot = snapshot
}

private data object FailingRepository : WeatherRepository {
    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot = error("network unavailable")
}

private class DelayedRepository(
    private val snapshot: WeatherSnapshot,
) : WeatherRepository {
    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot {
        delay(1_000)
        return snapshot
    }
}

private class GatedRepository : WeatherRepository {
    val calls = mutableListOf<CompletableDeferred<WeatherSnapshot>>()

    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot {
        val result = CompletableDeferred<WeatherSnapshot>()
        calls += result
        return result.await()
    }
}
