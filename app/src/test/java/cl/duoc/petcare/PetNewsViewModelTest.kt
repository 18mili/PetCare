package cl.duoc.petcare.ui.news

import cl.duoc.petcare.data.repository.PetNewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PetNewsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------- TEST 1: éxito ----------
    @Test
    fun loadNewFact_success_updatesState() = runTest(testDispatcher) {

        val fakeRepo = object : PetNewsRepository() {
            override suspend fun getRandomFact(): Result<String> {
                return Result.success("dato de prueba para la mascota")
            }
        }

        val viewModel = PetNewsViewModel(fakeRepo)

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals("dato de prueba para la mascota", state.fact)
        assertNull(state.error)
    }

    // ---------- TEST 2: error ----------
    @Test
    fun loadNewFact_error_updatesStateWithError() = runTest(testDispatcher) {

        val fakeRepo = object : PetNewsRepository() {
            override suspend fun getRandomFact(): Result<String> {
                return Result.failure(RuntimeException("Error de red"))
            }
        }

        val viewModel = PetNewsViewModel(fakeRepo)

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.fact)
        assertEquals("Error de red", state.error)
    }
}
