package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class TaskStateModel (
    val id: String = "",
    val taskId: String = "",
    val value: String = "",
    val lastUpdate: Timestamp = Timestamp.now(),
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "value" to value,
            "lastUpdate" to lastUpdate
        )
}