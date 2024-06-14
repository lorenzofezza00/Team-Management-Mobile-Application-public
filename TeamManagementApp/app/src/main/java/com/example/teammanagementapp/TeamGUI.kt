package com.example.teammanagementapp

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.res.Configuration
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewModelScope
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import co.yml.charts.common.extensions.isNotNull
import coil.compose.AsyncImage
import com.lightspark.composeqr.QrCodeView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random


@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun TeamsBody(
    snackBar: ()->Unit = {},
    action: Actions,
    vmT: TeamsViewModel = viewModel(factory = Factory(LocalContext.current)),
    vmN: NewTeamViewModel = viewModel(factory = Factory(LocalContext.current)),
    vmE: EditTeamViewModel = viewModel(factory = Factory(LocalContext.current)),
    id: String? = null
){
    val teams by vmT.teams.collectAsState()
    val curr_profile by vmT.curr_profile.collectAsState()
    val delayDuration = 100L
    val visibleState = remember { mutableStateListOf<Boolean>() }
    val oldSize = remember { mutableStateOf(-1) }
    var newTeamDialog = vmT.newTeamDialog.collectAsState()
    var joinTeamDialog = vmT.joinTeamDialog.collectAsState()

    if (newTeamDialog.value == false) {
        LaunchedEffect(key1 = teams.size) {
            visibleState.clear()
            teams.forEachIndexed { index, _ ->
                visibleState.add(false)
                delay(delayDuration)
                visibleState[index] = true
            }
            visibleState.add(false)
            delay(delayDuration)
            visibleState[teams.size] = true
            oldSize.value = teams.size
        }
    }
    Column {
        // SrcBar()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            userScrollEnabled = true,
        ) {
            items(teams.size){
                AnimatedVisibility(
                    visible = visibleState.getOrNull(it) == true,
                    enter = slideInHorizontally(),
                    exit = slideOutHorizontally()) {
                    Box(modifier = Modifier
                        .padding(bottom = 8.dp)) {
                        TeamCard(snackBar, action, vmT, teams[it], vmE)
                    }
                }
            }
            item {
                AnimatedVisibility(
                    visible = visibleState.getOrNull(teams.size) == true,
                    enter = slideInHorizontally(),
                    exit = slideOutHorizontally()) {
                    AddTeamButton(vmT)
                }
            }
        }
    }
    if (newTeamDialog.value == true) {
        if (vmN.areAllFieldsEmpty()) {
            val id = UUID.randomUUID().toString()
            vmN.setTeamIdValue(id)
            vmN.setTeamName("New Team")
            vmN.setTeamMembers(
                listOf(Member(UUID.randomUUID().toString(),
                    Profile(curr_profile.id, curr_profile.nickName,
                        stringToColor(curr_profile.color),
                        null)
                ))
            )
            vmN.setInvitationLink("https://www.team-management-mad24.com/${id}")
        }
        Log.d("NewT", "NewT")
        NewTeam(vmN)
    }
    if (joinTeamDialog.value == true && id != null) {
        val teamName = vmT.getTeams().collectAsState(initial = listOf()).value.find { it.id == id }?.name //teams.find { it.id ==  id}?.name
        if (teamName != null){
            JoinTeam(vmT, teamName, { vmT.joinTeam(id, curr_profile.id) })
        }
    }
    val link = vmT.qrDialog.value
    Log.d("link", link.toString())
    if (link != null){
        QRDialog(link, { vmT.setQrDialogValue(null) })
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamCard(
    snackBar: () -> Unit,
    action: Actions,
    vm: TeamsViewModel,
    team: Team,
    vmE: EditTeamViewModel){
    val degrees: Float by animateFloatAsState(
        when(team.state) {
            TeamState.Expanded -> 0f
            TeamState.Edit -> 0f
            else -> 90f
        })

    val modifier = if(team.state == TeamState.Default) {
        Modifier
            .heightIn(48.dp)
            .animateContentSize()
            .clickable { action.goTaskTeam(team.id) }
    } else {
        Modifier
            .heightIn(48.dp)
            .animateContentSize() }

    Card(modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE5EBEF)
        ),
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            //if (team.state.value != TeamState.Edit){
                Text(text = team.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 20.sp
                    ),
                    modifier = Modifier.weight(2f)
                )
            //}
            Spacer(Modifier.weight(1f))
            Box(){
                MembersRow(members = team.members, visible = (team.state == TeamState.Default))
                SettingsRow(snackBar, vm = vm, team = team, visible = (team.state == TeamState.Expanded || team.state == TeamState.Edit), vmE)
            }
            Badge(
                modifier = Modifier
                    .size(32.dp)
                    .clickable {
                        if (team.state == TeamState.Expanded ||
                            team.state == TeamState.Edit
                        ) {
                            vmE.resetFields()
                            vm.setTeamState(team.id, TeamState.Default)
                        } else {
                            vm.setTeamState(team.id, TeamState.Expanded)
                        }
                    }
                    .rotate(degrees),
                containerColor = Color.LightGray
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "settings"
                )
            }
        }
        when (team.state) {
            TeamState.Expanded -> ShowTeamDetails(team, action, vm)
            TeamState.Edit -> {
                if (vmE.areAllFieldsEmpty()){
                    vmE.setTeamName(team.name)
                    vmE.setTeamDescription(team.description)
                    vmE.setTeamCategory(team.category)
                    vmE.setTeamImage(team.image)
                    vmE.setTeamColor(team.color)
                    vmE.setTeamMembers(team.members)
                    vmE.setTeamOldMembers(team.members)
                    vmE.setInvitationLink(team.invitation_link)
                }
                TeamEdit(vmE, id = team.id)
            }
            else -> {}
        }
    }
}

@Composable
fun ShowTeamDetails(team: Team, action: Actions, vm: TeamsViewModel) {
    val curr_profile by vm.curr_profile.collectAsState()
    val allPeople by vm.people.collectAsState(initial = listOf())
    Column(
        modifier = Modifier
            .padding(16.dp, top = 0.dp)
            .heightIn(
                min = 48.dp,
                max = min(
                    (team.members.size * (56 + 8) + 128 + 24).dp,
                    (LocalConfiguration.current.screenHeightDp * 0.75).dp
                )
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(end = 16.dp),
            verticalAlignment = Alignment.Bottom){
            ImagePic(team, modifier = Modifier.size(128.dp))
            Spacer(modifier = Modifier.size(16.dp))
            Column (modifier = Modifier.fillMaxWidth()){
                Text(text = team.description, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.size(8.dp))
                if(team.category.isNotBlank()){
                    Row(
                        modifier = Modifier
                            //.padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Label,
                            contentDescription = null,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Text(
                            text = team.category,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 8.dp, end=8.dp)
                        )
                    }
                }
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 8.dp),
            userScrollEnabled = true,
        ) {
            items(team.members.toList()){ member ->
                println("IDDDD  " + member)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .height(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .clickable {
                            if (member.profile.id != curr_profile.id) action.goTeamPersonalProfile(
                                member.profile.id
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.size(8.dp))

                    ImagePic(member.profile, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.size(16.dp))
                    Column {
                        Text(if (member.profile.id!= curr_profile.id)member.profile.name else "You", style = MaterialTheme.typography.bodyLarge)
                        Text(member.role.toString(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.size(8.dp))
            }
            item { Spacer(Modifier.size(8.dp)) }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    showDialog: Boolean,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onCancelDelete,
            title = { Text("Delete Team") },
            text = { Text("Are you sure you want to delete the team? All the team infos and tasks will be deleted.") },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirmDelete()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        onCancelDelete()
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MembersRow(members: List<Member>, visible: Boolean){
    val delayDuration = 100L
    Row(
        modifier = Modifier.width(96.dp),
        horizontalArrangement = Arrangement.spacedBy(-16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val visibleState = remember { mutableStateListOf<Boolean>() }
        LaunchedEffect(visible) {
            if (visible) {
                // Handle visibility entering
                visibleState.clear()
                members.take(3).forEachIndexed { index, _ ->
                    visibleState.add(false)
                    delay(delayDuration)
                    visibleState[index] = true
                }
                if (members.size > 3) {
                    delay(delayDuration)
                    visibleState.add(true)
                }
            } else {
                // Handle visibility exiting
                visibleState.indices.reversed().forEach { index ->
                    delay(delayDuration)
                    visibleState[index] = false
                }
            }
        }

        members.take(3).forEachIndexed { index, member ->
            AnimatedVisibility(
                visible = visibleState.getOrNull(index) == true,
                enter = scaleIn(),
                exit = scaleOut()) {
                ImagePic(value = member.profile, modifier = Modifier.size(32.dp))
            }
        }
        if (members.size > 3) {
            AnimatedVisibility(
                visible = visibleState.getOrNull(3) == true,
                enter = scaleIn(),
                exit = scaleOut()) {
                Box(
                    modifier = Modifier
                        .size(32.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "more",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun QRDialog(invLink: String, closeDialog: () -> Unit){
    val configuration = LocalConfiguration.current
    Dialog(
        onDismissRequest = { closeDialog() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
    ) {
        Surface(
            modifier = Modifier
                .size(
                    (configuration.screenWidthDp *
                            if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) { 0.9 }
                            else { 0.45 }).dp
                )
                .padding(16.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                QrCodeView(
                    data = invLink,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SettingsRow(snackBar: () -> Unit, vm: TeamsViewModel = viewModel(), team: Team, visible: Boolean, vmE: EditTeamViewModel) {
    val context = LocalContext.current
    val delayDuration = 100L
    val settingsIcons = listOf(Icons.Default.Share, Icons.Default.Delete, Icons.Default.Edit)
    var deleteDialog by remember { mutableStateOf(false) }
    var color by remember { mutableStateOf(Color.Black) }
    val animatedColor by animateColorAsState(targetValue = color)

    val scope = rememberCoroutineScope()

    DeleteConfirmationDialog(deleteDialog,
        onConfirmDelete =  {
            vm.deleteTeam(team.id)
            //vm.removeTeam(team.id)
            deleteDialog = !deleteDialog } ,
        onCancelDelete =  {
            deleteDialog = !deleteDialog }
    )
    Row(
        modifier = Modifier
            .width(96.dp)
            .padding(end = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val visibleState = remember { mutableStateListOf<Boolean>() }
        LaunchedEffect(visible) {
            if (visible) {
                // Handle visibility entering
                visibleState.clear()
                settingsIcons.forEachIndexed { index, _ ->
                    visibleState.add(false)
                    delay(delayDuration)
                    visibleState[index] = true
                }
            } else {
                // Handle visibility exiting
                visibleState.indices.reversed().forEach { index ->
                    delay(delayDuration)
                    visibleState[index] = false
                }
            }
        }

        settingsIcons.forEachIndexed { index, icon ->
            AnimatedVisibility(
                visible = visibleState.getOrNull(index) == true,
                enter = scaleIn(),
                exit = scaleOut()) {
                when(icon){
                    Icons.Default.Delete -> {
                        Icon(
                            imageVector = icon,
                            contentDescription = icon.name,
                            modifier = Modifier.clickable {
                                if (team.state != TeamState.Edit) {
                                    deleteDialog = !deleteDialog
                                } else {
                                    scope.launch {
                                        color = Color.Red
                                        delay(500)
                                        color = Color.Black
                                    }
                                }
                            },
                            tint = animatedColor,
                        )
                    }
                    Icons.Default.Share -> {
                        Icon(
                            imageVector = icon,
                            contentDescription = icon.name,
                            modifier = Modifier.combinedClickable(
                                onClick = {
                                    copyInviteLink(
                                        context,
                                        team.invitation_link
                                    )
                                },
                                onLongClick = {
                                    vm.setQrDialogValue(team.invitation_link)
                                }
                            )
                        )
                    }
                    Icons.Default.Edit -> {
                        Icon(
                            imageVector = icon,
                            contentDescription = icon.name,
                            modifier = Modifier.clickable {
                                if (team.state == TeamState.Edit) {
                                    //vmE.updateTeam(team.id)
                                    vmE.updateTeam(team.id)
                                } else {
                                    if(team.state == TeamState.Expanded && vm.teams.value.any { it.state == TeamState.Edit } == true){
                                        snackBar()
                                    }
                                    else{
                                        vm.setTeamState(team.id, TeamState.Edit)
                                    }
                                }
                            },
                            tint = if (team.state == TeamState.Edit &&
                                icon == Icons.Default.Edit
                            )
                                Color.Blue
                            else Color.Black
                        )
                    }
                }
                /*
                if (icon == Icons.Default.Share || icon == Icons.Default.Delete) {
                    Icon(
                        imageVector = icon,
                        contentDescription = icon.name,
                        modifier = Modifier.clickable {
                            when (icon) {
                                Icons.Default.Share -> copyInviteLink(
                                    context,
                                    team.invitation_link
                                )

                                Icons.Default.Delete -> {
                                    if (team.state != TeamState.Edit ){ deleteDialog = !deleteDialog }
                                }
                            }
                        },
                        tint = if (team.state == TeamState.Edit &&
                            icon == Icons.Default.Edit
                        )
                            Color.Blue
                        else Color.Black
                    )
                }
                else {
                    Icon(
                        imageVector = icon,
                        contentDescription = icon.name,
                        modifier = Modifier.clickable {
                            if (team.state == TeamState.Edit) {
                                //vmE.updateTeam(team.id)
                                vmE.updateTeam(team.id)
                            } else {
                                if(team.state == TeamState.Expanded && vm.teams.value.any { it.state == TeamState.Edit } == true){
                                    snackBar()
                                }
                                else{
                                    vm.setTeamState(team.id, TeamState.Edit)
                                }
                            }
                        },
                        tint = if (team.state == TeamState.Edit &&
                            icon == Icons.Default.Edit
                        )
                            Color.Blue
                        else Color.Black
                    )
                }*/
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("ResourceType")
@Composable
fun ImagePic(value: Displayable, modifier: Modifier = Modifier) {
    println("IMAGEEE"+ value.image)
    val image = if (value.image=="null".toUri())  null else value.image
    if (image.isNotNull()) {
        Box(modifier = modifier
            .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = value.image,
                contentDescription = "image",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop,
            )
        }
    }
    else {
        BoxWithConstraints(modifier = modifier
            .background(
                color = value.color,
                shape = CircleShape
            ),
            contentAlignment = Alignment.Center
        ){
            val fontSize = (maxWidth.value / 2).sp
            Text(text = value.name
                .takeIf { it.isNotEmpty() }
                ?.first()?.uppercase() ?: "", color = Color.White,
                fontSize = fontSize)
        }
    }
}
