package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class TeamModel(
    val id: String = "",
    val name: String = "",
    val color: String = "",
    val image: String = "",
    val description: String = "",
    val category: String = "",
    val creation_date: Timestamp = Timestamp.now(),
    val invitation_link: String = "",
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "name" to name,
            "color" to color,
            "image" to image,
            "description" to description,
            "category" to category,
            "creation_date" to creation_date,
            "invitation_link" to invitation_link
        )
}
