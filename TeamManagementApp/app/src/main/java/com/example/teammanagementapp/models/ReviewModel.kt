package com.example.teammanagementapp.models

data class ReviewModel (
    val id: String = "",
    val personId: String = "",
    val value: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "personId" to personId,
            "value" to personId
        )
}