package com.example.teammanagementapp.models

data class TaskTagModel(
    val id: String = "",
    val taskId: String = "",
    val value: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "value" to value
        )
}
