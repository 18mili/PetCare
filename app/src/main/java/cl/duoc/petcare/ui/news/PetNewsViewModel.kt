package cl.duoc.petcare.ui.news


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.petcare.data.repository.PetNewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PetNewsUiState(
    val isLoading: Boolean = false,
    val fact: String? = null,
    val error: String? = null
)

class PetNewsViewModel(
    private val repo: PetNewsRepository = PetNewsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PetNewsUiState())
    val uiState: StateFlow<PetNewsUiState> = _uiState.asStateFlow()

    init {
        loadNewFact()
    }

    fun loadNewFact() {
        viewModelScope.launch {
            _uiState.value = PetNewsUiState(isLoading = true)

            val result = repo.getRandomFact()
            _uiState.value = result.fold(
                onSuccess = { fact ->
                    PetNewsUiState(isLoading = false, fact = fact)
                },
                onFailure = { e ->
                    PetNewsUiState(
                        isLoading = false,
                        error = e.message ?: "Error al cargar noticia"
                    )
                }
            )
        }
    }
}
