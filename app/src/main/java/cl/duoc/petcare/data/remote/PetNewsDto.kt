package cl.duoc.petcare.data.remote
// 👆 Usa el mismo package que te aparezca en la parte superior (Android Studio lo puede haber puesto solo)

data class PetNewsDto(
    val fact: String,        // o "text", "title", depende de la API real que uses
    val length: Int? = null
)
