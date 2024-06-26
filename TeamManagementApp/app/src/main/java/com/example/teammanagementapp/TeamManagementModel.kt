package com.example.teammanagementapp

import android.content.ContentValues.TAG
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.teammanagementapp.models.AttachmentModel
import com.example.teammanagementapp.models.ChatModel
import com.example.teammanagementapp.models.CommentModel
import com.example.teammanagementapp.models.MessageModel
import com.example.teammanagementapp.models.NotificationModel
import com.example.teammanagementapp.models.TaskTeamModel
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.ReviewModel
import com.example.teammanagementapp.models.TaskActionModel
import com.example.teammanagementapp.models.TaskModel
import com.example.teammanagementapp.models.TaskPersonModel
import com.example.teammanagementapp.models.TaskStateModel
import com.example.teammanagementapp.models.TeamModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID
import kotlin.random.Random


@RequiresApi(Build.VERSION_CODES.O)
class TeamManagementModel(val context: Context) {

    enum class Layouts {
        Team,
        Personal,
        Calendar
    }
    enum class TaskActionType {
        AddMember,
        RemoveMember,
        StateChange
    }

    enum class TaskState {
        BackLog,
        ToDo,
        InProgress,
        InReview,
        Done
    }

    enum class TaskLayouts {
        Default,
        Edit
    }

    init {
        FirebaseApp.initializeApp(context)
    }

    private val db = Firebase.firestore
    private val storage = Firebase.storage;

    // tasksRef
    private val tasksRef = db.collection("Tasks")
    private val taskStatesRef = db.collection("TaskStates")
   // private val taskTagRef = db.collection("TaskTag")
    private val taskTeamRef = db.collection("TaskTeam")
    private val attachmentRef = db.collection("Attachments")
    private val commentRef = db.collection("Comments")
    private val notificationRef = db.collection("Notifications")
    private val messageRef = db.collection("Messages")
    private val taskActionRef = db.collection("TaskActions")
    private val taskPersonRef = db.collection("TaskPerson")
    private val teamPersonRef = db.collection("TeamPerson")
    private val reviewRef = db.collection("Reviews")


    //  personRef
    private val personRef = db.collection("Persons")

    // teamRef
    private val teamRef = db.collection("Teams")

    // chats
    private val chatRef = db.collection("Chats")

    // utils

    fun uploadImageToFirebaseStorage(imageUri: Uri, onComplete: (String) -> Unit) {
        val storageReference = FirebaseStorage.getInstance().reference
        val imageRef = storageReference.child("profileImages/${UUID.randomUUID()}")

        imageRef.putFile(imageUri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { uri ->
                    val imageUrl = uri.toString()
                    onComplete(imageUrl)
                }
            }
            .addOnFailureListener { exception ->
                // Gestisci l'errore
            }
    }

    fun uploadAttachmentToFirebaseStorage(attachmentUri: Uri, onComplete: (String) -> Unit) {
        val storageReference = FirebaseStorage.getInstance().reference
        val attachmentRef = storageReference.child("attachments/${UUID.randomUUID()}")

        attachmentRef.putFile(attachmentUri)
            .addOnSuccessListener {
                attachmentRef.downloadUrl.addOnSuccessListener { uri ->
                    val attachmentUrl = uri.toString()
                    onComplete(attachmentUrl)
                }
            }
            .addOnFailureListener { exception ->
                // Gestisci l'errore
            }
    }
    fun savePersonWithImage(person: PersonModel, imageUrl: String) {
        val personWithImage = person.copy(image = imageUrl)

        personRef.document(personWithImage.id)
            .set(personWithImage.toMap())
            .addOnSuccessListener {
                // Operazione riuscita
            }
            .addOnFailureListener { exception ->
                // Gestisci l'errore
            }
    }

    fun createAttachment( attachmentUrl: String, attachment: AttachmentModel) {

        val newAttachment = attachment.copy(content = attachmentUrl)
        attachmentRef
            .document(newAttachment.id)
            .set(newAttachment.toMap())
            .addOnSuccessListener {
                val id = newAttachment.id
                Log.d(TAG, "attachment added with ID: $id")
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding attachment", e)
            }
    }
    fun setPersonImageNull(person: PersonModel) {
        val personWithImage = person.copy(image = "")

        personRef.document(personWithImage.id)
            .set(personWithImage.toMap())
            .addOnSuccessListener {
                // Operazione riuscita
            }
            .addOnFailureListener { exception ->
                // Gestisci l'errore
            }
    }

//
//    private fun convertModelToHashMap(obj: Any ) : MutableMap<String, Any>{
//
//        val result : MutableMap<String, Any> = mutableMapOf()
//
//        for( field in  obj.javaClass.fields ){
//            println("DJAAE" + field)
//            field.get( obj )?.let {
//                result.put( field.name, it)
//            }
//        }
//        println("DJAAE" + result)
//
//        return result
//    }

    fun getNextTaskStatus(status: String) :TaskState{
        if (status==TaskState.BackLog.name)return TaskState.ToDo
        if (status==TaskState.ToDo.name)return TaskState.InProgress
        if (status==TaskState.InProgress.name)return TaskState.InReview
        if (status==TaskState.InReview.name)return TaskState.Done
        return TaskState.BackLog
    }fun getPrevTaskStatus(status: String) :TaskState{
        if (status==TaskState.Done.name)return TaskState.InReview
        if (status==TaskState.ToDo.name)return TaskState.BackLog
        if (status==TaskState.InProgress.name)return TaskState.ToDo
        if (status==TaskState.InReview.name)return TaskState.InProgress
        return TaskState.BackLog
    }

    /// Tasks management

    fun getTasks_() = callbackFlow<List<TaskModel>> {
        tasksRef
            .get()
            .addOnSuccessListener {res ->
                trySend(
                    createMessage(res)
                )
                Log.d(TAG, "getting tasks success")
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error getting tasks", e)
            }
        awaitClose()
    }


    fun getTasks() = callbackFlow<List<TaskModel>> {
        tasksRef
            .addSnapshotListener{
                r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun getReviews() = callbackFlow<List<ReviewModel>> {
        reviewRef
            .addSnapshotListener{
                r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun addReview(review: ReviewModel) = callbackFlow {
        reviewRef
            .document(review.id)
            .set(review)
            .addOnSuccessListener {
                val id = review.id
                Log.d(TAG, "review added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding review", e)
                trySend("")
            }
        awaitClose()
    }

    fun getTaskById( taskId: String ) = callbackFlow {
        tasksRef
            .whereEqualTo( "id", taskId )
            .get()
            .addOnSuccessListener {
                Log.d(TAG, "task with ID: $taskId retrieved")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error retrieving task $taskId", e)
                trySend("")
            }
        awaitClose()
    }

    fun getTaskByIds( taskIds: MutableList<String> ) = callbackFlow {
        tasksRef
            .whereIn( "id", taskIds )
            .get()
            .addOnSuccessListener {
                Log.d(TAG, "task with ID: $taskIds retrieved")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error retrieving task $taskIds", e)
                trySend("")
            }
        awaitClose()
    }

    fun getTaskTeamByTeamId( teamId: String ) = callbackFlow {
        taskTeamRef
            .whereEqualTo( "teamId", teamId )
            .get()
            .addOnSuccessListener {
                Log.d(TAG, "taskTeam with ID: $teamId retrieved")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error retrieving task $teamId", e)
                trySend("")
            }
        awaitClose()
    }

    fun getTaskTeamByTaskId( taskId: String ) = callbackFlow {
        taskTeamRef
            .whereEqualTo( "taskId", taskId )
            .get()
            .addOnSuccessListener {
                Log.d(TAG, "taskTeam with ID: $taskId retrieved")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error retrieving task $taskId", e)
                trySend("")
            }
        awaitClose()
    }

    fun getTaskPersonByPersonId( personId: String ) = callbackFlow {
        taskPersonRef
            .whereEqualTo( "personId", personId )
            .get()
            .addOnSuccessListener {
                Log.d(TAG, "taskPerson with ID: $personId retrieved")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error retrieving task $personId", e)
                trySend("")
            }
        awaitClose()
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    fun updateTask(task: TaskModel) = callbackFlow {
        tasksRef
                .document(task.id)
                .update(task.toMap())
                .addOnSuccessListener {
                    Log.d(TAG, "task updated: $task")
                    trySend("SUCCESS").isSuccess
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Error updating message", e)
                    trySend("").isFailure
                }
            awaitClose()
    }

    fun deleteTask(taskId: String) = callbackFlow {
        teamRef
            .document(taskId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "task deleted with ID: $it")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    fun getTaskState() = callbackFlow<List<TaskStateModel>> {
        taskStatesRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

//    fun getTaskTag() = callbackFlow<List<TaskTagModel>> {
//        taskTagRef
//            .addSnapshotListener{
//                    r,e ->
//                if (r!=null){
//                    trySend(createMessage(r))
//                }
//            }
//        awaitClose()
//    }

    fun getTaskAction() = callbackFlow<List<TaskActionModel>> {
        taskActionRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun getTaskTeam() = callbackFlow<List<TaskTeamModel>> {
        taskTeamRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun getTaskPerson() = callbackFlow<List<TaskPersonModel>> {
        taskPersonRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    // assign task to person

    fun addTaskPerson(taskPerson: TaskPersonModel) = callbackFlow {
        taskPersonRef
            .document(taskPerson.id)
            .set(taskPerson)
            .addOnSuccessListener {
                val id = taskPerson.id
                Log.d(TAG, "taskSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun removeTaskPerson(taskPerson: String) = callbackFlow {
        taskPersonRef
            .document(taskPerson)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "Person removed with ID: $it")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    fun addTask(task: TaskModel) = callbackFlow {
        tasksRef
            .document(task.id)
            .set(task)
            .addOnSuccessListener {
                val id = task.id
                Log.d(TAG, "taskSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun addTaskTeam(taskTeam: TaskTeamModel) = callbackFlow {
        taskTeamRef
            .document(taskTeam.id)
            .set(taskTeam)
            .addOnSuccessListener {
                val id = taskTeam.id
                Log.d(TAG, "taskTeamSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun addTaskAction(taskAction: TaskActionModel) = callbackFlow {
        taskActionRef
            .document(taskAction.id)
            .set(taskAction)
            .addOnSuccessListener {
                val id = taskAction.id
                Log.d(TAG, "taskActionSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    // Persons management
    fun getPersons() = callbackFlow<List<PersonModel>> {
        personRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun getTeamPersons() = callbackFlow<List<TeamPersonModel>> {
        teamPersonRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun addPerson(person: PersonModel) = callbackFlow {
        personRef
            .document(person.id)
            .set(person)
            .addOnSuccessListener {
                val id = person.id
                Log.d(TAG, "personSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun updatePerson(person: PersonModel) = callbackFlow {

        personRef
            .document(person.id)
            .update(person.toMap())
            .addOnSuccessListener {
                Log.d(TAG, "person updated with ID: $it")
                trySend("SUCCESS").isSuccess
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error updating message", e)
                trySend("").isFailure
            }
        awaitClose()
    }

    fun deletePerson(personId: String) = callbackFlow {
        teamRef
            .document(personId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "person deleted with ID: $it")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    // Teams management
    fun getTeams() = callbackFlow<List<TeamModel>> {
        teamRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }
    fun getPersonById( personId: String ) = callbackFlow<List<PersonModel>> {
        personRef
            .whereEqualTo( "id", personId )
            .get()
            .addOnSuccessListener {
                Log.d(TAG, "person with ID: $personId retrieved")
                trySend(createMessage(it))
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error retrieving person $personId", e)
            }
        awaitClose()
    }

    fun getPersonByIdChat(personId: String) = callbackFlow<PersonModel> {
        personRef
            .document(personId)
            .get()
            .addOnSuccessListener { res ->
                trySend(
                    createMessage(res)
                )
            }
        awaitClose()
    }


    fun addTeam(team: TeamModel) = callbackFlow<TeamModel?> {
        teamRef
            .document(team.id)
            .set(team)
            .addOnSuccessListener {
                val id = team.id
                Log.d(TAG, "teamSnapshot added with ID: $id")
                trySend(team)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend(null)
            }
        awaitClose()
    }

    fun updateTeam(team: TeamModel) = callbackFlow {
            teamRef
                .document(team.id)
                .update(team.toMap())
                .addOnSuccessListener {
                    Log.d(TAG, "team updated with ID: $it")
                    trySend(it)
                }
                .addOnFailureListener { e ->
                    Log.w(TAG, "Error updating message", e)
                    trySend("")
                }
            awaitClose()
    }

    fun deleteTeam(teamId: String) = callbackFlow {
        teamRef
            .document(teamId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "team deleted with ID: $teamId")
                trySend(teamId)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    fun deleteChat(chatId: String) = callbackFlow {
        chatRef
            .document(chatId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "chat deleted with ID: $chatId")
                trySend(chatId)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    fun addTeamPerson(teamPerson: TeamPersonModel) = callbackFlow {
        teamPersonRef
            .document(teamPerson.id)
            .set(teamPerson)
            .addOnSuccessListener {
                val id = teamPerson.id
                Log.d(TAG, "teamSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun updateTeamPerson(teamPerson: TeamPersonModel) = callbackFlow {
        teamPersonRef
            .document(teamPerson.id)
            .update(teamPerson.toMap())
            .addOnSuccessListener {
                Log.d(TAG, "teamPerson updated with ID: $it")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error updating message", e)
                trySend("")
            }
        awaitClose()
    }

    fun deleteTeamPerson(teamPersonId: String) = callbackFlow {
        teamPersonRef
            .document(teamPersonId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "teamPerson deleted with ID: $teamPersonId")
                trySend(teamPersonId)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    // Attachments management
    fun getAttachments() = callbackFlow<List<AttachmentModel>> {
        attachmentRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun addAttachment(attachment: AttachmentModel) = callbackFlow {
        attachmentRef
            .document(attachment.id)
            .set(attachment)
            .addOnSuccessListener {
                val id = attachment.id
                Log.d(TAG, "attachment added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }
    fun getComments() = callbackFlow<List<CommentModel>> {
        commentRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun addComment(comment: CommentModel) = callbackFlow {
        commentRef
            .document(comment.id)
            .set(comment)
            .addOnSuccessListener {
                val id = comment.id
                Log.d(TAG, "comment added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    // Notifications management
    fun getNotificationsByMessageId(messageId: String) = callbackFlow<List<NotificationModel>> {
        val listener = notificationRef
            .whereEqualTo("messageId", messageId)
            .addSnapshotListener { res, _ ->
                trySend(
                    createMessage(res)
                )
            }
        awaitClose { listener.remove() }
    }

    // Chat management

    fun getChats() = callbackFlow<List<ChatModel>> {
        chatRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    fun createChat(chat: ChatModel) = callbackFlow {
        chatRef
            .document(chat.id)
            .set(chat)
            .addOnSuccessListener {
                val id = chat.id
                Log.d(TAG, "taskSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun updateChat(chat: ChatModel) = callbackFlow {
        chatRef
            .document(chat.id)
            .update(chat.toMap())
            .addOnSuccessListener {
                Log.d(TAG, "Chat updated with ID: ${chat.id}")
                trySend(chat.id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error updating message", e)
                trySend("")
            }
        awaitClose()
    }

    // Messages management
    fun getMessages() = callbackFlow<List<MessageModel>> {
        messageRef
            .get()
            .addOnSuccessListener { res ->
                trySend(
                    createMessage(res)
                )
            }
        awaitClose()
    }



    fun getChatMessages(chatId: String) = callbackFlow<List<MessageModel>> {
        messageRef
            .whereEqualTo("chatId", chatId)
            .orderBy("dateTime")
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }




    fun readChatMessage(message: MessageModel) = callbackFlow{
        messageRef
            .document(message.id)
            .update(message.toMap())
            .addOnSuccessListener {
                Log.d(TAG, "Message read with ID: $it")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error reading message", e)
                trySend("")
            }
        awaitClose()

    }



    fun getMessageById(messageId: String) = callbackFlow<MessageModel> {
        messageRef
            .document(messageId)
            .get()
            .addOnSuccessListener { res ->
                trySend(
                    createMessage(res)
                )
            }
        awaitClose()
    }

    fun addMessage(message: MessageModel) = callbackFlow {
        messageRef
            .document(message.id)
            .set(message)
            .addOnSuccessListener {
                val id = message.id
                Log.d(TAG, "messageSnapshot added with ID: $id")
                trySend(id)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error adding message", e)
                trySend("")
            }
        awaitClose()
    }

    fun deleteMessage(messageId: String) = callbackFlow {
        teamRef
            .document(messageId)
            .delete()
            .addOnSuccessListener {
                Log.d(TAG, "message deleted with ID: $it")
                trySend(it)
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "Error deleting message", e)
                trySend("")
            }
        awaitClose()
    }

    fun getNotificationsByTaskUpdate() = callbackFlow<List<TaskModel>> {
        val listener = tasksRef
            .addSnapshotListener { res, _ ->
                trySend(
                    createMessage(res)
                )
            }
        awaitClose {
            listener.remove()
        }
    }

    // Person

    fun getTeamPerson() = callbackFlow<List<TeamPersonModel>> {
        teamPersonRef
            .addSnapshotListener{
                    r,e ->
                if (r!=null){
                    trySend(createMessage(r))
                }
            }
        awaitClose()
    }

    private inline fun <reified T> createMessage(res: DocumentSnapshot?): T {
        var message: T? = null
        if (res != null) {
            message = res.toObject(T::class.java)!!
        }
        return message!!
    }

    private inline fun <reified T> createMessage(res: QuerySnapshot?): List<T> {
        var message: List<T> = emptyList()
        if (res != null) {
            message = res.toObjects(T::class.java)
        }
        return message
    }

    // PARTE Lorenzo

    private val _profiles = MutableStateFlow(createProfiles())
    val profiles: StateFlow<List<Profile>> = _profiles

    private val _curr_profile = MutableStateFlow(PersonModel(
        color= "0xFF4285F4",
        description= "Hello world!",
        email="Dario.suname1@email.com",
        id="1",
        image="",
        location="Turin",
        name="Dario",
        nickName="dario",
        surname="suname1",
        telephone="1234567891"
    ))
    val curr_profile: StateFlow<PersonModel> = _curr_profile

    fun setCurrPriofile(value: List<PersonModel>, id: String){
        val cp = value.find { it.id == id }
        if (cp != null){
            _curr_profile.value = cp
        }
    }
    fun setCurrPriofileByMail(value: List<PersonModel>, mail: String){
        val cp = value.find { it.email == mail }
        if (cp != null){
            _curr_profile.value = cp
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private val _teams: MutableStateFlow<List<Team>> = MutableStateFlow(listOf())//createTeams(4, profiles.value))
    @RequiresApi(Build.VERSION_CODES.O)
    val teams : StateFlow<List<Team>> = _teams
    @RequiresApi(Build.VERSION_CODES.O)
    fun getNewId(): String {
        return (_teams.value.size.toLong() + 1).toString()
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun addNewTeam(value: Team){
        val oldTeams = _teams.value.toMutableList()
        oldTeams.add(value)//Team(id = id)
        _teams.value = oldTeams.toList()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun removeTeam(id: String){
        val oldTeams = _teams.value.toMutableList()
        _teams.value = oldTeams.filter { it.id != id }.toList()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun setTeamState(id: String, value: TeamState){
        val updatedTeams = _teams.value.map { team ->
            if (team.id == id) {
                team.copy(state = value)
            } else {
                team
            }
        }
        _teams.value = updatedTeams
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateTeam(id: String, value: Team) {
        Log.d("team", "update")
        val oldTeams = _teams.value.toMutableList()
        _teams.value = oldTeams.map { if(it.id==id ) { value.copy() } else it }.toList()
    }

    fun getTeam(id: String): Team? {
        return teams.value.find { it.id == id }
    }

    private val _newTeamDialog = MutableStateFlow(false)

    val newTeamDialog: StateFlow<Boolean> = _newTeamDialog
    fun setNewTeamDialog(value: Boolean) {
        Log.d("Dial", value.toString())
        _newTeamDialog.value = value
    }

    private val _joinTeamDialog = MutableStateFlow(false)

    val joinTeamDialog: StateFlow<Boolean> = _joinTeamDialog

    fun setJoinTeamDialog(value: Boolean) {
        _joinTeamDialog.value = value
    }
    fun setTeams(value: List<Team>) {
        _teams.value = value
    }

}

fun <K, V> getRandomEntries(map: HashMap<K, V>): HashMap<K, V> {
    val entryList = map.entries.toList()
    val shuffledList = entryList.shuffled()
    val numberOfElements = Random.nextInt(1, shuffledList.size + 1)
    val result = HashMap<K, V>()
    for (entry in shuffledList.take(numberOfElements)) {
        result[entry.key] = entry.value
    }
    return result
}

fun createProfiles(): List<Profile> {
    val names = listOf("Alba", "Dario", "Gianmarco", "John", "Mirco", "Paola", "Serena", "Vittoria", "Yzma")
    val profiles: MutableList<Profile> = mutableListOf()
    for (i in names.indices) {
        profiles.add(Profile(i.toString(), (names[i])))
    }
    return profiles.toList()
}

@RequiresApi(Build.VERSION_CODES.O)
fun createTeams(value: Int, profiles: List<Profile>): List<Team> {
    val teams: MutableList<Team> = mutableListOf()
    for(i in 0..value-1){
        teams.add(Team(
            i.toString(),
            ("Team ${i+1}"),
            category = ("Category ${i+1}"),
            state = (TeamState.Default),
            members = ( createMembers(i, profiles) ), //selectMembers(members, i)),
            invitation_link = ("https://www.team-management-mad24.com/${i}")
        )
        )
    }
    return teams.toList()
}

fun createMembers(n: Int, profiles: List<Profile>): List<Member> {
    val members: MutableList<Member> = mutableListOf()
    val names = listOf("Alba", "Dario", "Gianmarco", "John", "Mirco", "Paola", "Serena", "Vittora", "Yzma")
    val roles = Role.entries
    for (i in 0..n){
        val profile = profiles.find { it.id == i.toString() }
        if (profile != null) {
            members.add(Member(i.toString(), profile, (roles[i%roles.size])))
        }
    }
    return members
}