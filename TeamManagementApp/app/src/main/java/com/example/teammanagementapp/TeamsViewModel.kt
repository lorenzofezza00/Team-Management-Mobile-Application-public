package com.example.teammanagementapp

import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.teammanagementapp.models.PersonModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.StateFlow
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
    var invitation_link: String = ("https://example.com/invite")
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

    val curr_profile: StateFlow<PersonModel> = model.curr_profile

    val teams = model.teams

    fun setTeams(value: List<Team>) = model.setTeams(value)

    var newTeamDialog = model.newTeamDialog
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
    fun setCurrPriofileByMail(profiles: List<PersonModel>, mail: String) = model.setCurrPriofileByMail(profiles, mail)
}