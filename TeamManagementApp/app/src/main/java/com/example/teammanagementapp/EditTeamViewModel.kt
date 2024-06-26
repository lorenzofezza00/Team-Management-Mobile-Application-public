package com.example.teammanagementapp

import android.content.ContentValues
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.viewModelScope
import co.yml.charts.common.extensions.isNotNull
import com.example.teammanagementapp.models.ChatModel
import com.example.teammanagementapp.models.TeamModel
import com.example.teammanagementapp.models.TeamPersonModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class EditTeamViewModel(model: TeamManagementModel) : BaseTeamViewModel(model) {
    fun removeTeamMember(value: Member) {
        val oldMembers = _members.value.toMutableList()
        if(oldMembers.size>1){
            _members.value = oldMembers.filter { it.id!= (value.id) }.toList()
        }
    }

    internal val _oldMembers : MutableStateFlow<List<Member>> = MutableStateFlow(listOf())
    val oldMembers : MutableStateFlow<List<Member>> = _oldMembers

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamOldMembers(value: List<Member>) {
        _oldMembers.value = value
    }

    /*@RequiresApi(Build.VERSION_CODES.O)
    fun updateTeam( id: String ) {
        val team = model.getTeam(id)
        Log.d("team", team?.name.toString())
        if (team != null){
            model.updateTeam(id,
                team.copy(
                    id=id,
                    name=name.value,
                    color = color.value,
                    image = image.value,
                    description = description.value,
                    members = members.value,
                    category = category.value,
                    state = TeamState.Expanded,
            ))
            resetFields()
        }
    }*/

    fun updateChat(chat: ChatModel) = model.updateChat(chat)


    fun updateChatMembers(chat: ChatModel, teamPersonList:List<TeamPersonModel>){
        val members = mutableListOf<String>()
        teamPersonList.forEach {
            members.add(it.personId)
        }

        val updatedChat = ChatModel(
            id = chat.id,
            members = members.toList(),
            name = chat.name,
            teamId = chat.teamId,
            lastMessageId = chat.lastMessageId,
            lastModification = chat.lastModification,
            isGroupChat = chat.isGroupChat,
            profileImage = chat.profileImage,
        )

        viewModelScope.launch {
            updateChat(updatedChat).collect{ result ->
                if(result.isNotNull()){
                    Log.d(ContentValues.TAG, "Chat updated successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating chat")
                }
            }
        }
    }

    fun updateTeam( id: String, chat: ChatModel? ) {
        Log.d("id", id)
        val teamModel = TeamModel(
            id,
            name.value,
            colorToString(color.value),
            image.value.toString(),
            description.value,
            category.value,
            creation_date,
            invitation_link.value,
        )
        val teamPersonList = members.value.map { TeamPersonModel(it.id,
            id, it.profile.id, it.role.toString()) }.toList()

        viewModelScope.launch {
            model.updateTeam(teamModel).collect { result ->
                if (result.isNotNull()) {
                    Log.d(ContentValues.TAG, "Task updated successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating task")
                }
            }
        }
        val currentTeamPersons = oldMembers.value

        for (currentTeamPerson in currentTeamPersons) {
            if (!teamPersonList.any { it.id == currentTeamPerson.id }) {
                viewModelScope.launch {
                    model.deleteTeamPerson(currentTeamPerson.id).collect { result ->
                        if (result.isNotNull()) {
                            Log.d(ContentValues.TAG, "TeamPerson deleted successfully")
                            if (chat != null) {
                                updateChatMembers(chat, teamPersonList = teamPersonList)
                            }
                        } else {
                            Log.w(ContentValues.TAG, "Error deleting teamPerson")
                        }
                    }
                }
            } else {
                val updatedTeamPerson = teamPersonList.find { it.id == currentTeamPerson.id }
                if (updatedTeamPerson != null && (currentTeamPerson.role.toString() != updatedTeamPerson.role || teamModel.id != updatedTeamPerson.teamId)) {
                    viewModelScope.launch {
                        model.updateTeamPerson(updatedTeamPerson).collect { result ->
                            if (result.isNotNull()) {
                                Log.d(ContentValues.TAG, "TeamPerson updated successfully")
                            } else {
                                Log.w(ContentValues.TAG, "Error updating teamPerson")
                            }
                        }
                    }
                }
            }
        }
        //resetFields()
        setTeamState(id, TeamState.Default)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamState(id: String, value: TeamState) = model.setTeamState(id, value)
    fun setRole(id: String, value: Role) {
        val updatedMember = _members.value.map { member ->
            if (member.id == id) {
                member.copy(role = value)
            } else {
                member
            }
        }
        _members.value = updatedMember
    }

}