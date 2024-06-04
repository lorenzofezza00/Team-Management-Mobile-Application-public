package com.example.teammanagementapp.models

data class TaskTeamModel (
    val id : String = "",
    val taskId: String = "",
    val teamId: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "teamId" to teamId
        )
}