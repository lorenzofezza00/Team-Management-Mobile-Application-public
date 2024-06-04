package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class CommentModel(
    val id: String = "",
    val taskId: String = "",
    val text: String = "",
    val personId: String = "",
    val date: Timestamp = Timestamp.now(),
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "text" to text,
            "personId" to personId,
            "date" to date
        )
}
