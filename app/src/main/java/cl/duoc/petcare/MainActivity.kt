package cl.duoc.petcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PetCareApp()
        }
    }
}

@Composable
fun PetCareApp() {
    val rootNavController = rememberNavController()
    val context = LocalContext.current

    MaterialTheme {
        Scaffold { innerPadding ->

            NavHost(
                navController = rootNavController,
                startDestination = "login",
                modifier = Modifier.padding(innerPadding)
            ) {

                // ---------------------------------------------------------
                // LOGIN
                // ---------------------------------------------------------
                composable("login") {
                    LoginScreen(
                        onLoginSuccess = { ownerName ->
                            rootNavController.navigate("home/$ownerName") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onGoToRegister = {
                            rootNavController.navigate("register")
                        }
                    )
                }

                // ---------------------------------------------------------
                // REGISTER
                // ---------------------------------------------------------
                composable("register") {
                    RegisterScreen(
                        onRegisterSuccess = { ownerName ->
                            rootNavController.navigate("home/$ownerName") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onBackToLogin = {
                            rootNavController.popBackStack()
                        }
                    )
                }

                // ---------------------------------------------------------
                // HOME (BOTTOM BAR)
                // ---------------------------------------------------------
                composable(
                    route = "home/{owner}",
                    arguments = listOf(navArgument("owner") { type = NavType.StringType })
                ) { backStackEntry ->

                    val owner = backStackEntry.arguments?.getString("owner") ?: "Tutor"

                    HomeShell(
                        ownerName = owner,
                        onAddPet = { rootNavController.navigate("addPet/$owner") },
                        onLogout = {
                            rootNavController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToAddPet = { rootNavController.navigate("addPet/$owner") },
                        onNavigateToScan = { rootNavController.navigate("scanFood/$owner") },
                        onNavigateToNews = { rootNavController.navigate("petNews/$owner") },
                        onNavigateToEmergency = { rootNavController.navigate("emergency/$owner") } // 👈 NUEVO
                    )
                }

                // ---------------------------------------------------------
                // ADD PET
                // ---------------------------------------------------------
                composable(
                    route = "addPet/{owner}",
                    arguments = listOf(navArgument("owner") { type = NavType.StringType })
                ) { backStackEntry ->

                    val owner = backStackEntry.arguments?.getString("owner") ?: ""

                    AddPetScreen(
                        ownerName = owner,
                        onPetSaved = {
                            rootNavController.popBackStack()
                        }
                    )
                }

                // ---------------------------------------------------------
                // SCAN FOOD
                // ---------------------------------------------------------
                composable(
                    route = "scanFood/{owner}",
                    arguments = listOf(navArgument("owner") { type = NavType.StringType })
                ) { backStackEntry ->

                    val owner = backStackEntry.arguments?.getString("owner") ?: ""

                    ScanFoodScreen(
                        ownerName = owner,
                        onFoodSaved = {
                            rootNavController.popBackStack()
                        }
                    )
                }

                // ---------------------------------------------------------
                // EMERGENCIA VETERINARIA
                // ---------------------------------------------------------
                composable(
                    route = "emergency/{owner}",
                    arguments = listOf(navArgument("owner") { type = NavType.StringType })
                ) { backStack ->
                    val owner = backStack.arguments?.getString("owner") ?: ""
                    VetEmergencyScreen(
                        ownerName = owner,
                        onBack = { rootNavController.popBackStack() }
                    )
                }

                // ---------------------------------------------------------
                // PET NEWS - API EXTERNA (GET)
                // ---------------------------------------------------------
                composable(
                    route = "petNews/{owner}",
                    arguments = listOf(navArgument("owner") { type = NavType.StringType })
                ) { backStackEntry ->

                    val owner = backStackEntry.arguments?.getString("owner") ?: ""

                    PetNewsScreen(
                        ownerName = owner,
                        onBack = { rootNavController.popBackStack() }
                    )
                }
            }
        }
    }
}
