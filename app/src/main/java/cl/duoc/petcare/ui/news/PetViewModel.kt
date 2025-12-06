package cl.duoc.petcare.ui.pets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.petcare.data.repository.FirebasePetRepository   // ✅ import correcto
import cl.duoc.petcare.model.Pet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PetListUiState(
    val pets: List<Pet> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class PetViewModel(
    private val repo: FirebasePetRepository = FirebasePetRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PetListUiState())
    val uiState: StateFlow<PetListUiState> = _uiState.asStateFlow()

    fun loadPets(ownerName: String) {          // nombre solo es simbólico
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val pets = repo.getPetsByOwner(ownerName)   // ✅ usa el repo de Firebase
                _uiState.value = PetListUiState(
                    pets = pets,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = PetListUiState(
                    error = e.message,
                    isLoading = false
                )
            }
        }
    }

    fun addPet(pet: Pet, ownerName: String) {
        viewModelScope.launch {
            repo.createPet(pet)
            loadPets(ownerName)
        }
    }

    fun updatePet(pet: Pet, ownerName: String) {
        viewModelScope.launch {
            repo.updatePet(pet)
            loadPets(ownerName)
        }
    }

    fun deletePet(petId: String, ownerName: String) {
        viewModelScope.launch {
            repo.deletePet(petId)
            loadPets(ownerName)
        }
    }
}
