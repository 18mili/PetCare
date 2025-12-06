package cl.duoc.petcare

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.petcare.data.repository.FirebasePetRepository
import cl.duoc.petcare.model.Pet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetListScreen(
    ownerName: String,
    onAddPet: () -> Unit,
    onLogout: () -> Unit,
    onScanFoods: () -> Unit
) {
    val context = LocalContext.current
    val repo = remember { FirebasePetRepository() }
    val scope = rememberCoroutineScope()

    var pets by remember { mutableStateOf<List<Pet>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    // para editar
    var petBeingEdited by remember { mutableStateOf<Pet?>(null) }

    // para eliminar
    var petToDelete by remember { mutableStateOf<Pet?>(null) }

    // cargar mascotas al entrar
    LaunchedEffect(ownerName) {
        loadPets(ownerName, repo, onLoaded = { pets = it }, onError = { error = it })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Mascotas de $ownerName") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    TextButton(
                        onClick = onScanFoods,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Escanear alimento")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPet) {
                Icon(Icons.Default.Add, contentDescription = "Agregar mascota")
            }
        }
    ) { inner ->

        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            error?.let {
                Text(
                    text = "Error: $it",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(8.dp))
            }

            if (pets.isEmpty()) {
                Text("Aún no registras mascotas 🐶🐱")
                Text("Presiona el botón + para agregar una.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(pets) { pet ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pet.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${pet.species} - ${pet.age} años",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                        )
                                    }

                                    Row {
                                        IconButton(onClick = {
                                            petBeingEdited = pet
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Editar mascota"
                                            )
                                        }
                                        IconButton(onClick = {
                                            petToDelete = pet      // abrir diálogo de eliminar
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar mascota"
                                            )
                                        }
                                    }
                                }

                                if (pet.behavior.isNotBlank()) {
                                    Text(
                                        text = "Comportamiento: ${
                                            if (pet.behavior.length > 60)
                                                pet.behavior.take(60) + "..."
                                            else pet.behavior
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                }
                                if (pet.medicalInfo.isNotBlank()) {
                                    Text(
                                        text = "Salud: ${
                                            if (pet.medicalInfo.length > 60)
                                                pet.medicalInfo.take(60) + "..."
                                            else pet.medicalInfo
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Diálogo de edición
        petBeingEdited?.let { pet ->
            EditPetDialog(
                pet = pet,
                onDismiss = { petBeingEdited = null },
                onSave = { updated ->
                    scope.launch {
                        try {
                            repo.updatePet(updated)
                            loadPets(ownerName, repo, onLoaded = { pets = it }, onError = { error = it })
                        } catch (e: Exception) {
                            error = e.message
                        } finally {
                            petBeingEdited = null
                        }
                    }
                }
            )
        }

        // Diálogo de confirmación para eliminar
        petToDelete?.let { pet ->
            AlertDialog(
                onDismissRequest = { petToDelete = null },
                title = { Text("Eliminar mascota") },
                text = { Text("¿Seguro que quieres eliminar a ${pet.name}?") },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            try {
                                if (pet.id.isNotBlank()) {
                                    repo.deletePet(pet.id)
                                    loadPets(
                                        ownerName,
                                        repo,
                                        onLoaded = { pets = it },
                                        onError = { error = it }
                                    )
                                } else {
                                    error = "Esta mascota no tiene ID en Firestore."
                                }
                            } catch (e: Exception) {
                                error = e.message
                            } finally {
                                petToDelete = null
                            }
                        }
                    }) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { petToDelete = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

/* ---------- helpers y diálogo de edición ---------- */

private suspend fun loadPets(
    ownerName: String,
    repo: FirebasePetRepository,
    onLoaded: (List<Pet>) -> Unit,
    onError: (String?) -> Unit
) {
    try {
        val list = repo.getPetsByOwner(ownerName)
        onLoaded(list)
        onError(null)
    } catch (e: Exception) {
        onError(e.message)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPetDialog(
    pet: Pet,
    onDismiss: () -> Unit,
    onSave: (Pet) -> Unit
) {
    var name by remember { mutableStateOf(pet.name) }
    var species by remember { mutableStateOf(pet.species) }
    var ageText by remember { mutableStateOf(pet.age.toString()) }
    var medicalInfo by remember { mutableStateOf(pet.medicalInfo) }
    var behavior by remember { mutableStateOf(pet.behavior) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar mascota") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = species,
                    onValueChange = { species = it },
                    label = { Text("Especie") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it },
                    label = { Text("Edad (años)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = medicalInfo,
                    onValueChange = { medicalInfo = it },
                    label = { Text("Información médica") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = behavior,
                    onValueChange = { behavior = it },
                    label = { Text("Comportamiento") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val ageInt = ageText.toIntOrNull() ?: pet.age
                onSave(
                    pet.copy(
                        name = name,
                        species = species,
                        age = ageInt,
                        medicalInfo = medicalInfo,
                        behavior = behavior
                    )
                )
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
