package com.example.teammanagementapp

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.yml.charts.common.extensions.isNotNull
import com.example.teammanagementapp.models.ChatModel
import com.example.teammanagementapp.models.MessageModel
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TeamModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

val colors_2 = listOf(
    Color(0xFFDB4437),
    Color(0xFF0F9D58),
    Color(0xFF4285F4),
    Color(0xFFF4B400),
    Color(0xFFEA4335),
    Color(0xFF34A853)
)
abstract class BaseTeamViewModel(val model: TeamManagementModel) : ViewModel() {

    val nameError = mutableStateOf("")
    val descriptionError = mutableStateOf("")
    val curr_profile: StateFlow<PersonModel> = model.curr_profile


    @RequiresApi(Build.VERSION_CODES.O)
    var name: MutableState<String> = mutableStateOf("")
        private set
    @RequiresApi(Build.VERSION_CODES.O)
    var color: MutableState<Color> = mutableStateOf(colors_2[Random.nextInt(colors_2.size)])
        private set
    @RequiresApi(Build.VERSION_CODES.O)
    var image: MutableState<Uri?> = mutableStateOf(null)
        private set
    @RequiresApi(Build.VERSION_CODES.O)
    var description: MutableState<String> = mutableStateOf("")
        private set
    @RequiresApi(Build.VERSION_CODES.O)
    var category: MutableState<String> = mutableStateOf("")
        private set

    var state: MutableState<TeamState> = mutableStateOf(TeamState.Default)
        private set

    internal val _members : MutableStateFlow<List<Member>> = MutableStateFlow(listOf())
    val members : MutableStateFlow<List<Member>> = _members

    @RequiresApi(Build.VERSION_CODES.O)
    var creation_date: Timestamp = Timestamp.now()
        private set

    var invitation_link: MutableState<String> = mutableStateOf("")
        private set

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamName(value: String) {
        name.value = value
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun uploadTeamImageAndSaveData(imageUri: Uri) {
        viewModelScope.launch {
            model.uploadImageToFirebaseStorage(imageUri){ imageUrl ->
                setTeamImage( imageUrl.toUri())
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamImage(value: Uri?) {
        image.value = value
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamColor(value: Color) {
        color.value = value
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamDescription(value: String) {
        description.value = value
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamCategory(value: String) {
        category.value = value
    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamMembers(value: List<Member>) {
        members.value = value
    }

    fun setInvitationLink(value: String) {
        invitation_link.value = value
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun removeImage() {
        image.value = null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun checkTeamName(): Boolean {
        return if (name.value.trim().isBlank()) {
            nameError.value = "The name cannot be empty"
            false
        } else {
            nameError.value = ""
            true
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun checkTeamDescription(): Boolean {
        if (description.value.trim().isBlank()) {
            descriptionError.value = "The description cannot be empty"
            return false
        } else {
            descriptionError.value = ""
            return true
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun validate(): Boolean {
        checkTeamName()
        checkTeamDescription()
        return nameError.value.isBlank() && descriptionError.value.isBlank()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun isDataEqualToTeam(team: Team): Boolean {
        return name.value == team.name &&
                description.value == team.description &&
                category.value == team.category &&
                image.value == team.image &&
                color.value == team.color &&
                members.value == team.members
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun areAllFieldsEmpty(): Boolean {
        return name.value.isEmpty() &&
                description.value.isEmpty() &&
                category.value.isEmpty() &&
                image.value==null &&
                members.value.isEmpty()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun resetFields(){
        name.value = ""
        color.value = colors_2[Random.nextInt(colors_2.size)]
        image.value = null
        description.value = ""
        members.value = listOf()
        category.value = ""
        state.value = TeamState.Default
    }

}
@RequiresApi(Build.VERSION_CODES.Q)

class NewTeamViewModel(model: TeamManagementModel) : BaseTeamViewModel(model) {

    var teamId: MutableState<String> = mutableStateOf("")
        private set

    fun setTeamIdValue(value: String){
        teamId.value = value
    }

    fun addNewTeam(){
        val teamId = model.getNewId()
        val team = Team(teamId,
            name = (name.value),
            color = (color.value),
            image = (image.value),
            description = (description.value),
            members = (members.value),
            category = (category.value),
            creation_date = creation_date,
            state = (state.value),
            invitation_link = (invitation_link.value))
        model.addNewTeam(team)
        resetFields()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun setNewTeamDialog(value: Boolean) {
        if(value == false) {
            resetFields()
        }
        model.setNewTeamDialog(value)
    }

    fun addTeam(curr_profile: PersonModel)  {
        val teamModel = TeamModel(
            teamId.value,
            name.value,
            colorToString(color.value),
            image.value.toString(),
            description.value,
            category.value,
            creation_date,
            invitation_link.value,
            )
        Log.d("link", invitation_link.value)
        val teamPersonList = members.value.map { TeamPersonModel(it.id,
            teamId.value, it.profile.id, it.role.toString()) }.toList()

        viewModelScope.launch {
            model.addTeam(teamModel).collect { result ->
                if (result.isNotNull()) {
                    Log.d(ContentValues.TAG, "Team added successfully")
                    addChat(result!!, curr_profile, teamPersonList)
                } else {
                    Log.w(ContentValues.TAG, "Error creating team")
                }
            }
        }

        for (teamPerson in teamPersonList) {
            viewModelScope.launch {
                model.addTeamPerson(teamPerson).collect { result ->
                    if (result.isNotEmpty()) {
                        Log.d(ContentValues.TAG, "TeamPerson added successfully")
                    } else {
                        Log.w(ContentValues.TAG, "Error adding teamPerson")
                    }
                }
            }
        }
        resetFields()
    }


    fun createChat(chat: ChatModel) = model.createChat(chat)


    fun addMessage(message: MessageModel) = model.addMessage(message)

    fun sendMessage(message: MessageModel) {
        viewModelScope.launch {
            addMessage(message).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "assignes added successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating task")
                }
            }
        }
    }

    fun addChat(team: TeamModel, curr_profile: PersonModel, teamPersonList:List<TeamPersonModel>){
        val members = mutableListOf<String>()
        teamPersonList.forEach {
            members.add(it.personId)
        }
        val message = MessageModel(
            message = "",
            id = UUID.randomUUID().toString(),
            senderId = curr_profile.id,
            chatId = UUID.randomUUID().toString(),
            readBy = listOf(curr_profile.id)
        )
        sendMessage(message)

        val chat = ChatModel(
            id = message.chatId,
            members = members.toList(),
            name = team.name,
            teamId = team.id,
            lastMessageId = message.id,
            lastModification = message.dateTime
        )

        viewModelScope.launch {
            createChat(chat).collect{ result ->
                if(result.isNotNull()){
                    Log.d(ContentValues.TAG, "Chat created successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error creating chat")
                }
            }
        }
    }

}
