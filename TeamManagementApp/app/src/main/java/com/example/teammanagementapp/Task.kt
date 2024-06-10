package com.example.teammanagementapp

import android.content.ContentValues
import android.content.ContentValues.TAG
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.teammanagementapp.models.AttachmentModel
import com.example.teammanagementapp.models.CommentModel
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TaskActionModel
import com.example.teammanagementapp.models.TaskModel
import com.example.teammanagementapp.models.TaskPersonModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.UUID
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.io.InputStream


@RequiresApi(Build.VERSION_CODES.Q)
class TaskViewModel(val model: TeamManagementModel) : ViewModel() {

    fun edit(id:String){
        editing = id;
    }
    fun default(){
        editing="-1"
    }
    fun validate() : Boolean{
        checkDescription( this.description )
        checkTitle( this.title )
        checkTag( this.tag )
        return if (
            this.descriptionError.isNotBlank()
            || this.titleError.isNotBlank()
            || this.tagError.isNotBlank()
        )
            false
        else{
            true
        }

    }

    val tasks = model.getTasks()
    val teamPeople = model.getTeamPersons()
    val people = model.getPersons()
    val tasksAssignees = model.getTaskPerson()
    val taskActions = model.getTaskAction()
    val tasksAttachments = model.getAttachments()
    val tasksComments = model.getComments()
    val myProfile = model.curr_profile


    var editing by mutableStateOf("-1")

    fun uploadAttachmentAndSaveData(attachmentUri: Uri, attachment: AttachmentModel) {
        viewModelScope.launch {
            model.uploadAttachmentToFirebaseStorage(attachmentUri){ attachmentUrl ->
                model.createAttachment(attachmentUrl, attachment)
            }
        }
    }

    fun updateBasicTaskInfo(task: TaskModel, title : String, description:String, tag:String, exp:Instant? =null) {
        val timestamp = if (exp != null) {
            Timestamp(exp.epochSecond, exp.nano)
        } else {
            task.expirationDate
        }
        val taskUpdated = TaskModel(
            task.id,
            title,
            description,
            timestamp,
            task.recurrent,
            task.teamName,
            task.teamId,
            task.dueDate,
            task.status,
            tag = tag.split(" ")
        )
        viewModelScope.launch {
            model.updateTask(taskUpdated).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(TAG, "Task updated successfully")
                } else {
                    Log.w(TAG, "Error updating task")
                }
            }
        }
    }

    fun addNewComment(task: TaskModel, commentText: String, commentPerson:String="1") {
        val newComment = CommentModel(
            UUID.randomUUID().toString(),
            task.id,
            commentText,
            commentPerson,
            Timestamp.now()
        )
        viewModelScope.launch {
            model.addComment(newComment).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(TAG, "assignes added successfully")
                } else {
                    Log.w(TAG, "Error updating task")
                }
            }
        }
    }
    fun addNewAssignee(task: TaskModel, nickname: String) {
        val person = TaskPersonModel(
            UUID.randomUUID().toString(),
            task.id,
            nickname,
        )
        viewModelScope.launch {
            model.addTaskPerson(person).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(TAG, "assignes added successfully")
                } else {
                    Log.w(TAG, "Error updating task")
                }
            }
        }
    }

    fun removeAssignee(id: String) {
        viewModelScope.launch {
            model.removeTaskPerson(id).collect { result ->
                if (result!=null) {
                    Log.d(TAG, "removed assignees successfully")
                } else {
                    Log.w(TAG, "Error updating task")
                }
            }
        }
    }


    fun addToHistory(task: TaskModel, type: TeamManagementModel.TaskActionType, data:String, person: String) {
        val actionToAdd = TaskActionModel(
            UUID.randomUUID().toString(),
            task.id,
            type.name,
            data,
            person
        )
        viewModelScope.launch {
            model.addTaskAction(actionToAdd).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(TAG, "History updated successfully")
                } else {
                    Log.w(TAG, "Error updating task")
                }
            }
        }
    }


    //fun removeAttachment(id:Long, attachment: ByteArray, name:String, type:String, person: String) = model.removeAttachment(id, attachment, name, type, person)

    val avatars = listOf(
        R.drawable.avatar1,
        R.drawable.avatar2,
        R.drawable.avatar3,
    )
    fun getImageFromNick(nickname:String): Int{
        return avatars.random()
    }
    fun toggleRecurrentValue(task: TaskModel ) {
        val taskUpdated = TaskModel(
            task.id,
            task.title,
            task.description,
            task.expirationDate,
            recurrent = !task.recurrent,
            task.teamName,
            task.teamId,
            task.dueDate,
            task.status,
            task.tag
        )
        viewModelScope.launch {
            model.updateTask(taskUpdated).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(TAG, "Task updated successfully")
                } else {
                    Log.w(TAG, "Error updating task")
                }
            }
        }
    }

    fun activeTask(task: TaskModel) {
        var expDate = task.expirationDate;
        val dueDate = Timestamp.now();

        val oneWeekInSeconds = 7 * 24 * 60 * 60;
        val oneWeekLater = Timestamp(Timestamp.now().seconds + oneWeekInSeconds, Timestamp.now().nanoseconds);
        if (task.expirationDate <= Timestamp.now()){
            expDate=oneWeekLater
        }

        val taskUpdated = TaskModel(
            task.id,
            task.title,
            task.description,
            expDate,
            task.recurrent,
            task.teamName,
            task.teamId,
            dueDate,
            status = TeamManagementModel.TaskState.ToDo,
            task.tag
        )
        viewModelScope.launch {
            model.updateTask(taskUpdated).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "Task updated successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating task")
                }
            }
        }
    }

    fun setStatusValue(task: TaskModel, value : TeamManagementModel.TaskState) {

        val taskUpdated = TaskModel(
            task.id,
            task.title,
            task.description,
            task.expirationDate,
            task.recurrent,
            task.teamName,
            task.teamId,
            task.dueDate,
            status = value,
            task.tag
        )
        viewModelScope.launch {
            model.updateTask(taskUpdated).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "Task updated successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating task")
                }
            }
        }
    }

    fun getFileExtensionFromMimeType(mimeType: String): String {
        val mimeTypeMap = mapOf(
            "image/jpeg" to "jpg",
            "image/png" to "png",
            "application/pdf" to "pdf",
            "text/plain" to "txt",
            // Aggiungi altri tipi MIME e le loro estensioni qui se necessario
        )
        return mimeTypeMap[mimeType] ?: "bin"
    }
    suspend fun downloadAndSaveFileToDownloads(context: Context, url: String, fileName: String, mimeType: String) {
        withContext(Dispatchers.IO) {
            val client = OkHttpClient()
            val request = Request.Builder().url(url).build()

            val fileExtension = getFileExtensionFromMimeType(mimeType)
            val fullFileName = "$fileName.$fileExtension"

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Unexpected code $response")

                val inputStream: InputStream? = response.body?.byteStream()

                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fullFileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

                uri?.let {
                    resolver.openOutputStream(it).use { outputStream ->
                        inputStream?.use { input ->
                            outputStream?.use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                } ?: throw IOException("Failed to create new MediaStore record.")
            }
        }
    }

    fun saveFileToDevice(context: Context, attachment: AttachmentModel) {
        val url = attachment.content
        val fileName = attachment.documentName // Use the document name
        val fileType = attachment.fileType // Use the file type


        viewModelScope.launch {
            downloadAndSaveFileToDownloads(context, url, fileName, fileType)
        }
    }

    fun resetEditField(){
        setEditTitleValue("")
        setEditDescriptionValue("")
        setEditTagValue("")
        default()
    }
    fun resetErrorField(){
        setTitleErrorValue("")
        setDescriptionErrorValue("")
        setTagErrorValue("")
    }
    var tag by mutableStateOf("")
        private set
    fun setEditTagValue( value : String ){
        this.tag = value
    }
    var tagError by mutableStateOf("")
        private set
    fun setTagErrorValue( value : String ){
        this.tagError = value
    }
    private fun checkTag( value : String ){
        if( value.isBlank() )
            this.tagError = "Tag should not be blank"
        else
            this.tagError = ""
    }

    var title by mutableStateOf("")
        private set
    fun setEditTitleValue( value : String ){
        this.title = value
    }
    var titleError by mutableStateOf("")
        private set
    fun setTitleErrorValue( value : String ){
        this.titleError = value
    }
    private fun checkTitle( value : String ){
        if( value.isBlank() )
            this.titleError = "Title should not be blank"
        else
            this.titleError = ""
    }
    var description by mutableStateOf("")
        private set
    fun setEditDescriptionValue( value : String ){
        this.description = value
    }
    var descriptionError by mutableStateOf("")
        private set
    fun setDescriptionErrorValue( value : String ){
        this.descriptionError = value
    }
    private fun checkDescription( value : String ){
        if( value.isBlank() )
            this.descriptionError = "Description should not be blank"
        else
            this.descriptionError = ""
    }

    var commentError by mutableStateOf(false)


}

fun listToString(list: List<String>): String {
    return list.joinToString(" ")
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun TaskPreview( task:TaskModel,vm:TaskViewModel = viewModel(factory = Factory(LocalContext.current))) {
    val allTeamPeople by vm.teamPeople.collectAsState(listOf())
    val allPeople by vm.people.collectAsState(listOf())
    val teamPeople = if (allTeamPeople.isNotEmpty())allTeamPeople.filter { it.teamId==task.teamId }else listOf()
    val allTaskAssignees by vm.tasksAssignees.collectAsState(listOf())
    val taskAssignees =allTaskAssignees.filter { it.taskId==task.id }
    val allTaskAttachments by vm.tasksAttachments.collectAsState(listOf())
    val taskAttachments =allTaskAttachments.filter { it.taskId==task.id }
    val allTaskComments by vm.tasksComments.collectAsState(listOf())
    val tasksComments =allTaskComments.filter { it.taskId==task.id }
    val allTaskActions by vm.taskActions.collectAsState(listOf())
    val taskActions =allTaskActions.filter { it.taskId==task.id }
    var layout by remember {
        mutableStateOf(TeamManagementModel.TaskLayouts.Default)
    }

    if (task.status!=TeamManagementModel.TaskState.BackLog && task.status!=TeamManagementModel.TaskState.Done && task.expirationDate < Timestamp.now()){
        if (task.recurrent){
            vm.activeTask(task)
        }
        else{
            vm.setStatusValue(task, TeamManagementModel.TaskState.BackLog)
            vm.addToHistory(
                task,
                TeamManagementModel.TaskActionType.StateChange,
                TeamManagementModel.TaskState.BackLog.name,
                "Expired Task"
            )
        }
    }

    fun setDefault(){
        layout = TeamManagementModel.TaskLayouts.Default
    }
    fun setEdit(){
        layout = TeamManagementModel.TaskLayouts.Edit
    }
    if (vm.editing==task.id) setEdit()

//    val trigger =vm.trigger
//    if (trigger)
    when (layout) {
        TeamManagementModel.TaskLayouts.Default -> TaskDetails(vm, task, { setDefault() }, { setEdit() }, teamPeople, taskAssignees, taskAttachments, tasksComments, taskActions, allPeople)
        TeamManagementModel.TaskLayouts.Edit ->TaskEdit(vm, task, { setDefault() }, { setEdit() }, teamPeople, taskAssignees, taskAttachments, tasksComments, taskActions, allPeople)
        null -> {}
    }

}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun TaskDetails(vm:TaskViewModel, task: TaskModel, setDefault:()->Unit, setEdit:()->Unit, teamPeople: List<TeamPersonModel>, taskAssignees: List<TaskPersonModel>, taskAttachments: List<AttachmentModel>, taskComments: List<CommentModel>, taskActions:List<TaskActionModel>, allPeople:List<PersonModel>){
    var showDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    var attachSectionOpen by remember {
        mutableStateOf(false)
    }
    var commentSectionOpen by remember {
        mutableStateOf(false)
    }

    Card (
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
    ){
        Column (
            modifier = Modifier
                .fillMaxWidth()
        ){
            Column(modifier = Modifier
                .padding(8.dp)){
                Row (
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Text(text = task.title, fontWeight = FontWeight.SemiBold)

                    Row {
                        Icon(imageVector = Icons.Default.Repeat, tint = if (task.recurrent) Color.Blue else Color.LightGray, contentDescription = "Edit Task", modifier = Modifier.clickable { vm.toggleRecurrentValue(task) })
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Task", modifier = Modifier.clickable { if (vm.editing =="-1"){vm.edit(task.id); setEdit()}else showDialog=true })
                    }
                }
                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = {showDialog=false},
                        title = {
                            Row (modifier = Modifier.fillMaxWidth(2/3f), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically){
                                    Icon(
                                        imageVector = Icons.Default.ArrowBackIos,
                                        contentDescription = "Back",
                                        modifier = Modifier.clickable {  showDialog=false }
                                    )
                                    Text(
                                        text = "Warning",
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                }
                        },
                        text = {
                            Text(
                                text = "You are already editing a task, go back and close it before editing another one",
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {showDialog = false }
                            ) {
                                Text("Close")
                            }
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                 Text(text = task.description )
                Spacer(Modifier.height(8.dp))
                Box (
                    contentAlignment = Alignment.TopStart
                ){
                    LazyRow(
                        modifier = Modifier.wrapContentWidth(align = Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(task.tag.size) { index ->
                            Text(
                                text = "# ${task.tag[index]}",
                                color = Color.Blue,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (task.status!=TeamManagementModel.TaskState.BackLog ) Row (
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Icon(imageVector = Icons.Default.Timer, contentDescription = "Expire Date")
                    Spacer(Modifier.width(4.dp))
                    Text(text =  if (ChronoUnit.DAYS.between(
                            task.expirationDate.toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDateTime(),
                            LocalDateTime.now()
                        )
                            .toInt() == 0
                    ) "expires today"
                    else if (task.expirationDate > Timestamp.now()){
                            ""+ ChronoUnit.DAYS.between(LocalDateTime.now(),
                                task.expirationDate.toInstant().atZone(ZoneId.systemDefault())
                                    ?.toLocalDateTime() ?: LocalDateTime.now()
                            ) + " days left"
                        }
                    else{
                        "Expired"
                    })
                }
            }

            Spacer(Modifier.height(8.dp))
            Divider(
                color = Color.LightGray,
                thickness = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = if (attachSectionOpen != true && commentSectionOpen != true)Arrangement.SpaceAround else Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ){
                if (attachSectionOpen != true){
                    Icon(imageVector = Icons.Default.Comment, contentDescription = "Comment", tint = if (commentSectionOpen == true) Color.Blue else Color.DarkGray, modifier = Modifier.clickable {  commentSectionOpen = !commentSectionOpen })
                }
                if (commentSectionOpen== true){
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Comment", color = Color.Blue, modifier = Modifier.clickable { commentSectionOpen = !commentSectionOpen})
                }
                if (commentSectionOpen != true){
                    Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Attach", tint = if (attachSectionOpen == true) Color.Blue else Color.DarkGray, modifier = Modifier.clickable { attachSectionOpen = !attachSectionOpen })

                }
                if (attachSectionOpen){
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Attachments", color = Color.Blue, modifier = Modifier.clickable {  attachSectionOpen = !attachSectionOpen })
                }
                if (commentSectionOpen != true && attachSectionOpen!= true) {
                    Icon(imageVector = Icons.Default.History, contentDescription = "History", modifier = Modifier.clickable { showHistoryDialog=true })
                    if (showHistoryDialog) {
                        AlertDialog(
                            onDismissRequest = {showHistoryDialog=false},
                            title = {
                                Text(
                                    text = "History",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            },
                            text = {
                                if (taskActions.size != 0) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(156.dp)
                                            .verticalScroll(scrollState)
                                    ) {
                                        taskActions.sortedBy { it.date }.forEachIndexed { index, action ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                            ) {
                                                Column {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {

                                                        Text(
                                                            text = if (action.type== TeamManagementModel.TaskActionType.AddMember.name) "Added member:" else if (action.type== TeamManagementModel.TaskActionType.RemoveMember.name) "Removed member:" else if (action.type== TeamManagementModel.TaskActionType.StateChange.name) "Status changed:" else "",
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color.Blue
                                                        )

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            if (action.type == TeamManagementModel.TaskActionType.AddMember.name || action.type == TeamManagementModel.TaskActionType.RemoveMember.name) {
                                                                ProfileImage(modifier = Modifier
                                                                    .size(
                                                                        width = 24.dp,
                                                                        height = 24.dp
                                                                    )
                                                                    .clip(shape = CircleShape), myProfile = allPeople.first { it.id == action.data })

//                                                                AsyncImage(
//                                                                    model = vm.getImageFromNick(
//                                                                        action.data
//                                                                    )?.let {
//                                                                        LocalContext.current.resources.getDrawable(
//                                                                            it,
//                                                                            null
//                                                                        )
//                                                                    },
//                                                                    contentDescription = "Profile Image",
//                                                                    modifier = Modifier
//                                                                        .size(
//                                                                            width = 24.dp,
//                                                                            height = 24.dp
//                                                                        )
//                                                                        .clip(shape = CircleShape),
//                                                                    contentScale = ContentScale.Crop,
//                                                                )
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Text(
                                                                    text = "" + allPeople.first { it.id == action.data }.nickName,
                                                                    fontWeight = FontWeight.SemiBold
                                                                )
                                                            }
                                                            else Text(
                                                                text = "" + action.data,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }

                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Row {
                                                        Text(
                                                            text = if (ChronoUnit.DAYS.between(
                                                                    LocalDateTime.now(),
                                                                    action.date.toInstant()
                                                                        .atZone(ZoneId.systemDefault())
                                                                        .toLocalDateTime()
                                                                )
                                                                    .toInt() == 0
                                                            ) {
                                                                "Today: "
                                                            } else {
                                                                "" + ChronoUnit.DAYS.between(
                                                                    action.date.toInstant()
                                                                        .atZone(ZoneId.systemDefault())
                                                                        .toLocalDateTime(),
                                                                    LocalDateTime.now()
                                                                ) + " Days Ago "
                                                            },
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        if (action.personId=="Expired Task")
                                                            Text(
                                                                text =  action.personId
                                                            )
                                                        else
                                                            Text(
                                                                text = "By " + allPeople.first({it.id == action.personId}).nickName
                                                            )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "No action for this tasks.",
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.LightGray
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = { showHistoryDialog=false }
                                ) {
                                    Text("Back")
                                }
                            }
                        )
                    }
                    if (taskAssignees.size ==0){
                        Icon(imageVector = Icons.Default.People, contentDescription = "People")

                    }

                    else{
                        Row {
                            for (person in taskAssignees){
                                ProfileImage(modifier = Modifier
                                    .size(width = 24.dp, height = 24.dp)
                                    .clip(shape = CircleShape), myProfile = allPeople.first { it.id == person.personId })

//                                AsyncImage(
//                                    model = vm.getImageFromNick(person.personId)?.let { LocalContext.current.resources.getDrawable(it, null) },
//                                    contentDescription = "Profile Image",
//                                    modifier = Modifier
//                                        .size(width = 24.dp, height = 24.dp)
//                                        .clip(shape = CircleShape),
//                                    contentScale = ContentScale.Crop,
//                                )
                            }
                        }
                    }
                }

            }
            Spacer(Modifier.height(4.dp))
            if (commentSectionOpen == true){
                CommentSection(vm,task, taskComments, allPeople)
            }
            if (attachSectionOpen == true){
                AttachSection(vm,task, taskAttachments, allPeople)
            }

            
        }

    }
}

@OptIn(ExperimentalPermissionsApi::class)
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AttachSection(vm:TaskViewModel, task: TaskModel, taskAttachments: List<AttachmentModel>, allPeople: List<PersonModel>) {
    var showAttachDialog by remember { mutableStateOf(false) }
    var selectedDocument: String? by remember { mutableStateOf(null) }
    var selectedPath: Uri? by remember { mutableStateOf(null) }
    var selectedFileType: String? by remember { mutableStateOf(null) }
    val context= LocalContext.current
    val myProfile by vm.myProfile.collectAsState()
    val permissionState = rememberPermissionState(
    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
    )


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (taskAttachments.size != 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 64.dp)
                    .verticalScroll(state = rememberScrollState())
            ) {
                taskAttachments.sortedBy { it.loadedDate }.forEachIndexed { index, attachment ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)

                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProfileImage(modifier = Modifier
                                .size(width = 24.dp, height = 24.dp)
                                .clip(shape = CircleShape), myProfile = allPeople.first { it.id == attachment.personId })

//                            AsyncImage(
//                                model = vm.getImageFromNick(attachment.personId)
//                                    .let { LocalContext.current.resources.getDrawable(it, null) },
//                                contentDescription = "Profile Image",
//                                modifier = Modifier
//                                    .size(width = 24.dp, height = 24.dp)
//                                    .clip(shape = CircleShape),
//                                contentScale = ContentScale.Crop,
//                            )
                            Row {
                                Text(
                                    text = "" + attachment.documentName,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(imageVector = Icons.Default.Download, contentDescription = "download", modifier = Modifier.clickable {
                                    if (permissionState.status.isGranted) {
                                        vm.saveFileToDevice(context, attachment)
                                    } else {
                                        permissionState.launchPermissionRequest()
                                    }
                                })
                            }
                            
                            Text(
                                text = if (ChronoUnit.DAYS.between(
                                        attachment.loadedDate.toInstant()
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDateTime(),
                                        LocalDateTime.now()
                                    )
                                        .toInt() == 0
                                ) {
                                    " Today"
                                } else {
                                    "" + ChronoUnit.DAYS.between(
                                        attachment.loadedDate.toInstant()
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDateTime(),
                                        LocalDateTime.now()
                                    ) + " Days Ago"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        } else {
            Text(
                text = "Attach the first file.",
                fontWeight = FontWeight.SemiBold,
                color = Color.LightGray
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {showAttachDialog = true},
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Blue,
                contentColor = Color.White
            )
        ) {
            Text(text = "Attach file")
            Spacer(Modifier.width(4.dp))
            Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Attach File")

        }
        if (showAttachDialog) {
            MyDocumentUploadDialog(selectedDocument = selectedDocument,
                selectedPath = selectedPath,
                onDocumentSelected = { document, path, type ->
                    run {
                        selectedDocument = document
                        selectedPath = path
                        selectedFileType = type
                    }
                },
                onDismiss = {
                    selectedDocument= null // Reset selected document
                    selectedPath=null
                    showAttachDialog = false
                },
                onConfirm = {
                    selectedPath?.let {
                        selectedDocument?.let {
                            it1 -> selectedFileType?.let {
                                it2 -> AttachmentModel(id = UUID.randomUUID().toString(), taskId = task.id, personId = myProfile.id, documentName = it1, fileType = it2, loadedDate = Timestamp.now()) } }
                            ?.let { it3 ->
                                vm.uploadAttachmentAndSaveData(it,
                                    it3
                                )
                            }
                    }

                    selectedDocument= null // Reset selected document
                    selectedPath=null
                    showAttachDialog = false
                })
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun CommentSection(vm:TaskViewModel, task: TaskModel, taskComments: List<CommentModel>, allPeople: List<PersonModel>){
    var comment by remember { mutableStateOf("") }

    val myProfile by vm.myProfile.collectAsState()

    Column (
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        if (taskComments.size != 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 64.dp)
                    .verticalScroll(state = rememberScrollState())

            ) {
                taskComments.sortedBy { it.date }.forEachIndexed { index, comment ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProfileImage(modifier = Modifier
                                .size(width = 24.dp, height = 24.dp)
                                .clip(shape = CircleShape), myProfile = allPeople.first { it.id == comment.personId })
//
//                            AsyncImage(
//                                model = vm.getImageFromNick("John Doe")?.let { LocalContext.current.resources.getDrawable(it, null) },
//                                contentDescription = "Profile Image",
//                                modifier = Modifier
//                                    .size(width = 24.dp, height = 24.dp)
//                                    .clip(shape = CircleShape),
//                                contentScale = ContentScale.Crop,
//                            )
                            Text(
                                text = "" + allPeople.first({it.id==comment.personId}).nickName,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (ChronoUnit.DAYS.between(comment.date.toInstant()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDateTime(),LocalDateTime.now())
                                        .toInt() ==0){ " Today"} else {"" + ChronoUnit.DAYS.between(comment.date.toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDateTime(), LocalDateTime.now()) + " Days Ago"},
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "" + comment.text,
                            modifier = Modifier.padding(horizontal = 48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        } else {
            Text(
                text = "Write the first comment.",
                fontWeight = FontWeight.SemiBold,
                color = Color.LightGray
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ProfileImage(modifier = Modifier
                .size(width = 24.dp, height = 24.dp)
                .clip(shape = CircleShape), myProfile = allPeople.first { it.id == myProfile.id })
//            AsyncImage(
//                model = vm.getImageFromNick("John Doe")?.let { LocalContext.current.resources.getDrawable(it, null) },
//                contentDescription = "Profile Image",
//                modifier = Modifier
//                    .size(width = 24.dp, height = 24.dp)
//                    .clip(shape = CircleShape),
//                contentScale = ContentScale.Crop,
//            )
            OutlinedTextField(modifier = Modifier.weight(4f),value = comment,  onValueChange = { comment = it }, colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.commentError) MaterialTheme.colorScheme.error else Color.Blue,
                unfocusedLabelColor = if (vm.commentError) MaterialTheme.colorScheme.error else Color.Blue
            ))
            Icon(
                imageVector = Icons.Default.Send,
                tint = Color.Blue,
                contentDescription = "Send Button",
                modifier = Modifier
                    .clickable {
                        if (comment.isNotBlank()) {
                            vm.addNewComment(task, comment, myProfile.id)
                            comment = ""
                        }
                    }
                    .weight(1f)
            )
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun TaskEdit(vm:TaskViewModel, task: TaskModel, setDefault: () -> Unit, setEdit: () -> Unit, teamPeople: List<TeamPersonModel>, taskAssignees: List<TaskPersonModel>, taskAttachments: List<AttachmentModel>, taskComments: List<CommentModel>, taskActions:List<TaskActionModel>, allPeople:List<PersonModel>){


    val taskAssigneesTemporary = remember { mutableStateListOf<String>() }
    taskAssigneesTemporary.clear()
    taskAssigneesTemporary.addAll(taskAssignees.map { it.personId })
    val dateState = rememberDatePickerState()
    val millisToLocalDate = dateState.selectedDateMillis?.let {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(dateState.selectedDateMillis!!), ZoneId.systemDefault());
    }
    val dateToString = if (millisToLocalDate!=null) millisToLocalDate.toLocalDate().toString() else "Expiration"

    var showExpirationDialog by remember { mutableStateOf(false) }
    var showAssignDialog by remember { mutableStateOf(false) }
    val me by vm.myProfile.collectAsState()

    if (vm.editing!="-1"){
         vm.setEditTagValue(listToString(task.tag))
         vm.setEditTitleValue(task.title)
         vm.setEditDescriptionValue(task.description)
    }
    Card (
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
    ){
        Column (
            modifier = Modifier
                .fillMaxWidth()
        ){
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally){
                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.ArrowBackIos, contentDescription = "Back", modifier = Modifier.clickable {
                        vm.resetErrorField()
                        setDefault()
                        vm.default()})
                    Icon(imageVector = Icons.Default.Check, tint = Color.Blue, contentDescription = "Check", modifier = Modifier.clickable {  if (vm.validate()){
                        if (millisToLocalDate!=null)vm.updateBasicTaskInfo(task,vm.title, vm.description,vm.tag, millisToLocalDate.atZone(ZoneId.systemDefault()).toInstant())
                        else vm.updateBasicTaskInfo(task,vm.title, vm.description, vm.tag)
                        for (assign in taskAssignees){
                            val thereIs = taskAssigneesTemporary.firstOrNull( {it == assign.personId})
                            if (thereIs == null){
                                vm.addToHistory(
                                    task,
                                    TeamManagementModel.TaskActionType.RemoveMember,
                                    assign.personId,
                                    me.id
                                )

                                vm.removeAssignee(assign.id)
                            }
                        }
                        for (id in taskAssigneesTemporary){
                            val thereIs = taskAssignees.firstOrNull( {it.personId == id})
                            if (thereIs == null){
                                vm.addToHistory(
                                    task,
                                    TeamManagementModel.TaskActionType.AddMember,
                                    id,
                                    me.id
                                )
                                vm.addNewAssignee(task, id)
                            }
                        }
//                        for (assign in taskAssigneesTemporary){
//                            var a = ""
//                            taskAssignees.forEach {
//                                if (it.personId == assign) {
//                                    a=it.personId
//                                }
//                            }
//                            if (a==""){
//                                vm.removeAssignee(taskAssignees.first({ it.personId == assign }).id)
//                                vm.addToHistory(
//                                    task,
//                                    TeamManagementModel.TaskActionType.RemoveMember,
//                                    allPeople.first({ it.id == assign }).nickName
//                                )
//                            }else{
//                                val already = taskAssignees.firstOrNull({it.personId==assign})
//                                if (already==null){
//                                    vm.addNewAssignee(task, a)
//                                    vm.addToHistory(
//                                        task,
//                                        TeamManagementModel.TaskActionType.AddMember,
//                                        allPeople.first({it.id==assign}).nickName
//                                    )
//                                }
//                            }
//                        }
                        vm.resetEditField()
                        setDefault()
                    }

                    })

                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = vm.title, label = { Text(
                    text = "Title"
                )},  onValueChange = {vm.setEditTitleValue(it) }, colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = if (vm.titleError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                    unfocusedLabelColor = if (vm.titleError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
                ))
                if(vm.titleError.isNotBlank()){
                    Text(text = vm.titleError, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = vm.description, label = { Text(
                    text = "Description"
                )}, onValueChange = {vm.setEditDescriptionValue( it) }, colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = if (vm.descriptionError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                    unfocusedLabelColor = if (vm.descriptionError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
                ))
                if(vm.descriptionError.isNotBlank()){
                    Text(text = vm.descriptionError, color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = vm.tag, label = { Text(
                    text = "Tag"
                )},  onValueChange = {vm.setEditTagValue( it) }, colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = if (vm.tagError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue,
                    unfocusedLabelColor = if (vm.tagError.isNotBlank()) MaterialTheme.colorScheme.error else Color.Blue
                ))
                if(vm.tagError.isNotBlank()){
                    Text(text = vm.tagError, color = MaterialTheme.colorScheme.error)
                }


            }

            Spacer(Modifier.height(8.dp))
            Divider(
                color = Color.LightGray,
                thickness = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Row(
                    modifier = Modifier
                        .clickable(onClick = {
                            showExpirationDialog = true
                        }),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.Timer, contentDescription = "Expire Date")
                    Spacer(Modifier.width(4.dp))
                    Text(dateToString)

                    if (showExpirationDialog) {
                        DatePickerDialog(
                            onDismissRequest = { showExpirationDialog = false },
                            confirmButton = {
                                Button(
                                    onClick = { showExpirationDialog = false }
                                ) {
                                    Text(text = "OK")
                                }
                            },
                            dismissButton = {
                                Button(
                                    onClick = {
                                        showExpirationDialog = false
                                        dateState.setSelection(null)
                                    }
                                ) {
                                    Text(text = "Cancel")
                                }
                            }
                        ) {
                            DatePicker(
                                state = dateState,
                                showModeToggle = true
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .clickable(onClick = {
                            showAssignDialog = true
                        }),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.AddLink, contentDescription = "Share Link")
                    Spacer(Modifier.width(4.dp))
                    Text("Assign")

                    if (showAssignDialog) {
                        AlertDialog(
                            onDismissRequest = {showAssignDialog=false},
                            title = {
                                Text(
                                    text = "Assign Task",
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            },
                            text = {
                                Column {
                                    Text(
                                        text = "Check the box of the person you want to assign the task",
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Column {
                                        for (person in teamPeople){
                                            var isPresent = false
                                            taskAssigneesTemporary.forEach {
                                                if (it == person.personId) {
                                                    isPresent=true
                                                }
                                            }
                                            Row (
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ){
                                                ProfileImage(modifier = Modifier
                                                    .size(width = 24.dp, height = 24.dp)
                                                    .clip(shape = CircleShape), myProfile = allPeople.first { it.id == person.personId })
//                                                AsyncImage(
//                                                    model = vm.getImageFromNick(person.personId)?.let { LocalContext.current.resources.getDrawable(it, null) },
//                                                    contentDescription = "Profile Image",
//                                                    modifier = Modifier
//                                                        .size(width = 24.dp, height = 24.dp)
//                                                        .clip(shape = CircleShape),
//                                                    contentScale = ContentScale.Crop,
//                                                )
                                                Text(text = allPeople.first({it.id==person.personId}).nickName)
                                                Checkbox(checked = (isPresent), onCheckedChange = { checked ->
                                                        if (checked) {
                                                            taskAssigneesTemporary.add(person.personId)
                                                        } else {
                                                            taskAssigneesTemporary.remove(person.personId)
                                                        }
                                                    })
                                            }
                                            Spacer(modifier = Modifier.height(16.dp))
                                        }
                                    }
                                }

                            },
                            confirmButton = {
                                Button(
                                    onClick = { showAssignDialog=false }
                                ) {
                                    Text("Close")
                                }
                            },
                        )
                    }
                }

            }
            Spacer(Modifier.height(4.dp))
            Spacer(Modifier.height(4.dp))


        }

    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MyDocumentUploadDialog(
    selectedDocument: String?,
    selectedPath: Uri?,
    onDocumentSelected: (String, Uri, String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {

    val context = LocalContext.current
    val activityLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            var selectedFileType:String = ""
            val contentResolver = context.contentResolver
            contentResolver?.getType(uri)?.let { fileType ->
                // Hai ottenuto il tipo di file, ad esempio "image/jpeg", "application/pdf", ecc.
                selectedFileType = fileType
            }

            val documentName = uri.lastPathSegment ?: "Documento sconosciuto"
            onDocumentSelected(documentName, uri, selectedFileType)
        }
    }
    val filePermissionState = rememberPermissionState(
        android.Manifest.permission.READ_EXTERNAL_STORAGE
    ) { isGranted: Boolean ->
        if (isGranted) { activityLauncher.launch("*/*") }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Attach a file",
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column {
                if (selectedDocument != null) {
                    Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically){
                        Text(
                            text = "Selected document: $selectedDocument",
                            textAlign = TextAlign.Center
                        )
                        Icon(imageVector = Icons.Default.UploadFile, contentDescription = "Load", modifier = Modifier.clickable { activityLauncher.launch("*/*") })
                    }

                }
                else
                    Text(
                        text = "No document selected",
                        textAlign = TextAlign.Center
                    )

            }
        },
        confirmButton = {
            if (selectedDocument != null) {
                Button(
                    onClick = {
                        onConfirm()
                    }
                ) {
                    Text("Confirm")
                }
            }
            else {
                Button(
                    onClick = {
                        if (filePermissionState.status.isGranted) {
                            activityLauncher.launch("*/*")
                        } else {
                            filePermissionState.launchPermissionRequest()
                        }

                    }
                ) {
                    Text("Select")
                }
            }
        },
        dismissButton = {
            Button(
                onClick = { onDismiss() }
            ) {
                Text("Cancel")
            }
        }
    )
}