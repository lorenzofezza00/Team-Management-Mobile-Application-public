package com.example.teammanagementapp.models

import com.google.firebase.Timestamp

data class AttachmentModel (
    val id: String = "",
    val taskId: String = "",
    val messageId: String = "",
    val personId: String = "",
    val content: String = "", // this could be the pathString to the actual img
    val documentName:String="",
    val fileType: String = "",
    val loadedDate: Timestamp = Timestamp.now(),
){
    fun toMap()=
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "messageId" to messageId,
            "personId" to personId,
            "content" to content,
            "documentName" to documentName,
            "fileType" to fileType,
            "loadedDate" to loadedDate
        )

}