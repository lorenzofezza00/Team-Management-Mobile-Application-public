package com.example.teammanagementapp.models

data class MessageModel (
    val id: String = "",
    val senderId: String = "",
    val receiverIds: List<String> = listOf(),
    val attachmentId: String = "",
    val message: String = "",
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "senderId" to senderId,
            "receiverIds" to receiverIds,
            "attachmentId" to attachmentId,
            "message" to message
        )
}