package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class ChatModel(
    val id: String = "",
    val isGroupChat: Boolean = true,
    val lastModification: Timestamp = Timestamp.now(),
    val lastMessageId: String = "",
    val members: List<String> = listOf(),
    val teamId:String = "",
    val name: String = "",
    val profileImage: String = "",
) {
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "isGroupChat" to isGroupChat,
            "lastModification" to lastModification,
            "lastMessageId" to lastMessageId,
            "members" to members,
            "teamId" to teamId,
            "name" to name,
            "profileImage" to profileImage,
        )
}