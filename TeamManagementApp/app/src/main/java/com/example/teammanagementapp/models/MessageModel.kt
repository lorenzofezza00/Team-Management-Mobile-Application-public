package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class MessageModel (
    val id: String = "",
    val senderId: String = "",
    val chatId: String = "",
    val attachmentId: String = "",
    val message: String = "",
    val dateTime: Timestamp = Timestamp.now(),
    val readBy: List<String> = listOf()
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "senderId" to senderId,
            "chatId" to chatId,
            "attachmentId" to attachmentId,
            "message" to message,
            "dateTime" to dateTime,
            "readBy" to readBy
        )
}