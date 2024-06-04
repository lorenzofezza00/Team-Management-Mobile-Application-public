package com.example.teammanagementapp.models

data class TagModel(
    val id: String = "",
    val name: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "name" to name
        )
}
