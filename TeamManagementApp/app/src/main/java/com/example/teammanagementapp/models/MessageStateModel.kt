package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class MessageStateModel (
    val id: String = "",
    val messageId: String = "",
    val state: String = "",
    val lastUpdate: Timestamp = Timestamp.now()
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "messageId" to messageId,
            "state" to state,
            "lastUpdate" to lastUpdate
        )
}