package com.example.teammanagementapp.models

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.teammanagementapp.TeamManagementModel
import com.google.firebase.Timestamp
@RequiresApi(Build.VERSION_CODES.Q)
data class TaskActionModel constructor(
    val id: String = "",
    val taskId: String = "",
    var type: String = TeamManagementModel.TaskActionType.StateChange.name, // ti propongo di gestire l'enum all'interno del codice e di lasciare il tipo primitivo qui
    var data: String = "",
    var personId: String = "",
    var date: Timestamp = Timestamp.now()
){
    fun toMap() =
        mutableMapOf<String, Any>(
            "id" to id,
            "taskId" to taskId,
            "type" to type,
            "date" to date,
            "personId" to personId,
            "date" to date
        )
}
