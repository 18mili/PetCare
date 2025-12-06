package cl.duoc.petcare.data.repository

import cl.duoc.petcare.model.Pet
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObjects
import kotlinx.coroutines.tasks.await

class FirebasePetRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val petsCollection = db.collection("pets")

    // CREATE
    suspend fun createPet(pet: Pet): String {
        val id = if (pet.id.isBlank()) petsCollection.document().id else pet.id
        val petWithId = pet.copy(id = id)

        petsCollection
            .document(id)
            .set(petWithId)
            .await()

        return id
    }

    // READ — todas las mascotas del dueño (ownerName)
    suspend fun getPetsByOwner(owner: String): List<Pet> {
        val snapshot = petsCollection
            .whereEqualTo("owner", owner)
            .get()
            .await()

        return snapshot.toObjects(Pet::class.java)
    }

    // UPDATE
    suspend fun updatePet(pet: Pet) {
        require(pet.id.isNotBlank()) { "El ID no puede estar vacío para actualizar" }

        petsCollection
            .document(pet.id)
            .set(pet)
            .await()
    }

    // DELETE
    suspend fun deletePet(id: String) {
        petsCollection
            .document(id)
            .delete()
            .await()
    }

    // EXTRA: actualizar nombre del dueño en todas sus mascotas
    suspend fun updateOwnerName(oldOwner: String, newOwner: String) {
        val list = getPetsByOwner(oldOwner)
        list.forEach { pet ->
            val updated = pet.copy(owner = newOwner)
            petsCollection.document(updated.id).set(updated).await()
        }
    }
}
