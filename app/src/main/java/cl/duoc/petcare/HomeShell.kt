package cl.duoc.petcare

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun HomeShell(
    ownerName: String,
    onAddPet: () -> Unit,               // puedes borrarlo si ya no lo usas
    onLogout: () -> Unit,
    onNavigateToAddPet: () -> Unit,
    onNavigateToScan: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToEmergency: () -> Unit
) {
    // 0 = Inicio, 1 = Perfil, 2 = Emergencia, 3 = Noticias
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            // Solo mostramos el FAB en la pestaña Inicio
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onNavigateToAddPet,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar mascota")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                // INICIO
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Inicio") }
                )

                // PERFIL
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") }
                )

                // EMERGENCIA
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Emergencia") },
                    label = { Text("Emergencia") }
                )

                // NOTICIAS
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = {
                        selectedTab = 3
                        onNavigateToNews()
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Noticias") },
                    label = { Text("Noticias") }
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> PetListScreen(
                ownerName = ownerName,
                onAddPet = onNavigateToAddPet,
                onLogout = onLogout,
                onScanFoods = onNavigateToScan
            )

            1 -> ProfileScreen(
                ownerName = ownerName,
                onBackToHome = { selectedTab = 0 }
            )

            2 -> VetEmergencyScreen(
                ownerName = ownerName,
                onBack = { selectedTab = 0 }   // ✅ ahora sí pasamos onBack
            )

            3 -> NewsPlaceholderScreen()
        }
    }
}

@Composable
private fun NewsPlaceholderScreen() {
    Text(
        "Pantalla de noticias (a implementar)",
        style = MaterialTheme.typography.bodyLarge
    )
}
