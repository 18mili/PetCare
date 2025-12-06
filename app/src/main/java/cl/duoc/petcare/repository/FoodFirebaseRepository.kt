package cl.duoc.petcare.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObjects
import kotlinx.coroutines.tasks.await

data class Food(
    val id: String = "",
    val owner: String = "",
    val text: String = ""
)

class FoodFirebaseRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val foodsCollection = db.collection("foods")

    // CREATE
    suspend fun addFood(food: Food): String {
        val id = if (food.id.isBlank()) foodsCollection.document().id else food.id
        val withId = food.copy(id = id)

        foodsCollection
            .document(id)
            .set(withId)
            .await()

        return id
    }

    // READ — alimentos del dueño (ownerName)
    suspend fun getFoodsByOwner(owner: String): List<Food> {
        val snap = foodsCollection
            .whereEqualTo("owner", owner)
            .get()
            .await()

        return snap.toObjects(Food::class.java)
    }

    // UPDATE
    suspend fun updateFood(food: Food) {
        require(food.id.isNotBlank()) { "Food ID no puede estar vacío al actualizar" }

        foodsCollection
            .document(food.id)
            .set(food)
            .await()
    }

    // DELETE
    suspend fun deleteFood(id: String) {
        foodsCollection
            .document(id)
            .delete()
            .await()
    }

    // EXTRA: Si cambia el nombre del dueño, actualiza todos sus alimentos
    suspend fun updateOwnerName(oldOwner: String, newOwner: String) {
        val items = getFoodsByOwner(oldOwner)
        items.forEach { f ->
            val updated = f.copy(owner = newOwner)
            foodsCollection.document(updated.id).set(updated).await()
        }
    }
}
