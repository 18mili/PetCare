package cl.duoc.petcare.data.remote

import retrofit2.http.GET

interface PetNewsApi {

    @GET("fact")
    suspend fun getRandomFact(): PetNewsDto
}
