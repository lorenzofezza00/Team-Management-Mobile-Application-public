package com.example.teammanagementapp

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.yml.charts.common.extensions.isNotNull
import com.example.teammanagementapp.models.ChatModel
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

val colors = listOf(
    Color(0xFFDB4437),
    Color(0xFF0F9D58),
    Color(0xFF4285F4),
    Color(0xFFF4B400),
    Color(0xFFEA4335),
    Color(0xFF34A853)
)

interface Displayable {
    var name: String
    var image: Uri?
    var color: Color
}

class Profile constructor(
    var id: String,
    override var name: String = ("Profile ${id}"),
    override var color: Color = (colors[Random.nextInt(colors.size)]),
    override var image: Uri? = (null)
) : Displayable

data class Member constructor (
    val id: String,
    val profile: Profile = Profile("WbuJukWBbRGFOFOOkdP1"),
    var role: Role = (Role.Observer),
)

enum class TeamState{
    Default,
    Expanded,
    Edit,
    Removed,
}

enum class Role(val displayName: String) {
    ProjectManager("Project Manager"),
    Developer("Developer"),
    Observer("Observer");

    override fun toString(): String {
        return displayName
    }
    companion object {
        fun fromDisplayName(displayName: String): Role {
            return values().find { it.displayName == displayName }?: Role.Observer
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
data class Team constructor(
    var id: String,
    override var name: String = ("Default Name"),
    override var color: Color = (colors[Random.nextInt(colors.size)]),
    override var image: Uri? = (null),
    var description: String = ("Default Description"),
    var category: String = (""),
    var members: List<Member> = (listOf()),
    var creation_date: Timestamp = Timestamp.now(),
    var state: TeamState = (TeamState.Default),
    var invitation_link: String
) : Displayable


fun stringToColor(colorString: String): Color {
    val colorValue = colorString.removePrefix("0x")
    Log.d("color", colorString)
    val colorInt = colorValue.toLong(16).toInt()
    return Color(colorInt)
}

fun colorToString(color: Color): String{
    return "0x" + color.value.toString(16).substring(0, 8).uppercase()
}

class TeamsViewModel(val model: TeamManagementModel) : ViewModel() {
    /*val curr_member: Member = Member(
        "ucewuc",
        model.curr_profile,
        Role.ProjectManager
    )*/

    val chats : Flow<List<ChatModel>> = model.getChats()
    val curr_profile: StateFlow<PersonModel> = model.curr_profile

    val teams = model.teams
    val people = model.getPersons()


    fun setTeams(value: List<Team>) = model.setTeams(value)

    var newTeamDialog = model.newTeamDialog

    var joinTeamDialog = model.joinTeamDialog

    var qrDialog: MutableState<String?> = mutableStateOf(null)
        private set

    fun setQrDialogValue(value: String?){
        qrDialog.value = value
    }

    private var hasDialogBeenShown by mutableStateOf(false)

    fun setJoinTeamDialog(value: Boolean) = model.setJoinTeamDialog(value)
    fun checkAndShowDialogIfNeeded(id: String?) {
        if (id != null && !hasDialogBeenShown) {
            setJoinTeamDialog(true)
            hasDialogBeenShown = true
        }
    }

    fun getNewId() = model.getNewId()
    @RequiresApi(Build.VERSION_CODES.O)
    fun addNewTeam(value: Team) = model.addNewTeam(value)
    @RequiresApi(Build.VERSION_CODES.O)
    fun removeTeam(id: String) = model.removeTeam(id)

    fun setTeamState(id: String, value: TeamState) = model.setTeamState(id, value)

    fun setNewTeamDialog(value: Boolean) = model.setNewTeamDialog(value)
    fun getTeams() = model.getTeams()
    fun getTeamPerson() = model.getTeamPerson()

    fun getPerson() = model.getPersons()
    fun setCurrProfile(profiles: List<PersonModel>, id: String) = model.setCurrPriofile(profiles, id)

    fun updateChat(chat: ChatModel) = model.updateChat(chat)


    fun updateChatMembers(chat: ChatModel, teamPerson:TeamPersonModel){
        val members = mutableListOf<String>()
        chat.members.forEach {
            members.add(it)
        }
        members.add(teamPerson.personId)

        val updatedChat = ChatModel(
            id = chat.id,
            members = members,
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

    fun joinTeam(teamId: String, personId: String, chat: ChatModel?) {
        val teamPersonId = UUID.randomUUID().toString()
        val teamPerson = TeamPersonModel(id = teamPersonId, personId = personId, teamId = teamId, role = Role.ProjectManager.name)

        viewModelScope.launch {
            model.addTeamPerson(teamPerson).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "TeamPerson successfully added")
                    if (chat != null) {
                        updateChatMembers(chat, teamPerson)
                    }
                } else {
                    Log.w(ContentValues.TAG, "Error adding teamPerson")
                }
            }
        }

    }

    fun deleteTeam(id: String) {

        viewModelScope.launch {
            model.deleteTeam(id).collect { result ->
                if (result.isNotNull()) {
                    Log.d(ContentValues.TAG, "Team demoved successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error removing team")
                }
            }
        }

    }

    fun deleteChat(id: String) {

        viewModelScope.launch {
            model.deleteChat(id).collect { result ->
                if (result.isNotNull()) {
                    Log.d(ContentValues.TAG, "Chat demoved successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error removing team")
                }
            }
        }

    }
    fun deleteTeamPerson(id: String) {

        viewModelScope.launch {
            model.deleteTeamPerson(id).collect { result ->
                if (result.isNotNull()) {
                    Log.d(ContentValues.TAG, "Team partecipant demoved successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error removing team")
                }
            }
        }

    }


    fun setCurrPriofileByMail(profiles: List<PersonModel>, mail: String) = model.setCurrPriofileByMail(profiles, mail)
}