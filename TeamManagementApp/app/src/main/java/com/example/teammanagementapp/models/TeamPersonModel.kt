package com.example.teammanagementapp.models

data class TeamPersonModel (
    val id: String = "",
    val teamId: String = "",
    val personId: String = "",
    val role: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "teamId" to teamId,
            "personId" to personId,
            "role" to role
        )
}