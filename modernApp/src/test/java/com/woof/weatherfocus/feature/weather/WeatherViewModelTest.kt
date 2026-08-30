package com.woof.weatherfocus.feature.weather

import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.AirQuality
import com.woof.weatherfocus.core.model.WeatherAlert
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.settings.CityPreferences
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.data.weather.AirQualityRepository
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherAlertRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    @Test
    fun `toggle favorite adds then removes a city`() = runTest(dispatcher) {
        val preferences = FakeCityPreferences()
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            cityPreferences = preferences,
        )
        val shanghai = FeaturedLocations.default

        viewModel.toggleFavorite(shanghai)
        advanceUntilIdle()
        assertTrue(shanghai.id in viewModel.favoriteIds.value)
        assertTrue(shanghai.id in preferences.favoriteCityIds.value)

        viewModel.toggleFavorite(shanghai)
        advanceUntilIdle()
        assertTrue(shanghai.id !in viewModel.favoriteIds.value)
        assertTrue(shanghai.id !in preferences.favoriteCityIds.value)
    }

    @Test
    fun `selecting cities records recent visits in recency order`() = runTest(dispatcher) {
        val preferences = FakeCityPreferences()
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            cityPreferences = preferences,
        )
        viewModel.start(FeaturedLocations.all[0])
        advanceUntilIdle()
        viewModel.selectLocation(FeaturedLocations.all[1])
        advanceUntilIdle()
        viewModel.selectLocation(FeaturedLocations.all[2])
        advanceUntilIdle()
        assertEquals(
            listOf(FeaturedLocations.all[2].id, FeaturedLocations.all[1].id, FeaturedLocations.all[0].id),
            viewModel.recentIds.value,
        )

        viewModel.selectLocation(FeaturedLocations.all[1])
        advanceUntilIdle()
        assertEquals(
            listOf(FeaturedLocations.all[1].id, FeaturedLocations.all[2].id, FeaturedLocations.all[0].id),
            viewModel.recentIds.value,
        )
    }

    @Test
    fun `language change reloads weather through the repository`() = runTest(dispatcher) {
        val language = MutableStateFlow(LanguageSetting.FollowSystem)
        val repository = CountingRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default))
        val viewModel = WeatherViewModel(repository = repository, language = language)
        viewModel.start(FeaturedLocations.default)
        advanceUntilIdle()
        assertEquals(1, repository.calls)

        language.value = LanguageSetting.English
        advanceUntilIdle()
        assertEquals(2, repository.calls)
    }

    @Test
    fun `start without persisted city uses the default city`() = runTest(dispatcher) {
        val preferences = FakeCityPreferences()
        val repository = CountingRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default))
        val viewModel = WeatherViewModel(repository = repository, cityPreferences = preferences)
        viewModel.start()
        advanceUntilIdle()
        assertEquals(FeaturedLocations.default.id, viewModel.selectedLocationId.value)
        assertEquals(1, repository.calls)
    }

    @Test
    fun `start restores the persisted city`() = runTest(dispatcher) {
        val preferences = FakeCityPreferences().apply { currentCityId.value = FeaturedLocations.all[1].id }
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            cityPreferences = preferences,
        )
        viewModel.start()
        advanceUntilIdle()
        assertEquals(FeaturedLocations.all[1].id, viewModel.selectedLocationId.value)
    }

    @Test
    fun `selecting a city persists it as the current city`() = runTest(dispatcher) {
        val preferences = FakeCityPreferences()
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            cityPreferences = preferences,
        )
        viewModel.start(FeaturedLocations.all[0])
        advanceUntilIdle()
        viewModel.selectLocation(FeaturedLocations.all[2])
        advanceUntilIdle()
        assertEquals(FeaturedLocations.all[2].id, preferences.currentCityId.value)
    }

    @Test
    fun `denying location keeps the restored city and state`() = runTest(dispatcher) {
        val preferences = FakeCityPreferences().apply { currentCityId.value = FeaturedLocations.all[1].id }
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            cityPreferences = preferences,
        )
        viewModel.start()
        advanceUntilIdle()
        // Permission denied: the UI never calls selectLocation/start, so the city and
        // content state stay untouched (P1-1).
        assertEquals(FeaturedLocations.all[1].id, viewModel.selectedLocationId.value)
        assertTrue(viewModel.uiState.value is WeatherUiState.Content)
    }

    @Test
    fun `resolve initial city falls back to default when id is unknown`() {
        assertEquals(FeaturedLocations.default, resolveInitialCity(null))
        assertEquals(FeaturedLocations.default, resolveInitialCity("unknown-id"))
        assertEquals(FeaturedLocations.all[1], resolveInitialCity(FeaturedLocations.all[1].id))
    }

    @Test
    fun `air quality failure does not break main weather`() = runTest(dispatcher) {
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            airQualityRepository = FailingAirQualityRepository,
        )
        viewModel.start(FeaturedLocations.default)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is WeatherUiState.Content)
        assertNull(viewModel.airQuality.value)
    }

    @Test
    fun `alerts populate after successful main weather`() = runTest(dispatcher) {
        val alert = WeatherAlert(title = "暴雨预警", detail = "注意防范")
        val viewModel = WeatherViewModel(
            repository = SuccessRepository(PreviewWeatherRepository().weatherFor(FeaturedLocations.default)),
            alertRepository = FakeAlertRepository(listOf(alert)),
        )
        viewModel.start(FeaturedLocations.default)
        advanceUntilIdle()
        assertEquals(listOf(alert), viewModel.alerts.value)
        assertTrue(viewModel.uiState.value is WeatherUiState.Content)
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

private class FakeCityPreferences : CityPreferences {
    override val favoriteCityIds = MutableStateFlow<Set<String>>(emptySet())
    override val recentCityIds = MutableStateFlow<List<String>>(emptyList())
    override val currentCityId = MutableStateFlow<String?>(null)


    override suspend fun setFavoriteCityIds(ids: Set<String>) {
        favoriteCityIds.value = ids
    }

    override suspend fun setRecentCityIds(ids: List<String>) {
        recentCityIds.value = ids
    }

    override suspend fun setCurrentCityId(id: String) {
        currentCityId.value = id
    }
}

private class CountingRepository(
    private val snapshot: WeatherSnapshot,
) : WeatherRepository {
    var calls = 0
        private set

    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot {
        calls++
        return snapshot
    }
}

private data object FailingAirQualityRepository : AirQualityRepository {
    override suspend fun current(location: WeatherLocation): AirQuality? = error("air unavailable")
}

private class FakeAlertRepository(
    private val result: List<WeatherAlert>,
) : WeatherAlertRepository {
    override suspend fun current(location: WeatherLocation): List<WeatherAlert> = result
}
