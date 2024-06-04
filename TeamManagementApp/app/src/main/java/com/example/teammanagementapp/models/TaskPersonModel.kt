package com.example.teammanagementapp.models

data class TaskPersonModel(
    val id: String = "",
    val taskId: String = "",
    val personId: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "personId" to personId
        )
}
