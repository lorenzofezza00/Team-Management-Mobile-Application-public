package com.example.teammanagementapp.models

data class NotificationModel (
    val id: String = "",
    val messageId: String = "",
    val truncatedMessage: String = ""
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "messageId" to messageId,
            "truncatedMessage" to truncatedMessage
        )
}