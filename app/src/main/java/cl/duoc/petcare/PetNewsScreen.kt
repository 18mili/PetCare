package cl.duoc.petcare

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.petcare.data.repository.PetNewsRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetNewsScreen(
    ownerName: String,
    onBack: () -> Unit
) {
    val repo = remember { PetNewsRepository() }
    val scope = rememberCoroutineScope()

    var fact by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun loadFact() {
        scope.launch {
            isLoading = true
            error = null

            val result = repo.getRandomFact()   // 👉 Result<String>

            result
                .onSuccess { text ->
                    fact = text
                }
                .onFailure { e ->
                    error = e.message ?: "Error al cargar noticia"
                }

            isLoading = false
        }
    }

    // Cargar la primera vez que se abre la pantalla
    LaunchedEffect(Unit) {
        loadFact()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Noticias para $ownerName") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            when {
                isLoading -> {
                    Text("Cargando noticia...", style = MaterialTheme.typography.bodyMedium)
                }

                error != null -> {
                    Text(
                        text = "Ocurrió un error: $error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { loadFact() }) {
                        Text("Reintentar")
                    }
                }

                fact != null -> {
                    Text(
                        text = "Dato curioso de mascotas:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = fact ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Button(onClick = { loadFact() }) {
                        Text("Otra noticia")
                    }
                }

                else -> {
                    Text("Sin datos por ahora.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
