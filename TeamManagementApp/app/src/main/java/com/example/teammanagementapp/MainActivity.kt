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
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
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
            firestore.collection("TeamPerson").document(teamPersonModel.id).set(teamPersonModel)
                .await()
            cnt += 1
        }
    }
}

class MainActivity : ComponentActivity() {

    private lateinit var googleSignInManager: GoogleSignInManager


    @RequiresApi(Build.VERSION_CODES.Q)
    private val signInLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            googleSignInManager.handleSignInResult(result.data) {success ->
                if(success){

                }else{

                }
            }
        }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
                    TeamManagementAppTheme {
                        LoginScreen(
                                firebaseAuth = googleSignInManager.firebaseAuth,
                                signInLauncher = signInLauncher,
                                googleSignInManager = googleSignInManager,
                                onGoogleSignInClick = {
                                signInLauncher.launch(googleSignInManager.signInIntent)
                            })
                    }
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