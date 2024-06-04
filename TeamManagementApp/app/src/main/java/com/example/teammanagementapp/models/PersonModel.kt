package com.example.teammanagementapp.models

data class PersonModel(
    val id: String = "",
    val name: String = "",
    val surname: String = "",
    val nickName: String = "",
    val email: String = "",
    val telephone: String = "",
    val description: String = "",
    val location: String = "",
    val color: String = "",
    val image: String = ""
) {
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "name" to name,
            "surname" to surname,
            "nickName" to nickName,
            "email" to email,
            "telephone" to telephone,
            "description" to description,
            "location" to location,
            "color" to color,
            "image" to image
        )
}
