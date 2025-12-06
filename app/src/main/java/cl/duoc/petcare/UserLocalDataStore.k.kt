package cl.duoc.petcare

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore para usuarios
val Context.userPrefs by preferencesDataStore(name = "petcare_user_prefs")

private val USERS_RAW = stringPreferencesKey("users_raw")

data class User(
    val name: String,
    val email: String,
    val password: String,
    val profileImage: String = ""
)

class UserLocalDataStore(private val context: Context) {

    // leer string completo del DataStore
    private suspend fun getRaw(): String {
        return context.userPrefs.data.map { prefs ->
            prefs[USERS_RAW] ?: ""
        }.first()
    }

    // convertir string -> lista de usuarios
    suspend fun getAllUsers(): List<User> {
        val raw = getRaw()
        if (raw.isBlank()) return emptyList()

        return raw.split(";")
            .filter { it.isNotBlank() }
            .map { one ->
                val parts = one.split("|")
                val name = parts.getOrNull(0) ?: ""
                val email = parts.getOrNull(1) ?: ""
                val password = parts.getOrNull(2) ?: ""
                val profileImage = parts.getOrNull(3) ?: ""
                User(
                    name = name,
                    email = email,
                    password = password,
                    profileImage = profileImage
                )
            }
    }

    // guardar lista -> string (corregido: ahora guarda los 4 campos)
    private suspend fun saveAll(users: List<User>) {
        val raw = users.joinToString(separator = ";") { u ->
            "${u.name}|${u.email}|${u.password}|${u.profileImage}"
        }
        context.userPrefs.edit { prefs ->
            prefs[USERS_RAW] = raw
        }
    }

    // agregar nuevo usuario
    suspend fun addUser(user: User) {
        val current = getAllUsers()
        saveAll(current + user)
    }

    // actualizar un usuario existente (por correo)
    suspend fun updateUser(user: User) {
        val current = getAllUsers()
        val updated = current.map { oldUser ->
            if (oldUser.email.equals(user.email, ignoreCase = true)) {
                user
            } else {
                oldUser
            }
        }
        saveAll(updated)
    }

    // buscar usuario por correo
    suspend fun getUserByEmail(email: String): User? {
        return getAllUsers().firstOrNull { it.email.equals(email, ignoreCase = true) }
    }

    // buscar usuario por nombre
    suspend fun getUserByName(name: String): User? {
        return getAllUsers().firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
