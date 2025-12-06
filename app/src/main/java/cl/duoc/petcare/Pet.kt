package cl.duoc.petcare.model

data class Pet(
    val id: String = "",
    val owner: String = "",          // correo o nombre del dueño
    val name: String = "",
    val species: String = "",
    val age: Int = 0,
    val medicalInfo: String = "",
    val behavior: String = ""
)
