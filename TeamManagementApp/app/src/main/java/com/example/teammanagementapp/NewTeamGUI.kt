package com.example.teammanagementapp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.JoinFull
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel


fun copyInviteLink(context: Context, inviteLink: String) {
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip: ClipData = ClipData.newPlainText("invitation link", inviteLink)
    clipboardManager.setPrimaryClip(clip)
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun NewTeam(vm: NewTeamViewModel = viewModel(factory = Factory(LocalContext.current))){
    val configuration = LocalConfiguration.current
    Dialog(
        onDismissRequest = { vm.setNewTeamDialog(false) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
    ) {
        Surface(
            modifier = Modifier.width(
                (configuration.screenWidthDp *
                        if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) {0.9}
                        else {0.6}).dp
            ),
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    vm.setNewTeamDialog(false)
                }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "cancel",
                        tint = colors_2[2]
                    )
                }
                Text(
                    text = "New Team",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = {
                    if (vm.validate()) {
                        //vm.addNewTeam()
                        vm.addTeam()
                        vm.setNewTeamDialog(false)
                    }
                }) {
                    Text(
                        text = "Add",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

            }
            Spacer(Modifier.size(8.dp))
            if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                Row(modifier = Modifier.padding(top = 16.dp)) {
                    ChangeImage(
                        vm, modifier = Modifier
                            .weight(1f)
                            .padding(8.dp)
                    )
                    FormContent(
                        vm, modifier = Modifier
                            .weight(1f)
                            .padding(8.dp)
                    )
                }
            } else {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    ChangeImage(vm, modifier = Modifier.padding(8.dp))
                    FormContent(vm, modifier = Modifier.padding(8.dp))
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChangeImage(vm: NewTeamViewModel, modifier: Modifier) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            vm.uploadTeamImageAndSaveData(uri)
        }
    }
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.Bottom){
            ImagePic(Profile("x", vm.name.value, vm.color.value, vm.image.value), modifier = Modifier.size(128.dp))
            // una volta aggiunta controlla che é ci sia e dai la possibilirà di rimuoverla
            if (vm.image.value == null){
                TextButton(onClick = {
                    launcher.launch("image/*")
                }) {
                    //Text(text = "Select Image", color = Color.LightGray, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyLarge)
                    //Spacer(modifier = Modifier.size(8.dp))
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "camera", tint= Color.LightGray)
                }
            }
            else{
                TextButton(onClick = {
                    vm.removeImage()
                }) {
                    //Text(text = "Remove Image", color = Color.LightGray, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyLarge)
                    //Spacer(modifier = Modifier.size(8.dp))
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "remove", tint= Color.LightGray)
                }
            }
        }

    }

}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FormContent(vm: NewTeamViewModel, modifier: Modifier) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        OutlinedTextField(
            value = vm.name.value,
            onValueChange = { it -> vm.setTeamName(it) },
            label = { Text(vm.nameError.value.takeIf { it.isNotBlank() } ?: "Team Name") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.nameError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = if (vm.nameError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        )
        OutlinedTextField(
            value = vm.description.value,
            onValueChange = { it -> vm.setTeamDescription(it) },
            label = {
                Text(vm.descriptionError.value.takeIf { it.isNotBlank() } ?: "Team Description")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (vm.descriptionError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = if (vm.descriptionError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        )

        OutlinedTextField(
            value = vm.category.value,
            onValueChange = { it -> vm.setTeamCategory(it) },
            label = { Text("*Team Category") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.primary
            )
        )
        Spacer(modifier = Modifier.size(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InvitationLinkButton(vm.invitation_link.value)
        }
    }
}

@Composable
fun InvitationLinkButton(link: String) {
    val context = LocalContext.current
    TextButton( onClick = { copyInviteLink(context, link) }) {
        Text(text = "Copy Link",color = Color.LightGray, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.size(8.dp))
        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "copy link", tint= Color.LightGray)

    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeamButton(vm: TeamsViewModel){
    FloatingActionButton(modifier = Modifier
        .heightIn(48.dp),
        //.alpha(0.5f),
        containerColor = Color.White,
        /*
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE5EBEF),
        )*/
        onClick = { vm.setNewTeamDialog(true) }) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Create a New Team", style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.weight(1f))
                Badge(
                    modifier = Modifier
                        .size(32.dp),
                    containerColor = Color.LightGray
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "add"
                    )
                }
            }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun JoinTeam(
    vm: TeamsViewModel = viewModel(factory = Factory(LocalContext.current)),
    teamName: String,
    joinTeam: ()->Unit
){
    val configuration = LocalConfiguration.current



    Dialog(
        onDismissRequest = { vm.setJoinTeamDialog(false) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
    ) {
        Surface(
            modifier = Modifier.width(
                (configuration.screenWidthDp *
                        if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) {0.9}
                        else {0.6}).dp
            ),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top=16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Join Team",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )

                }
                Spacer(Modifier.size(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp)){
                    Text(text = "Do you want to join team ${teamName} as ${Role.Observer.name}?",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
                Row(
                    modifier = Modifier.width(180.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        vm.setJoinTeamDialog(false)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "cancel",
                            tint = colors_2[2]
                        )
                    }
                    TextButton(onClick = {
                        joinTeam()
                        vm.setJoinTeamDialog(false)
                    }) {
                        Text(
                            text = "Join",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                }

            }
            Spacer(Modifier.size(8.dp))
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinTeamButton(vm: TeamsViewModel){
    FloatingActionButton(modifier = Modifier
        .heightIn(48.dp),
        //.alpha(0.5f),
        containerColor = Color.White,
        /*
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE5EBEF),
        )*/
        onClick = { vm.setJoinTeamDialog(true) }) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Join a New Team", style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.weight(1f))
            Badge(
                modifier = Modifier
                    .size(32.dp),
                containerColor = Color.LightGray
            ) {
                Icon(
                    imageVector = Icons.Default.JoinFull,
                    contentDescription = "join"
                )
            }
        }
    }
}
