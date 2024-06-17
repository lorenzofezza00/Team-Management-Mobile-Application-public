package com.example.teammanagementapp

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.teammanagementapp.login.GoogleSignInManager
import com.example.teammanagementapp.login.LoginScreenModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class Factory (context: Context): ViewModelProvider.Factory{
    @RequiresApi(Build.VERSION_CODES.Q)
    val model:TeamManagementModel = (context.applicationContext as? TeamManagementApplication)?.model ?: throw  IllegalArgumentException("Bad Application Class")
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(TeamManagementGUIViewModel::class.java))
            TeamManagementGUIViewModel(model) as T
        else if (modelClass.isAssignableFrom(TaskViewModel::class.java))
            TaskViewModel(model) as T
        else if (modelClass.isAssignableFrom(TaskScreenViewModel::class.java))
            TaskScreenViewModel(model) as T
        else if (modelClass.isAssignableFrom(TeamsViewModel::class.java))
            TeamsViewModel(model) as T
        else if (modelClass.isAssignableFrom(NewTeamViewModel::class.java))
            NewTeamViewModel(model) as T
        else if (modelClass.isAssignableFrom(EditTeamViewModel::class.java))
            EditTeamViewModel(model) as T
        else if (modelClass.isAssignableFrom(ProfileViewModel::class.java))
            ProfileViewModel(model) as T
        else if (modelClass.isAssignableFrom(ChatScreenViewModel::class.java))
            ChatScreenViewModel(model) as T
        else if (modelClass.isAssignableFrom(LoginScreenModel::class.java))
            LoginScreenModel(model) as T
        else throw java.lang.IllegalArgumentException("Unknown ViewModel Class")
    }
}


@RequiresApi(Build.VERSION_CODES.Q)
//@Preview
@Composable
fun TeamManagementGUI (
    vm: TeamManagementGUIViewModel = viewModel(factory = Factory(LocalContext.current)),
    vmTeams: TeamsViewModel = viewModel(factory = Factory(LocalContext.current)),
    vmTaskScreen: TaskScreenViewModel = viewModel(factory = Factory(LocalContext.current)),
    vmProfileScreen: ProfileViewModel = viewModel(factory = Factory(LocalContext.current)),
    vmChatScreen: ChatScreenViewModel = viewModel(factory = Factory(LocalContext.current)),
    firebaseAuth: FirebaseAuth,
    signInLauncher: ActivityResultLauncher<Intent>,
    googleSignInManager: GoogleSignInManager,
    signOut: () -> Unit
) {

    val dbPerson by vmTeams.getPerson().collectAsState(initial = listOf())
//    vmTeams.setCurrProfile(dbPerson, "1")
    vmTeams.setCurrPriofileByMail(dbPerson, firebaseAuth.currentUser?.email!!)
    val currProfile by vmTeams.curr_profile.collectAsState()

    val dbTeams by vmTeams.getTeams().collectAsState(initial = listOf())
    val dbTeamPerson by vmTeams.getTeamPerson().collectAsState(initial = listOf())

    LaunchedEffect(dbTeams, dbTeamPerson, dbPerson, currProfile) {
        val filteredTeamPersons = dbTeamPerson.filter { it.personId == currProfile.id }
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
        val tts = teamsWithMembersAndRoles.map {
            Team(id = it.first.id,
                name = it.first.name,
                description = it.first.description,
                category = it.first.category,
                color = stringToColor(it.first.color),
                image = it.first.image.toUri(),
                invitation_link = it.first.invitation_link,
                creation_date = it.first.creation_date,
                state = TeamState.Default,
                members = it.second.map {
                    Member(it.first.id,
                        Profile(it.second.id,
                            it.second.nickName,
                            stringToColor(it.second.color),
                            if (it.second.image!="")it.second.image.toUri() else null),
                        Role.fromDisplayName(it.first.role)
                    )
                }.toSet().toList())
        }.toList()

        vmTeams.setTeams(tts)
    }


    val navController = rememberNavController()
    val actions = remember(navController) {
        Actions(navController)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopBar(
                navController = navController,
                vmTaskScreen = vmTaskScreen,
                vmProfileScreen = vmProfileScreen,
                vmChatScreen = vmChatScreen
            )
        },
        bottomBar = {
            BottomBarNavigation(
                action = actions,
                navController = navController,
            )
        }
    ) { paddingValues: PaddingValues ->
        Body(paddingValues = paddingValues, navController = navController, snackBar={
            renderSnackbar(
                snackbarHostState = snackbarHostState,
                coroutineScope = coroutineScope
            )
        },  vmTeams = vmTeams,
            vmTaskScreen = vmTaskScreen,
            vmProfileScreen = vmProfileScreen,
            vmChatScreen = vmChatScreen,
            action=actions,
            firebaseAuth = googleSignInManager.firebaseAuth,
            signInLauncher = signInLauncher,
            googleSignInManager = googleSignInManager,
            signOut= signOut)
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        SnackbarHost(hostState = snackbarHostState,
            snackbar = {
                Snackbar(
                    snackbarData = it,
                    containerColor = Color.Red,
                )
            }
        )
    }
}
fun renderSnackbar(snackbarHostState: SnackbarHostState, coroutineScope: CoroutineScope) {
    coroutineScope.launch {
        val action = snackbarHostState.showSnackbar(
            message = "Sorry, you can't modify this team as you are already editing another one. Please finish editing that one or cancel your changes.",
            duration = SnackbarDuration.Long,
            //actionLabel = "Cancel",
            withDismissAction = true
        )

        /*when (action) {
            SnackbarResult.Dismissed -> {
                Log.d("GoogleIO","")
            }
            SnackbarResult.ActionPerformed -> {}
        }*/
    }
}
fun getNavBackStackEntry(navController: NavHostController, route: String): NavBackStackEntry? {
    val backStack = navController.graph
    val destination = backStack.find { it.route == route }
    return navController.getBackStackEntry(destination?.id ?: -1)
}

@SuppressLint("RestrictedApi")
@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    navController : NavHostController,
    vmTaskScreen: TaskScreenViewModel,
    vmProfileScreen: ProfileViewModel,
    vmChatScreen: ChatScreenViewModel
){

    val navSelectedItem by navController.currentBackStack.collectAsState()

    val teams by vmTaskScreen.teams.collectAsState(initial = listOf())
    val action = remember(navController) {
        Actions(navController)
    }
    val currProfile by vmTaskScreen.curr_profile.collectAsState()

    if (navSelectedItem.isNotEmpty()) CenterAlignedTopAppBar(
        title = {
                if (navSelectedItem[navSelectedItem.size-1].destination.route =="home"){
                    if(vmTaskScreen.homeLayout == HomeLayouts.Personal) Text(
                        text = "Personal Tasks"
                    ) else Text(
                        text = "Celendar"
                    )
                }
                else if (navSelectedItem[navSelectedItem.size-1].destination.route =="team")Text(
                    text = "Personal Teams"
                )
                else if (navSelectedItem[navSelectedItem.size-1].destination.route =="team/{teamId}/tasks"){
                    val navBackStackEntry = remember { getNavBackStackEntry(navController, "team/{teamId}/tasks") }
                    val arg: String? = navBackStackEntry?.arguments?.getString("teamId")
                    Text(text = ""+ teams.firstOrNull() { it.id == arg }?.name+" Tasks ")
                }
                else if (navSelectedItem[navSelectedItem.size-1].destination.route =="team/{teamId}/analytics"){
                    val navBackStackEntry = remember { getNavBackStackEntry(navController, "team/{teamId}/analytics") }
                    val arg: String? = navBackStackEntry?.arguments?.getString("teamId")
                    Text(text = ""+ teams.firstOrNull() { it.id == arg }?.name+" Analytics ")
                }
                else if (navSelectedItem[navSelectedItem.size-1].destination.route =="messages") {
                    if(vmChatScreen.chatly == ChatLayouts.ChatListLayout) Text(
                        text = "Messages"
                    ) else Text(
                        text = vmChatScreen.chatWith.name//vmChatScreen.chatWith.username
                    )
                }
                else if (navSelectedItem[navSelectedItem.size-1].destination.route =="profile")Text(
                    text = "Personal profile"
                )
                else if (navSelectedItem[navSelectedItem.size-1].destination.route =="team/profile/{profileId}")Text(
                    text = "Profile"
                )
            }
            ,
        navigationIcon = {
            if (navController.currentBackStackEntry?.destination?.route=="messages" && vmChatScreen.chatly == ChatLayouts.MessagingLayout){
                ChatBackIcon(vmChat = vmChatScreen)
            }
        },
        actions = {
            if (navController.currentBackStackEntry?.destination?.route=="home"){ CalendarIcon(vmTaskScreen)}
            if (navController.currentBackStackEntry?.destination?.route=="profile"){ EditButtonProfile(vmProfileScreen) }
            if (navController.currentBackStackEntry?.destination?.route=="team/{teamId}/tasks")  {
                val navBackStackEntry = remember { getNavBackStackEntry(navController, "team/{teamId}/tasks") }
                val arg: String? = navBackStackEntry?.arguments?.getString("teamId")
                Icon(imageVector = Icons.Default.Analytics,
                    tint = Color.DarkGray, contentDescription = "analytics", modifier = Modifier
                        .padding(end = 16.dp)
                        .clickable {
                            if (arg != null) {
                                action.goAnalytics(arg)
                            }
                        })
            }
            if (navController.currentBackStackEntry?.destination?.route=="team/{teamId}/analytics") {
                val navBackStackEntry =
                    remember { getNavBackStackEntry(navController, "team/{teamId}/analytics") }
                val arg: String? = navBackStackEntry?.arguments?.getString("teamId")
                Icon(imageVector = Icons.Default.Analytics,
                    tint = Color.Blue, contentDescription = "analytics", modifier = Modifier
                        .padding(end = 16.dp)
                        .clickable {
                            if (arg != null) {
                                action.goTaskTeam(arg)
                            }
                        })
            }

            if (navController.currentBackStackEntry?.destination?.route=="messages"){
                IconButton(onClick = { /*TODO*/ }){
                    if(vmChatScreen.chatly == ChatLayouts.ChatListLayout){
                        val image = vmChatScreen.getPersonalImage(currProfile)
                        ImagePic(
                            Profile(id = "x", image = image), //Profile(id = "x", vmChatScreen.myName, stringToColor(vmChatScreen.myColor), null),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                    else if(vmChatScreen.chatly == ChatLayouts.MessagingLayout){
                        var color: Color = Color.Transparent
                        when(vmChatScreen.chatWith.name/*vmChatScreen.chatWith.username*/){
                            "Gianmarco" -> color = Color(0xFFDB4437)
                            "Marco" -> color = Color(0xFF34A853)
                            "Team 2" -> color = Color(0xFF4285F4)
                            "Team 3" -> color = Color(0xFF0F9D58)
                            "New Team" -> color = Color(0xFFEA4335)
                        }
                        /*
                        if(vmChatScreen.chatWith.username == "Gianmarco")
                            color = Color.Red
                        else if(vmChatScreen.chatWith.username == "Alba")
                            color = Color.Green

                         */
                        val team = vmChatScreen.getTeam(vmChatScreen.chatWith.name)
                        ImagePic(
                            team,//Profile("x", vmChatScreen.chatWith.name/*vmChatScreen.chatWith.username*/, color, null),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }
        }
    )
}

@SuppressLint("RestrictedApi")
@Composable
fun BottomBarNavigation(action: Actions, navController: NavHostController) {

    val newSelectedItem by navController.currentBackStack.collectAsState()

    fun getIndex(): Int  {
        return if (newSelectedItem.isNotEmpty()){
            if (newSelectedItem[newSelectedItem.size-1].destination.route == "home")
                0
            else if (newSelectedItem[newSelectedItem.size-1].destination.route == "team" || newSelectedItem[newSelectedItem.size-1].destination.route == "team/{teamId}/tasks" ||newSelectedItem[newSelectedItem.size-1].destination.route == "team/{teamId}/analytics" || newSelectedItem[newSelectedItem.size-1].destination.route == "team/profile/{profileId}")
                1 else if (newSelectedItem[newSelectedItem.size-1].destination.route == "messages")
                    2 else if (newSelectedItem[newSelectedItem.size-1].destination.route == "profile")
                        3
            else 0
        } else 0
    }
    val items = listOf("Home", "Team", "Messages", "Profile")
    val icons = listOf(
        Icons.Default.Home, Icons.Default.People,
        Icons.Default.Send, Icons.Default.Person)
    val navigate: (index:Int)->Unit = {index->
        run {
            if (index == 0) action.goHome() else if (index == 1) action.goTeams() else if (index == 2) action.goMesages() else action.goProfile()

        }
    }
    NavigationBar () {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = getIndex() == index,
                onClick = { navigate(index) },
                icon = { Icon(icons[index], item) },
                label = { Text(item) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = Color.Blue, unselectedIconColor = Color.DarkGray )
            )
        }
    }
}

class Actions(val navCont: NavHostController){

    val goHome: ()->Unit = {
        if (navCont.currentBackStackEntry?.destination?.route!="home") navCont.navigate("home")
    }
    val goTeams:()->Unit = {
        if (navCont.currentBackStackEntry?.destination?.route!="team") navCont.navigate("team")
    }
    val goMesages:()->Unit = {
        if (navCont.currentBackStackEntry?.destination?.route!="messages") navCont.navigate("messages")
    }
    val goProfile:()->Unit = {
        if (navCont.currentBackStackEntry?.destination?.route!="profile") navCont.navigate("profile")
    }
    val goTeamPersonalProfile:(String)->Unit = { id->
         navCont.navigate("team/profile/${id}")
    }
    val goTaskTeam:(String)->Unit = { id ->
        navCont.navigate("team/$id/tasks")
    }

    fun goAnalytics(teamId: String) {
        navCont.navigate("team/$teamId/analytics")
    }


    val navigateBack: (()->Unit)->Unit = {
        navCont.popBackStack()
        it()
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun Body(
    paddingValues: PaddingValues,
    navController: NavHostController,
    snackBar: ()->Unit ,
    vmTeams: TeamsViewModel,
    vmTaskScreen: TaskScreenViewModel,
    vmProfileScreen: ProfileViewModel,
    vmChatScreen: ChatScreenViewModel,
    action: Actions,
    firebaseAuth: FirebaseAuth,
    signInLauncher: ActivityResultLauncher<Intent>,
    googleSignInManager: GoogleSignInManager,
    signOut: ()->Unit) {

    val currProfile by vmTeams.curr_profile.collectAsState()

    NavHost(navController = navController, startDestination = "home", modifier = Modifier.padding(paddingValues)) {
        composable("home") {
            PersonalTaskList(vmTaskScreen)
        }
        composable("calendar") {
            Text( text = "Calendar")
        }

        val uri = "https://www.team-management-mad24.com"

        composable("team",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "$uri/{id}"
                }
            )) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")

            //Text( text = "team")
            Column{
                //Text(text = id ?: "No id passed")
                LaunchedEffect(id) {
                    vmTeams.checkAndShowDialogIfNeeded(id)
                }
                TeamsBody(snackBar, action, vmTeams, id = id)
            }
            //Test(navController)
        }


        composable("team/profile/{profileId}",
            arguments = listOf( navArgument("profileId"){type= NavType.StringType}
            )) {entry ->
            entry.arguments?.getString("profileId")?.let {
                UserProfileScreen(
                    profileId = it,
                    signOut= {signOut()},
                    firebaseAuth = googleSignInManager.firebaseAuth,
                    signInLauncher = signInLauncher,
                    googleSignInManager = googleSignInManager,
                )
            }
        }
        composable("team/{teamId}/tasks" ,
            arguments = listOf( navArgument("teamId"){type= NavType.StringType}
            )) { entry ->
            entry.arguments?.getString("teamId")?.let { TeamTaskList( teamId = it, action) }
            }
        composable("profile") {
            UserProfileScreen(
                vmProfileScreen,
                profileId = currProfile.id,
                signOut,
                googleSignInManager.firebaseAuth,
                signInLauncher,
                googleSignInManager
            )
        }
        composable("messages") {
            ChatScreen(vmChatScreen)
        }
        composable("team/{teamId}/analytics" ,
            arguments = listOf( navArgument("teamId"){type= NavType.StringType}
            )) { entry ->
            entry.arguments?.getString("teamId")?.let { TeamAnalytics( teamId = it) }
        }
    }
}

@Composable
fun Test(navController: NavHostController){
    val actions = remember(navController) {
        Actions(navController)
    }
    Text( text = "team", modifier = Modifier.clickable { actions.goTaskTeam("team1") })
}

