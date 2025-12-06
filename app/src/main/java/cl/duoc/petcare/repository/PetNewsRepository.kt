package cl.duoc.petcare.data.repository

import cl.duoc.petcare.data.remote.PetNewsApi
import cl.duoc.petcare.data.remote.RemoteClient

// 👇 importante: 'open'
open class PetNewsRepository(
    private val api: PetNewsApi = RemoteClient.api
) {
    // 👇 importante: 'open'
    open suspend fun getRandomFact(): Result<String> {
        return try {
            val dto = api.getRandomFact()
            Result.success(dto.fact)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
