package com.example.teammanagementapp

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Brightness1
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import co.yml.charts.common.extensions.isNotNull
import com.example.teammanagementapp.models.ChatModel
import com.example.teammanagementapp.models.MessageModel
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.util.UUID

enum class ChatLayouts {
    ChatListLayout,
    MessagingLayout
}

object DB {
    @RequiresApi(Build.VERSION_CODES.O)
    var db: LinkedHashMap<String,LinkedHashMap<String, Chat>> = linkedMapOf(
        "dario" to linkedMapOf(
            "gianmarco" to Chat(
                lastModification = LocalDateTime.of(2024, 5, 11, 16, 32),
                username = "Gianmarco",
                profileImage = 0,
                messages = mutableListOf<Message>(
                    TextMessage(
                        sender = "Dario",
                        text = "Ciao Gianmarco, non ti ho visto a lavoro oggi! Tutto bene?",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 10, 8, 30)
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Ciao! Purtroppo ho un po' di febbre.",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 35),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Spero di stare meglio domani.",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 41),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Grazie per il messaggio!",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 42),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Mi dispiace!",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 30)
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Spero di vederti domani",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 31)
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Buona serata!",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 32)
                    )
                )
            ),
            "alba" to Chat(
                lastModification = LocalDateTime.of(2024, 5, 10, 8, 30),
                username = "Alba",
                profileImage = 0,
                messages = mutableListOf<Message>(
                    TextMessage(
                        sender = "Dario",
                        text = "Ciao Alba, avrei alcune domande da farti. Posso chiamarti stasera?",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 10, 8, 30)
                    ),
                    TextMessage(
                        sender = "Alba",
                        text = "Certo, nessun problema!",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 10, 8, 30),
                        isRead = false
                    )
                )
            ),
            "Team 2" to Chat(
                lastModification = LocalDateTime.of(2024, 5, 11, 16, 32),
                username = "Team 2",
                profileImage = 0,
                isGroupChat = true,
                members = mutableMapOf(
                    "Alba" to 0,
                    "Gianmarco" to 0
                ),
                messages = mutableListOf<Message>(
                    TextMessage(
                        sender = "Alba",
                        text = "Buongiorno colleghi, ricordo la riunione di domani. Buona giornata!",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 10, 8, 30)
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Buongiorno! La riunione è programmata per le ore 16:00, corretto?",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 35),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Perdonate la domanda",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 41),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Alla scorsa riunione non ho segnato l'orario",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 42),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Alba",
                        text = "Riunione ore 16:00",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 43)
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Ottimo incontro oggi!",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 31)
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Buona serata a tutti!",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 32)
                    )
                )
            ),

            "New Team" to Chat(
                lastModification = LocalDateTime.of(2024, 5, 27, 8, 30),
                username = "New Team",
                profileImage = 0,
                isGroupChat = true,
                members = mutableMapOf(),
                messages = mutableListOf<Message>(
                    TextMessage(
                        sender = "Dario",
                        text = "",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 10, 8, 30)
                    ),
                )
            )
        ),
        "gianmarco" to linkedMapOf(
            "dario" to Chat(
                lastModification = LocalDateTime.of(2024, 5, 11, 16, 32),
                username = "Dario",
                profileImage = 0,
                messages = mutableListOf<Message>(
                    TextMessage(
                        sender = "Dario",
                        text = "Ciao Gianmarco, non ti ho visto a lavoro oggi! Tutto bene?",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 10, 8, 30),
                        isRead = true
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Ciao! Purtroppo ho un po' di febbre.",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 35)
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Spero di stare meglio domani.",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 41)
                    ),
                    TextMessage(
                        sender = "Gianmarco",
                        text = "Grazie per il messaggio!",
                        isMine = true,
                        dateTime = LocalDateTime.of(2024, 5, 11, 8, 42)
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Mi dispiace!",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 30),
                        isRead = false
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Spero di vederti domani",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 31),
                        isRead = false
                    ),
                    TextMessage(
                        sender = "Dario",
                        text = "Buona serata!",
                        isMine = false,
                        dateTime = LocalDateTime.of(2024, 5, 11, 16, 32),
                        isRead = false
                    )
                )
            )
        )
    )

    @RequiresApi(Build.VERSION_CODES.O)
    fun getUserChat(name: String): LinkedHashMap<String, Chat> {
        return LinkedHashMap(db.get(name))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getChat(owner: String, chatwith: String): Chat {
        return db.get(owner)!!.get(chatwith)!!
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun addMessage(owner: String, chatWith: String, message: TextMessage) {
        db.get(owner)?.get(chatWith)?.messages?.add(message)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun saveModification(owner: String, chatWith: String) {
        db.get(owner)!!.get(chatWith)?.lastModification = LocalDateTime.now()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun readMessages(i: Int, owner: String, chatWith: String) {
        for(j in i until db.get(owner)!!.get(chatWith)!!.messages.size) {
            db.get(owner)!!.get(chatWith)!!.messages[j].isRead = true
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createChat(owner: String, chat: Chat) {
        if(!db.containsKey(owner)) {
            db.put(owner, linkedMapOf<String, Chat>(chat.username to chat))
        }
        else
            db.get(owner)!!.put(chat.username, chat)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun chatIsPresent(owner: String, chatWith: String): Boolean {
        if(db.get(owner)?.containsKey(chatWith) == true) return true
        else return false
    }

}

open class Message(
    val sender: String,
    val isMine: Boolean,
    val dateTime: LocalDateTime,
    var isRead: Boolean,
)
class TextMessage(val text: String, sender: String, isMine: Boolean, dateTime: LocalDateTime, isRead: Boolean = true): Message(sender, isMine, dateTime, isRead)
/*
class ImageMessage(val imageUrl: String, sender: String, isMine: Boolean, dateTime: LocalDateTime, isRead: Boolean = true): Message(sender, isMine, dateTime, isRead)
class AudioMessage(val audio: MediaRecorder, sender: String, isMine: Boolean, dateTime: LocalDateTime, isRead: Boolean = true): Message(sender, isMine, dateTime, isRead)


 */

class Chat(
    var lastModification: LocalDateTime? = null,
    var username: String = "",
    var profileImage: Int = -1,
    var isGroupChat: Boolean = false,
    val members: MutableMap<String, Int> = mutableMapOf(),
    var isTemporary: Boolean = false,
    messages: MutableList<Message>
) {
    var messages: MutableList<Message> = messages
}

/*
@RequiresApi(Build.VERSION_CODES.O)
fun chargeChatList(owner: String): LinkedHashMap<String, Chat> {
    return DB.getUserChat(owner)
}

 */

@RequiresApi(Build.VERSION_CODES.O)
class ChatScreenViewModel(val model: TeamManagementModel): ViewModel() {
    var chatly by mutableStateOf(ChatLayouts.ChatListLayout)
        private set


    var teams = model.teams
    //val teams: Flow<List<TeamModel>> = model.getTeams()
    val teamPeople: Flow<List<TeamPersonModel>> = model.getTeamPersons()
    val people: Flow<List<PersonModel>> = model.getPersons()
    //val messages: StateFlow<List<MessageModel>> = model.getMessages()
    private val _messages: MutableStateFlow<List<MessageModel>> = MutableStateFlow(listOf())
    val messages: StateFlow<List<MessageModel>> get() = _messages
    val chats : Flow<List<ChatModel>> = model.getChats()

    val teamsMembers: MutableMap<String, Map<String, Member>> = mutableMapOf()
    val teamsColors: MutableMap<String, Color> = mutableMapOf()
    /*
    fun initializeTeamsColors(){
        teams.value.forEach {
            teamsColors.put(it.name, it.color)
        }
    }

     */
    /*
    private val _teamMembers: MutableStateFlow<List<PersonModel>> = MutableStateFlow(listOf())
    val teamMembers: StateFlow<List<PersonModel>> get() = _teamMembers

     */

    fun getMessageById(messageId: String) = model.getMessageById(messageId)
    fun getChatMessages(chatId: String) = model.getChatMessages(chatId)
    fun getPersonByIdChat(personId: String) = model.getPersonByIdChat(personId)
    fun addMessage(message: MessageModel) = model.addMessage(message)
    fun updateChat(chat: ChatModel) = model.updateChat(chat)
    fun readChatMessage(message: MessageModel) = model.readChatMessage(message)
    fun createChat(chat: ChatModel) = model.createChat(chat)

    fun getTeam(name: String): Team {
        teams.value.forEach { if(it.name == name) return it }
        return Team(id = "", invitation_link = "")
    }

    fun updateChatVm(message: MessageModel){
        val chat = ChatModel(
            id = chatWith.id,
            isGroupChat = chatWith.isGroupChat,
            lastModification = message.dateTime,
            lastMessageId = message.id,
            members = chatWith.members,
            name = chatWith.name,
            profileImage = chatWith.profileImage
        )
        viewModelScope.launch {
            updateChat(chat).collect{ result ->
                if(result.isNotNull()){
                    Log.d(ContentValues.TAG, "Chat updated successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating chat")
                }
            }
        }
    }

    fun completeChats(chats: List<ChatModel>) {
        teams.value.forEach {
            println("TEAMMMMMMMMMMMM ${it.name}")
            if(!existChat(it, chats)){
                addChat(it)
            }
        }
        vmInizialized = true
    }

    fun addChat(team: Team){
        val members = mutableListOf<String>()
        team.members.forEach {
            members.add(it.profile.id)
            println("MEMBERRRRRRRRRRRR ${it.profile.name}")
        }
        val message = MessageModel(
            message = "",
            id = UUID.randomUUID().toString(),
            senderId = myId,
            chatId = UUID.randomUUID().toString(),
            readBy = listOf(myId)
        )
        sendMessage(message)

        val chat = ChatModel(
            id = message.chatId,
            members = members.toList(),
            name = team.name,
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

    fun existChat(team: Team, chats: List<ChatModel>): Boolean {
        chats.filter { it.members.contains(myId) }.forEach {
            println("CHATTTTTTTTTTTT ${it.name}")
            if (it.name == team.name)
                return true
        }
        return false
    }

    private suspend fun getMessages(chatId: String) {
        viewModelScope.launch {
            getChatMessages(chatId).collect {
                _messages.value = it
            }
        }
    }


    /*
        fun getTeams() = model.getTeams()
        fun getTeamPersons() = model.getTeamPersons()
        fun getPersons() = model.getPersons()

     */





    var title: String = "Messages"
    var imageTopBar: MutableState<Int> = mutableStateOf(0)

    var vmInizialized: Boolean = false

    var chatList by mutableStateOf<LinkedHashMap<String, Chat>>(LinkedHashMap())
    var otherUsers: MutableMap<String, Int/*String*/> = mutableMapOf()

    var myImage: Int = 0//""
    //var myUsername: String = "1"//"dario"
    var myId: String = model.curr_profile.value.id
    val myName: String = model.curr_profile.value.name
    val myColor: String = model.curr_profile.value.color

    var curr_profile = model.curr_profile

    fun getPersonalImage(): Uri? {
        teams.value.get(0).members.forEach { if(it.profile.id == myId) return it.profile.image }
        return null
    }



    var chatWith by mutableStateOf<ChatModel>(ChatModel())
    //var chatWith by mutableStateOf<Chat>(Chat(messages = mutableListOf()))

    var messagesToVisualize by mutableStateOf<List<Message>>(emptyList())

    val searchedChat = mutableStateOf("")

    var showSuggestions = mutableStateOf(false)
    var suggestedUsers =  mutableStateOf(listOf<Member/*String*/>())

    var inputValue =  mutableStateOf("")

    fun setChatMyUsername(name: String) {
        myId = name
    }

    fun setChatMyImage(image: Int) {
        myImage = image
    }

    fun setChatImageTopBar(image: Int) {
        imageTopBar.value = image
    }

    fun setMessagingLayout(chat: ChatModel/*Chat*/) {
        this.title = chat.name//chat.username
        //this.imageTopBar.value = chat.profileImage
        this.chatWith = chat
        this.chatly = ChatLayouts.MessagingLayout

        //getMessages(chat.id)
        viewModelScope.launch {
            getChatMessages(chat.id).collect {
                _messages.value = it
            }
        }

        teamsMembers.clear()

        teams.value.forEach {
            val map: MutableMap<String, Member> = mutableMapOf()
            it.members.forEach {
                map.put(it.profile.id, it)
            }
            teamsMembers.put(it.name, map)
        }

        //this.messagesToVisualize = chat.messages
    }

    fun setChatListLayout(){
        this.title = "Chat"
        this.imageTopBar.value = myImage
        this.chatWith = ChatModel()//Chat(messages = mutableListOf())
        searchedChat.value = ""
        this.chatly = ChatLayouts.ChatListLayout
    }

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

    fun readMessages(message: MessageModel) {

            val list = message.readBy + myId
        list.forEach { println("SENDERRRRRRRRRR ${it}") }
                var m = MessageModel(
                    id = message.id,
                    senderId = message.senderId,
                    chatId = message.chatId,
                    message = message.message,
                    dateTime = message.dateTime,
                    readBy = list

                )
                viewModelScope.launch {
                    readChatMessage(m).collect{  result ->
                        if(result.isNotNull()){
                            Log.d(ContentValues.TAG, "Message read successfully")
                        } else {
                            Log.w(ContentValues.TAG, "Error reading message")
                        }

                    }
                }



        /*
        DB.readMessages(i, myUsername, chatWith.username)
        for(j in i until chatWith.messages.size) {
            chatWith.messages[j].isRead = true
            chatList.get(chatWith.username)!!.messages[j].isRead = true
        }

         */
    }

    fun updateChats(teams: List<ChatTeams>) {
        var cnt: Int = 0
        println("updatinggggggggggggggggggg")
        teams.forEach { team ->

            if(!chatList.containsKey(team.name)) {
                cnt++
                DB.createChat(myId, Chat(
                    username = team.name,
                    profileImage = team.image,
                    isGroupChat = true,
                    members = team.members,
                    lastModification = LocalDateTime.now(),
                    messages = mutableListOf(
                        TextMessage(
                            dateTime = LocalDateTime.now(),
                            isMine = true,
                            sender = "",
                            text = ""
                        )
                    )
                ))
            }
            otherUsers.putAll(team.members.filterNot { chatList.containsKey(it.key) })

        }

        if(cnt != 0)
            chatList = chargeChatList("dario")


    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun chargeChatList(owner: String): LinkedHashMap<String, Chat> {
        return DB.getUserChat(owner)
    }

    @Composable
    fun inizializeChatScreen(teamsModel: List<Team>){




        setChatMyUsername("dario")
        setChatMyImage(0)
        setChatImageTopBar(0)


        val newTeams = teamsModel.map { ChatTeams(
            it.name,
            0,
            it.members.map {
                    x ->
                x.profile.name to 0
            }.toMap().toMutableMap()
        )}

        chatList = chargeChatList("dario")
        updateChats(newTeams)


        vmInizialized = true
    }

}

@Composable
@RequiresApi(Build.VERSION_CODES.O)
fun ChatBackIcon(vmChat: ChatScreenViewModel) {
    IconButton(onClick = { vmChat.setChatListLayout() }) {
        Icon(imageVector = Icons.Default.ArrowBackIos,
            contentDescription = "Calendar",
            modifier = Modifier
                .size(48.dp)
                .padding(start = 16.dp),
            tint = Color.Black
        )
    }
}

class ChatTeams(val name: String, val image: Int/*val image: String*/, val members: MutableMap<String, Int/*String*/>)

@Composable
fun LoadChatScreen(
    vmChat: ChatScreenViewModel,
    vm: TeamsViewModel = viewModel(factory = Factory(LocalContext.current))
) {

    val dbTeams by vm.getTeams().collectAsState(initial = listOf())
    val dbTeamPerson by vm.getTeamPerson().collectAsState(initial = listOf())
    val dbPerson by vm.getPerson().collectAsState(initial = listOf())

    LaunchedEffect(dbTeams, dbTeamPerson, dbPerson) {
        val filteredTeamPersons = dbTeamPerson.filter { it.personId == vm.curr_profile.value.id }
        Log.d("person", filteredTeamPersons.toString())
        val teamIds = filteredTeamPersons.map { it.teamId }
        val teamsWithSpecificTeamPerson = dbTeams.filter { teamIds.contains(it.id) }
        val teamsWithMembersAndRoles = teamsWithSpecificTeamPerson.map { team ->
            val teamMembers = dbTeamPerson.filter { it.teamId == team.id }
            val membersWithRoles = teamMembers.mapNotNull { teamPerson ->
                dbPerson.find { it.id == teamPerson.personId }?.let { person ->
                    Pair(teamPerson, person)
                }
            }
            team to membersWithRoles
        }
        Log.d("team", teamsWithMembersAndRoles.toString())
        val tts = teamsWithMembersAndRoles.map {
            Team(id = it.first.id,
                name = it.first.name,
                description = it.first.description,
                category = it.first.category,
                color = stringToColor(it.first.color),
                image = null,
                invitation_link = it.first.invitation_link,
                creation_date = it.first.creation_date,
                state = TeamState.Default,
                members = it.second.map {
                    Member(
                        it.first.id,
                        Profile(
                            it.second.id,
                            it.second.nickName,
                            stringToColor(it.second.color),
                            null
                        ),
                        //Role.valueOf(it.first.role)
                        Role.fromDisplayName(it.first.role)
                    )
                }.toSet().toList()
            )
        }.toList()

        vm.setTeams(tts)
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatScreen(vmChat: ChatScreenViewModel//, teams: List<Team>
    //vm: TeamsViewModel = viewModel(factory = Factory(LocalContext.current))
               /*= viewModel(factory = Factory(LocalContext.current))*/){

    /*
    val teams by vmChat.teams.collectAsState(initial = listOf())
    val teamPeople by vmChat.teamPeople.collectAsState(initial = listOf())
    val people by vmChat.people.collectAsState(initial = listOf())
    val messages by vmChat.messages.collectAsState(initial = listOf())

     */



    //if(vmChat.teams.value.isNotEmpty()) {
    println("CREOOOOOOOOOO")
    Column(
        modifier = Modifier
            //.fillMaxSize()
            .background(
                if (vmChat.chatly == ChatLayouts.ChatListLayout) Color(0xFFEEEEEE)
                else Color.White
            )
    ) {
        if (vmChat.chatly == ChatLayouts.ChatListLayout) {
            searchBar(vmChat.searchedChat)
            ChatList(vmChat)
        } else if (vmChat.chatly == ChatLayouts.MessagingLayout) {
            Messaging(vmChat)
        }

    }
    //}
}


@Composable
fun ProfileImage(imageUri: Int, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(imageUri),
        contentDescription = "",
        modifier = modifier
            .clip(CircleShape)
            .size(40.dp),
        contentScale = ContentScale.Crop
    )
}


@Composable
fun ProfileImages(modifier: Modifier = Modifier, color: Color, name: String) {
    BoxWithConstraints(modifier = modifier
        .background(
            color = color,
            shape = CircleShape
        ),
        contentAlignment = Alignment.Center
    ){
        val fontSize = (maxWidth.value / 2).sp
        Text(text = name
            .takeIf { it.isNotEmpty() }
            ?.first()?.uppercase() ?: "", color = Color.White,
            fontSize = fontSize)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatTopBar(vmChat: ChatScreenViewModel) {

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ){
            Icon(
                imageVector = Icons.Default.ArrowBackIos,
                modifier = Modifier
                    .size(48.dp)
                    .padding(start = 16.dp)
                    .clickable { vmChat.setChatListLayout() },
                contentDescription = "back"
            )
            Text(
                text = vmChat.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
            //ProfileImage(imageUri = vmChat.imageTopBar.value, modifier = Modifier.padding(end = 16.dp))
        }
    }
}

@Composable
fun searchBar(query: MutableState<String>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .padding(16.dp)
                .height(40.dp)
                .width(240.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    modifier = Modifier.padding(start = 8.dp),
                    contentDescription = "Search"
                )
                BasicTextField(
                    value = query.value,
                    onValueChange = { value ->
                        query.value = value
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                    decorationBox = { innerTextField ->
                        if (query.value.isEmpty()) {
                            Text(text = "Search...", color = Color.LightGray)
                        }
                        innerTextField()
                    }
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    modifier = Modifier
                        .clickable { query.value = "" }
                        .padding(end = 8.dp),
                    contentDescription = "Delete Searched Chat"
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatList(vmChat: ChatScreenViewModel) {
    val chats by vmChat.chats.collectAsState(initial = listOf())
    //vmChat.initializeTeamsColors()

    chats.forEach { println("IDDDDDDDDDDDDDD (${it.name})") }

    if(chats.size != 0){
        if (!vmChat.vmInizialized) {
            vmChat.completeChats(chats)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(chats.filter {
                it.name.lowercase().contains(vmChat.searchedChat.value.lowercase())
                        && it.members.contains(vmChat.myId)
            }.sortedByDescending { it.lastModification }) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center
                ) {
                    ChatCard(vmChat, it)
                }
            }
            /*
            itemsIndexed(vmChat.chatList.toList().filter {
                it.first.lowercase().contains(vmChat.searchedChat.value.lowercase())
            }.sortedByDescending { it.second.lastModification }
            ) { name, chat ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center
                ) {
                    ChatCard(vmChat, chat.second)
                }
            }

             */

            /* DA METTERE
            if(vmChat.searchedChat.value != ""){
                items(vmChat.otherUsers.toList().filter {
                    it.first.lowercase().contains(vmChat.searchedChat.value.lowercase())
                }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        ChatCard(
                            vmChat = vmChat,
                            chat = Chat(
                                username = it.first,
                                profileImage = it.second,
                                isTemporary = true,
                                messages = mutableListOf(TextMessage(
                                    text = "",
                                    dateTime = LocalDateTime.now(),
                                    isMine = true,
                                    sender = it.first
                                ))
                            )
                        )
                    }
                }
            }
            */
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatCard(vmChat: ChatScreenViewModel, chat: ChatModel/*chat: Chat*/) {

    /*
    var color: Color = Color.Red
    when(chat.username){
        "gianmarco" -> color = Color(0xFFDB4437)
        "alba" -> color = Color(0xFF34A853)
        "Team 2" -> color = Color(0xFF4285F4)
        "Team 3" -> color = Color(0xFF0F9D58)
        "New Team" -> color = Color(0xFFEA4335)
    }

     */
    println("LASTTTTTTTTTTTTTTTT ${chat.lastMessageId}")

    val lastMessage by vmChat.getMessageById(chat.lastMessageId).collectAsState(initial = MessageModel())

    if(lastMessage.chatId != ""){
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(80.dp)
                .fillMaxWidth()
                .clickable {
                    vmChat.setMessagingLayout(chat)
                },
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val team = vmChat.getTeam(chat.name)

                IconButton(onClick = { /*TODO*/ }) {
                    ImagePic(
                        team,//Profile("x", chat.name, Color.Red, null),
                        modifier = Modifier.size(128.dp)
                    )
                }
                //ProfileImage(imageUri = chat.profileImage, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = chat.name,//chat.username,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )


                        Text(
                            /*
                            text = if (!chat.isTemporary) chat.messages.last().dateTime.format(
                                DateTimeFormatter.ofPattern("HH:mm")
                            ) else "",

                             */
                            text = timestampToLocalDateTime(lastMessage.dateTime).format(
                                DateTimeFormatter.ofPattern("HH:mm")
                            ),
                            color = if (lastMessage.readBy.isEmpty()) Color.White
                            else {
                                if (!isReadMessage(lastMessage, vmChat)) Color.Blue
                                else Color.Unspecified
                            }
                        )


                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = lastMessage.message,
                            /*
                            when (chat.messages.lastOrNull()) {
                                is TextMessage -> (chat.messages.lastOrNull() as TextMessage).text
                                is ImageMessage -> ""
                                is AudioMessage -> ""
                                else -> ""
                            },

                             */
                            fontWeight = if (/*!chat.messages.lastOrNull()?.isRead!!*/
                                (lastMessage.senderId != vmChat.myId) &&
                                (!lastMessage.readBy.contains(vmChat.myId))
                            ) FontWeight.Bold
                            else FontWeight.Normal,
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.Brightness1,
                            modifier = Modifier
                                .size(30.dp)
                                .padding(end = 12.dp),
                            contentDescription = "New Messages",
                            tint = if (/*!chat.messages[chat.messages.size - 1].isRead*/
                                (lastMessage.senderId != vmChat.myId) &&
                                (!lastMessage.readBy.contains(vmChat.myId))
                                && lastMessage.readBy.isNotEmpty()
                            ) Color.Blue
                            else Color.White
                        )
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Messaging(vmChat: ChatScreenViewModel){

    val messages by vmChat.messages.collectAsState()


    /*
    val membersTeamPerson = teamPeople.filter { member -> member.teamId == vmChat.chatWith.teamId }
    val membersPerson: MutableList<PersonModel> = mutableListOf()//= listOf<PersonModel>()
    membersTeamPerson.forEach {
        membersPerson.add(people.filter { person -> person.id == it.personId }.first())
    }

     */

    //membersTeamPerson.forEach { println("PEOPLEEEEEEEEEEEEE ${it.id}") }

    //val messages by vmChat.getChatMessages(vmChat.chatWith.id).collectAsState(initial = listOf())
    //val messages by vmChat.messages.collectAsState(initial = listOf())

    if(messages.size != 0){
        val listState = rememberLazyListState(messages.size)

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                listState.scrollToItem(messages.size - 1)
            }
        }


        //val listState = rememberLazyListState(pointerToLast)//(messages.size)

        //val listState = rememberLazyListState(vmChat.chatWith.messages.size)

        Column(
            modifier = Modifier
            //.fillMaxSize()
            //.padding(bottom = bottomPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f),
                //.fillMaxSize()
                state = listState//rememberLazyListState(vmChat.chatWith.messages.size - 1)
            ) {

                // ERA ITEMSINDEXED (I, MESSAGE ->) CON MESSAGES TRA PARENTESI
                items(
                    /*messages!!.toList()*/
                    /*vmChat.messagesToVisualize*/
                    messages.size//.sortedBy { it.dateTime }
                ) { i ->


                    if (i == 0) ChatInfo(vmChat)


                    if (checkIfNewDay(
                            i,
                            vmChat,
                            messages
                        ) && (messages[i].message != ""/*message is TextMessage && message.text != ""*/)
                    )
                        DayLabel(messages[i])

                    if (checkIfUnRead(i, vmChat, messages)
                        && (messages[i].message != ""/*message is TextMessage && message.text != ""*/)
                    ) {
                        NewMessages(messages.size - i/*vmChat.chatWith.messages.size - i*/)
                        for(j in i until messages.size) {
                            if(messages[j].senderId != vmChat.myId)
                                vmChat.readMessages(messages[j])
                        }

                    }



                    Box {
                        if (/*!message.isMine*/messages[i].senderId != vmChat.myId && checkIfNewSender(
                                i,
                                vmChat,
                                messages
                            )
                        )
                            SenderInfo(i, vmChat, messages)
                        if (messages[i].message != ""/*message is TextMessage && message.text != ""*/)
                            MessageCard(messages[i], i, vmChat, messages)
                    }


                }
            }
            MessageInput(vmChat = vmChat, listState = listState)

        }
    }

}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatInfo(vmChat: ChatScreenViewModel){
    /*
    var color: Color = Color.Red
    when(vmChat.chatWith.username){
        "gianmarco" -> color = Color(0xFFDB4437)
        "alba" -> color = Color(0xFF34A853)
        "Team 2" -> color = Color(0xFF4285F4)
        "Team 3" -> color = Color(0xFF0F9D58)
        "New Team" -> color = Color(0xFFEA4335)
    }

     */

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ){
        IconButton(onClick = { /*TODO*/ }){
            val team = vmChat.getTeam(vmChat.chatWith.name)
            ImagePic(
                team,//Profile("x", vmChat.chatWith.name, Color.Red, null),
                modifier = Modifier.size(128.dp)
            )
        }
        //ProfileImage(imageUri = vmChat.chatWith.profileImage, modifier = Modifier.size(56.dp))
        Column(
            modifier = Modifier.padding(start = 16.dp)
        ){
            Text(
                text = vmChat.chatWith.name,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
            Text(
                text = if(vmChat.chatWith.isGroupChat) printMemberList(vmChat/*vmChat.chatWith.members.keys*/) else "",
                fontSize = 14.sp
            )
        }
    }
}


//DA CORREGGERE CON PERSONA CHE INVIA
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SenderInfo(i: Int, vmChat: ChatScreenViewModel, messages: List<MessageModel>) {
    /*
    var color: Color = Color.Red
    when(vmChat.chatWith.messages[i].sender){
        "gianmarco" -> color = Color(0xFFDB4437)
        "alba" -> color = Color(0xFF34A853)
        "Team 2" -> color = Color(0xFF4285F4)
        "Team 3" -> color = Color(0xFF0F9D58)
        "New Team" -> color = Color(0xFFEA4335)
    }

     */
    val profile = vmChat.teamsMembers.get(vmChat.chatWith.name)!!.get(messages[i].senderId)!!.profile

    Box(modifier = Modifier.padding(start = 16.dp, top = 16.dp)) {
        Row {
            IconButton(onClick = { /*TODO*/ }){
                //DA CORREGGERE CON NOME PERSONA CHE INVIA
                ImagePic(
                    profile,
                    //Profile("x", profile?.name ?: ""/*messages[i].senderId*/,
                     //   profile?.color ?: Color.Unspecified, null),
                    modifier = Modifier.size(128.dp)
                )
            }
            /*
            ProfileImage(
                imageUri = (if(vmChat.chatWith.isGroupChat) vmChat.chatWith.members[vmChat.chatWith.messages[i].sender]
                else vmChat.chatWith.profileImage)!!,
                modifier = Modifier.size(48.dp)
            )

             */
            Text(
                text = profile?.name ?: "",//"Dario",//vmChat.chatWith.messages[i].sender,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}



@Composable
fun printMemberList(/*list: List<String>*/ /*MutableSet<String>*/ vmChat: ChatScreenViewModel): String{
    var stringList: String = ""

    /*
    val teamPeople by vmChat.getTeamPersonChat(vmChat.chatWith.id).collectAsState(initial = listOf())
    teamPeople.forEachIndexed { i, person ->
        stringList = stringList + person.
    }

     */

    val size = vmChat.teamsMembers.get(vmChat.chatWith.name)!!.size

    vmChat.teamsMembers.get(vmChat.chatWith.name)!!.values.forEachIndexed { idx, member ->
        if(member.profile.id == vmChat.myId)
            stringList = stringList + "You"
        else
            stringList = stringList + member.profile.name
        if(idx < size -1)
            stringList = stringList + ", "
    }

    /*
        vmChat.chatWith.members.forEachIndexed { id, personId ->
            stringList = stringList + personId + ", "



            if(id < vmChat.chatWith.members.size-1)
                stringList = stringList + ", "
        }

     */






    //list.forEach{stringList = stringList + it + " "}
    return stringList
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DayLabel(message: MessageModel/*Message*/) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ){
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(Color(0xFFF0F8FF))
        ) {
            Text(
                text = if(timestampToLocalDateTime(message.dateTime).toLocalDate() == LocalDate.now()) "Today"
                else if(timestampToLocalDateTime(message.dateTime).toLocalDate() == LocalDate.now().minusDays(1)) "Yesterday"
                else
                /*message.dateTime.format(DateTimeFormatter.ofPattern("dd MMM")),*/
                    timestampToLocalDateTime(message.dateTime).format(DateTimeFormatter.ofPattern("dd MMM")),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}



@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MessageCard(message: MessageModel/*Message*/, i: Int, vmChat: ChatScreenViewModel, messages: List<MessageModel>) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = when {
            /*message.isMine*/message.senderId == vmChat.myId -> Alignment.End
            else -> Alignment.Start
        }
    ) {

        Card(
            modifier = if(checkIfNewSender(i, vmChat, messages) && messages[i].senderId != vmChat.myId/*!vmChat.chatWith.messages[i].isMine*/) Modifier
                .widthIn(max = 340.dp)
                .padding(start = 64.dp, top = 44.dp)
            else Modifier
                .widthIn(max = 340.dp)
                .padding(start = 64.dp),
            shape = getMessageShape(i, vmChat, message, messages),
            colors = if (message.senderId == vmChat.myId/*message.isMine*/) CardDefaults.cardColors(Color.Blue)
            else CardDefaults.cardColors(Color(0xFFF0F8FF)),
        ) {
            Text(
                modifier = Modifier.padding(8.dp),
                text = message.message,/*if (message is TextMessage) {
                    message.text
                } else "",
                */
                fontSize = 16.sp,
                color = if (message.senderId == vmChat.myId/*message.isMine*/) Color.White else Color.Black,
            )
        }

        if (checkIfLastMessage(i, vmChat, messages)) {
            Text(
                text = timestampToLocalDateTime(message.dateTime).format(DateTimeFormatter.ofPattern("hh:mm a")),
                fontSize = 12.sp,
                modifier = if (message.senderId == vmChat.myId/*message.isMine*/) Modifier.padding(end = 4.dp, top = 4.dp)
                else Modifier.padding(start = 64.dp, top = 4.dp)
            )
        }
    }
}


@Composable
fun NewMessages(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x80CCCCCC)),
        //.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = if(count == 1) "${count} New Message" else "${count} New Messages",
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun checkIfNewSender(i: Int, vmChat: ChatScreenViewModel, messages: List<MessageModel>): Boolean {
    if(i == 0 ||
        //(vmChat.chatWith.messages[i-1].sender != vmChat.chatWith.messages[i].sender))
        (messages[i-1].senderId != messages[i].senderId))
        return true
    else return false
}

fun isReadMessage(message: MessageModel, vmChat: ChatScreenViewModel): Boolean {
    if(//(message.senderId != vmChat.myUsername) &&
        (message.readBy.contains(vmChat.myId))
    ) return true
    else return false

}

fun timestampToLocalDateTime(timestamp: Timestamp): LocalDateTime {
    //return LocalDateTime.ofEpochSecond(timestamp.seconds, timestamp.nanoseconds, ZoneOffset.UTC)
    return timestamp.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
}

@RequiresApi(Build.VERSION_CODES.O)
fun checkIfUnRead(i: Int, vmChat: ChatScreenViewModel, messages: List<MessageModel>): Boolean {
    if((i == 0 && !isReadMessage(messages[i], vmChat)/*!vmChat.chatWith.messages[i].isRead*/) // Se il primo messaggio è non letto
        || (i != 0
                && (isReadMessage(messages[i-1], vmChat) && !isReadMessage(messages[i], vmChat))
                /*
                    && vmChat.chatWith.messages[i].sender == vmChat.chatWith.username
                    && vmChat.chatWith.messages[i-1].sender == vmChat.myUsername//"You"
                    && !vmChat.chatWith.messages[i].isRead

                 */
                )
    ) return true
    else return false
}

@RequiresApi(Build.VERSION_CODES.O)
fun checkIfNewDay(i: Int, vmChat: ChatScreenViewModel, messages: List<MessageModel>): Boolean {
    if(i == 0 ||
        (i != 0 &&
                /*vmChat.chatWith.messages[i].dateTime.toLocalDate() != vmChat.chatWith.messages[i-1].dateTime.toLocalDate()*/
                //messages[i].dateTime.toDate() != messages[i-1].dateTime.toDate()
                timestampToLocalDateTime(messages[i].dateTime).toLocalDate() != timestampToLocalDateTime(messages[i-1].dateTime).toLocalDate()
                )
    ) return true
    else return false
}

@RequiresApi(Build.VERSION_CODES.O)
fun checkIfLastMessage(i: Int, vmChat: ChatScreenViewModel, messages: List<MessageModel>): Boolean {
    if(i == 0 && messages.size == 1/*vmChat.chatWith.messages.size == 1*/)
        return true
    if((i == 0 && (messages[i].senderId != messages[i+1].senderId) && messages.size != 1) // Se è primo e unico messaggio ma dopo ci sono altri messaggi
        || (i == messages.size - 1) // Se è ultimo messaggio
        || (timestampToLocalDateTime(messages[i].dateTime).toLocalDate() != timestampToLocalDateTime(messages[i+1].dateTime).toLocalDate()) // Se hanno date diverse
        || (messages[i].senderId == messages[i+1].senderId && (Duration.between(timestampToLocalDateTime(messages[i].dateTime), timestampToLocalDateTime(messages[i+1].dateTime)).toMinutes() > 5)) // Se il prossimo messaggio è stato inviato 5 minuti dopo questo
        || (i != 0 && ((messages[i].senderId != messages[i-1].senderId) &&
                (messages[i].senderId != messages[i+1].senderId)) // Se è l'unico messaggio mandato da me
                ||
                ((messages[i].senderId == messages[i-1].senderId) &&
                        (messages[i].senderId != messages[i+1].senderId))) // Se è l'ultimo messaggio mandato da me
    ) {
        return true
    }
    else return false
    /*
    if((i == 0 && (vmChat.chatWith.messages[i].sender != vmChat.chatWith.messages[i+1].sender) && vmChat.chatWith.messages.size != 1) // Se è primo e unico messaggio ma dopo ci sono altri messaggi
        || (i == vmChat.chatWith.messages.size - 1) // Se è ultimo messaggio
        || (vmChat.chatWith.messages[i].dateTime.toLocalDate() != vmChat.chatWith.messages[i+1].dateTime.toLocalDate()) // Se hanno date diverse
        || (vmChat.chatWith.messages[i].sender == vmChat.chatWith.messages[i+1].sender && (Duration.between(vmChat.chatWith.messages[i].dateTime, vmChat.chatWith.messages[i+1].dateTime).toMinutes() > 5)) // Se il prossimo messaggio è stato inviato 5 minuti dopo questo
        || (i != 0 && ((vmChat.chatWith.messages[i].sender != vmChat.chatWith.messages[i-1].sender) &&
                (vmChat.chatWith.messages[i].sender != vmChat.chatWith.messages[i+1].sender)) // Se è l'unico messaggio mandato da me
                ||
                ((vmChat.chatWith.messages[i].sender == vmChat.chatWith.messages[i-1].sender) &&
                        (vmChat.chatWith.messages[i].sender != vmChat.chatWith.messages[i+1].sender))) // Se è l'ultimo messaggio mandato da me
    ) {
        return true
    }
    else return false

     */
}

@RequiresApi(Build.VERSION_CODES.O)
fun getMessageShape(i: Int, vmChat: ChatScreenViewModel, message: MessageModel, messages: List<MessageModel>/*message: Message*/): Shape {
    println("GET SHAPEEEEEE")
    if(checkIfLastMessage(i, vmChat, messages)){
        if(message.senderId == vmChat.myId/*message.isMine*/)
            return RoundedCornerShape(bottomEnd = 0.dp, bottomStart = 16.dp, topStart = 16.dp, topEnd = 16.dp)
        else
            return RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 16.dp, topStart = 16.dp, topEnd = 16.dp)
    }
    else
        return RoundedCornerShape(16.dp)
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MessageInput(vmChat: ChatScreenViewModel, listState: LazyListState) {
    val coroutineScope = rememberCoroutineScope()



    Column(modifier = Modifier) {
        if (vmChat.showSuggestions.value && vmChat.chatWith.isGroupChat) {
            Box(
                modifier = Modifier//.fillMaxSize()
            ){

                vmChat.suggestedUsers.value.forEach { user ->
                    DropdownMenu(
                        expanded = vmChat.showSuggestions.value,
                        onDismissRequest = { vmChat.showSuggestions.value = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                    ) {
                        vmChat.suggestedUsers.value.forEach {
                            /*
                            var color: Color = Color.Transparent
                            when(it){
                                "gianmarco" -> color = Color(0xFFDB4437)
                                "alba" -> color = Color(0xFF34A853)
                                "dario" -> color = Color(0xFF4285F4)
                                "Team 2" -> color = Color(0xFF4285F4)
                                "Team 3" -> color = Color(0xFF0F9D58)
                                "New Team" -> color = Color(0xFFEA4335)
                            }

                             */
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ImagePic(
                                                Profile(
                                                    "x",
                                                    name = it.profile.name,
                                                    color = it.profile.color
                                                ), modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = it.profile.name,
                                                modifier = Modifier.padding(start = 16.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        vmChat.inputValue.value =
                                            vmChat.inputValue.value.substringBeforeLast("@") + "@${it.profile.name} "
                                        vmChat.showSuggestions.value = false
                                    }
                                )

                        }
                    }
                }

            }
        }

        Divider(
            color = Color.LightGray,
            thickness = 1.dp,
            modifier = Modifier.fillMaxWidth(1f)
        )

        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            //.height(48.dp),
            //horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Icon(
                imageVector = Icons.Filled.AttachFile,
                modifier = Modifier.clickable {

                },
                contentDescription = "Attachment"
            )



            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .heightIn(min = 20.dp, max = 80.dp)
                    .weight(1f),
                //elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors((Color.White)),
                border = BorderStroke(1.dp, Color.Gray)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    BasicTextField(
                        value = vmChat.inputValue.value,//inputValue
                        onValueChange = { vmChat.inputValue.value = it


                            if(!vmChat.inputValue.value.contains('@'))
                                vmChat.showSuggestions.value = false

                            vmChat.showSuggestions.value = vmChat.inputValue.value.length != 0 && vmChat.inputValue.value.last() == '@'//vmChat.inputValue.value.contains("@")
                            if (vmChat.showSuggestions.value && vmChat.chatWith.isGroupChat) {
                                val tagText = vmChat.inputValue.value.substringAfterLast("@")
                                vmChat.suggestedUsers.value = if (tagText.isNotEmpty()) {
                                    //vmChat.chatWith.members.keys.filter { it.startsWith(tagText, ignoreCase = true) }
                                    vmChat.teamsMembers.get(vmChat.chatWith.name)!!.values.filter { it.profile.name.startsWith(tagText, ignoreCase = true) && it.profile.id != vmChat.myId }
                                } else {
                                    //vmChat.chatWith.members.keys.toList()
                                    vmChat.teamsMembers.get(vmChat.chatWith.name)!!.values.filter { it.profile.id != vmChat.myId }//toList()
                                }
                            } else {
                                vmChat.suggestedUsers.value = listOf()
                            }


                        },
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        decorationBox = { innerTextField ->
                            if (vmChat.inputValue.value.isEmpty()) {
                                Text(text = "Write your mesage", color = Color.LightGray)
                            }
                            innerTextField()
                        }
                    )

                    IconButton(
                        onClick = { /* Open GIF panel */ },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Gif,
                            contentDescription = "Gif"
                        )
                    }



                }
            }
            Icon(
                imageVector = Icons.Filled.Send,
                modifier = Modifier.clickable {
                    if (vmChat.inputValue.value.isNotEmpty()) {
                        val message = MessageModel(
                            message = vmChat.inputValue.value,
                            id = UUID.randomUUID().toString(),
                            senderId = vmChat.myId,
                            chatId = vmChat.chatWith.id,
                            readBy = listOf(vmChat.myId)
                        )
                        vmChat.sendMessage(message)

                        vmChat.updateChatVm(message)


                        vmChat.inputValue.value = ""
                        /*
                        coroutineScope.launch {
                            listState.scrollToItem(vmChat.chatWith.messages.size - 1)
                        }

                         */
                    }
                    /*
                    if (vmChat.inputValue.value.isNotEmpty()) {
                        vmChat.sendMessage(vmChat.inputValue.value)
                        vmChat.inputValue.value = ""
                        coroutineScope.launch {
                            listState.scrollToItem(vmChat.chatWith.messages.size - 1)
                        }
                    }
                    */
                },
                contentDescription = "Send Message"
            )
        }
    }
}