package com.example.teammanagementapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.teammanagementapp.login.GoogleSignInManager
import com.example.teammanagementapp.login.LoginScreen
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TeamModel
import com.example.teammanagementapp.models.TeamPersonModel
import com.example.teammanagementapp.ui.theme.TeamManagementAppTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


@RequiresApi(Build.VERSION_CODES.Q)
suspend fun populateFirestoreDB() {
    val firestore = FirebaseFirestore.getInstance()
    val profiles = createProfiles()
    val teams = createTeams(3, profiles)

    // Salva i profili
    /*profiles.forEach { profile ->
        firestore.collection("Persons").document(profile.id).set(profile).await()
    }*/
    var cnt = 0
    // Salva i team e i membri
    teams.forEach { team ->
        // Salva il team
        val teamModel = TeamModel(
            id = team.id,
            name = team.name,
            color = colorToString(team.color),
            image = team.image?.toString() ?: "",
            description = team.description,
            category = team.category,
            creation_date = team.creation_date,
            invitation_link = team.invitation_link
        )
        firestore.collection("Teams").document(team.id).set(teamModel).await()

        // Salva i membri del team
        team.members.forEach { member ->
            val personModel = PersonModel(
                id = member.profile.id,
                name = member.profile.name,
                surname = "suname${member.profile.id}",
                nickName = member.profile.name.toLowerCase(),
                email = "${member.profile.name}.suname${member.profile.id}@email.com",
                telephone = "123456789${member.profile.id}",
                description = "Hello world!",
                location = "Turin",
                color = colorToString(member.profile.color),
                image = member.profile.image?.toString() ?: ""
            )
            val teamPersonModel = TeamPersonModel(
                id = cnt.toString(),
                teamId = team.id,
                personId = member.profile.id,
                role = member.role.toString()
            )
            firestore.collection("Persons").document(personModel.id).set(personModel).await()
            firestore.collection("TeamPerson").document(teamPersonModel.id).set(teamPersonModel).await()
            cnt+=1
        }
    }
}

class MainActivity : ComponentActivity() {

    private lateinit var googleSignInManager: GoogleSignInManager


    private val signInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        googleSignInManager.handleSignInResult(result.data) { success ->
            if (success) {
                // Handle successful sign-in
            } else {
                // Handle sign-in failure
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*GlobalScope.launch(Dispatchers.IO) {
            populateFirestoreDB()
        }*/
/*
        FirebaseApp.initializeApp(this)

        val db = Firebase.firestore

// Sample data

// Create instances for each model

val now = Timestamp.now() // Current timestamp

val attachment1 = hashMapOf(
    "id" to "attachment1",
    "taskId" to "task1",
    "messageId" to "message1",
    "personId" to "person1",
    "content" to "ByteArray(0)", // Placeholder byte array
    "loadedDate" to now
)

val attachment2 = hashMapOf(
    "id" to "attachment2",
    "taskId" to "task2",
    "messageId" to "message2",
    "personId" to "person2",
    "content" to "ByteArray(0)", // Placeholder byte array
    "loadedDate" to now
)

val comment1 = hashMapOf(
    "id" to "comment1",
    "taskId" to "task1",
    "text" to "This is a comment",
    "personId" to "person1",
    "date" to now
)

val comment2 = hashMapOf(
    "id" to "comment2",
    "taskId" to "task2",
    "text" to "Another comment",
    "personId" to "person2",
    "date" to now
)

val message1 = hashMapOf(
    "id" to "message1",
    "senderId" to "person1",
    "receiverIds" to listOf("person2", "person3"),
    "attachmentId" to "attachment1",
    "message" to "This is a message"
)

val message2 = hashMapOf(
    "id" to "message2",
    "senderId" to "person2",
    "receiverIds" to listOf("person1"),
    "attachmentId" to "attachment2",
    "message" to "This is another message"
)

val messageState1 = hashMapOf(
    "id" to "messageState1",
    "messageId" to "message1",
    "state" to "Sent"
)

val messageState2 = hashMapOf(
    "id" to "messageState2",
    "messageId" to "message2",
    "state" to "Read"
)

val notification1 = hashMapOf(
    "id" to "notification1",
    "messageId" to "message1",
    "truncatedMessage" to "This is a truncated message"
)

val notification2 = hashMapOf(
    "id" to "notification2",
    "messageId" to "message2",
    "truncatedMessage" to "Another truncated message"
)

val person1 = hashMapOf(
    "id" to "person1",
    "name" to "John",
    "surname" to "Doe",
    "nickName" to "johnd",
    "email" to "john.doe@example.com",
    "telephone" to "123-456-7890",
    "description" to "A sample person",
    "location" to "Sample City"
)

val person2 = hashMapOf(
    "id" to "person2",
    "name" to "Jane",
    "surname" to "Smith",
    "nickName" to "janes",
    "email" to "jane.smith@example.com",
    "telephone" to "098-765-4321",
    "description" to "Another sample person",
    "location" to "Another City"
)

val review1 = hashMapOf(
    "id" to "review1",
    "personId" to "person1",
    "value" to "Excellent"
)

val review2 = hashMapOf(
    "id" to "review2",
    "personId" to "person2",
    "value" to "Good"
)

val tag1 = hashMapOf(
    "id" to "tag1",
    "name" to "Urgent"
)

val tag2 = hashMapOf(
    "id" to "tag2",
    "name" to "Important"
)

val taskAction1 = hashMapOf(
    "id" to "taskAction1",
    "taskId" to "task1",
    "type" to "Create",
    "data" to "Task created",
    "personId" to "person1",
    "date" to now
)

val taskAction2 = hashMapOf(
    "id" to "taskAction2",
    "taskId" to "task2",
    "type" to "Update",
    "data" to "Task updated",
    "personId" to "person2",
    "date" to now
)

val task1 = hashMapOf(
    "id" to "task1",
    "title" to "Sample Task 1",
    "description" to "This is a sample task 1",
    "expirationDate" to now,
    "recurrent" to false,
    "teamName" to "Sample Team",
    "dueDate" to now,
    "teamId" to "team1"
)

val task2 = hashMapOf(
    "id" to "task2",
    "title" to "Sample Task 2",
    "description" to "This is a sample task 2",
    "expirationDate" to now,
    "recurrent" to true,
    "teamName" to "Another Team",
    "dueDate" to now,
    "teamId" to "team2"
)

val taskState1 = hashMapOf(
    "id" to "taskState1",
    "taskId" to "task1",
    "value" to "Open",
    "lastUpdate" to now
)

val taskState2 = hashMapOf(
    "id" to "taskState2",
    "taskId" to "task2",
    "value" to "Closed",
    "lastUpdate" to now
)

val taskTag1 = hashMapOf(
    "id" to "taskTag1",
    "taskId" to "task1",
    "tagId" to "tag1"
)

val taskTag2 = hashMapOf(
    "id" to "taskTag2",
    "taskId" to "task2",
    "tagId" to "tag2"
)

val team1 = hashMapOf(
    "id" to "team1",
    "name" to "Sample Team"
)

val team2 = hashMapOf(
    "id" to "team2",
    "name" to "Another Team"
)

val teamPerson1 = hashMapOf(
    "id" to "teamPerson1",
    "teamId" to "team1",
    "personId" to "person1"
)

val teamPerson2 = hashMapOf(
    "id" to "teamPerson2",
    "teamId" to "team2",
    "personId" to "person2"
)

// Create Lists of HashMaps for each model type
        val attachmentModelList = listOf(
            attachment1,
           attachment2
        )

        attachmentModelList
            .forEach {
                db.collection("Attachments")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "AttachmentSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val commentModelList = listOf(
             comment1,
            comment2
        )

        commentModelList
            .forEach {
                db.collection("Comments")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "CommentSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val messageModelList = listOf(
            message1,
            message2
        )

        messageModelList
            .forEach {
                db.collection("Messages")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "MessageSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val messageStateModelList = listOf(
            messageState1,
            messageState2
        )

        messageStateModelList
            .forEach {
                db.collection("MessageState")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "NotificationsSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val notificationModelList = listOf(
            notification1,
            notification2
        )

        notificationModelList
            .forEach {
                db.collection("Notifications")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "NotificationsSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val personModelList = listOf(
            person1,
            person2
        )

        personModelList
            .forEach {
                db.collection("Persons")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "PersonSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val reviewModelList = listOf(
            hashMapOf("review1" to review1),
            hashMapOf("review2" to review2)
        )

        reviewModelList
            .forEach {
                db.collection("Reviews")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "ReviewSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val tagModelList = listOf(
            tag1,
            tag2
        )

        tagModelList
            .forEach {
                db.collection("Tags")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TagSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val taskActionModelList = listOf(
            taskAction1,
            taskAction2
        )

        taskActionModelList
            .forEach {
                db.collection("TaskActions")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TaskActionSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val taskModelList = listOf(
            task1,
            task2
        )

        taskModelList
            .forEach {
                db.collection("Tasks")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TaskSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val taskStateModelList = listOf(
            taskState1,
            taskState2
        )

        taskStateModelList
            .forEach {
                db.collection("TaskStates")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TaskStateSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val taskTagModelList = listOf(
            taskTag1,
            taskTag2
        )

        taskTagModelList
            .forEach {
                db.collection("TaskTag")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TaskTagSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val teamModelList = listOf(
            team1,
            team2
        )

        teamModelList
            .forEach {
                db.collection("Teams")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TeamSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }

        val teamPersonModelList = listOf(
            teamPerson1,
            teamPerson2
        )

        teamPersonModelList
            .forEach {
                db.collection("TeamPerson")
                    .add( it )
                    .addOnSuccessListener { documentReference ->
                        Log.d(TAG, "TeamPersonSnapshot added with ID: ${documentReference.id}")
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Error adding document", e)
                    }
            }
*/
        googleSignInManager = GoogleSignInManager(this)
        setContent {
            TeamManagementAppTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    //Greeting("Android")
                    //TeamManagementGUI()
                    if(
                        googleSignInManager
                            .firebaseAuth
                            .currentUser == null
                    )
                    LoginScreen(onGoogleSignInClick = {
                        signInLauncher.launch(googleSignInManager.signInIntent)
                    })
                    else
                        TeamManagementGUI()
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TeamManagementAppTheme {
        Greeting("Android")
    }
}