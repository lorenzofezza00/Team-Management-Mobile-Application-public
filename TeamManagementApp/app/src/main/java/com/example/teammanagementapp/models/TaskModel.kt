package com.example.teammanagementapp.models

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.teammanagementapp.TeamManagementModel
import com.google.firebase.Timestamp

@RequiresApi(Build.VERSION_CODES.Q)
data class TaskModel  constructor(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val expirationDate: Timestamp = Timestamp.now(),
    val recurrent: Boolean = false,
    val teamName: String = "",
    val teamId: String = "",
    val dueDate: Timestamp = Timestamp.now(),
    val status: TeamManagementModel.TaskState = TeamManagementModel.TaskState.BackLog,
    val tag: List<String> = listOf("New Tag")
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "title" to title,
            "description" to description,
            "expirationDate" to expirationDate,
            "recurrent" to recurrent,
            "teamName" to teamName,
            "teamId" to teamId,
            "dueDate" to dueDate,
            "status" to status.name,
            "tag" to tag
        )
}