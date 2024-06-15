package com.example.teammanagementapp

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChangeRoleButton(member: Member, showRoles: MutableState<Boolean>, setRole: (value:Role)->Unit) {
    Row(Modifier.width(160.dp)){
        Text(member.role.toString(), style = MaterialTheme.typography.bodyLarge, color = if (showRoles.value) colors[5] else Color.Unspecified)
        if(showRoles.value) {
            Spacer(Modifier.weight(1f))
            Text("▼", color=colors[5], style = MaterialTheme.typography.bodyLarge)
        }
    }

    if(showRoles.value){
        for(r in Role.entries){
            Text(r.toString(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.clickable { setRole(r) })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TeamEdit(vm: EditTeamViewModel = viewModel(factory = Factory(LocalContext.current)), id:String) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            vm.uploadTeamImageAndSaveData(uri)
        }
    }

    val members = vm.members.collectAsState()

    LazyColumn(
        modifier = Modifier
            .height(
                (LocalConfiguration.current.screenHeightDp * 0.75).dp
            )
            .padding(bottom = 16.dp, end = 16.dp, start = 16.dp),
        userScrollEnabled = true
    ) {
        item {
            Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.Bottom) {
                ImagePic(value = Profile("-1", vm.name.value, vm.color.value, vm.image.value), modifier = Modifier.size(128.dp))
                // una volta aggiunta controlla che é ci sia e dai la possibilirà di rimuoverla
                if (vm.image.value == "null".toUri()) {
                    TextButton(onClick = {
                        launcher.launch("image/*")
                    }) {
                        //Text(text = "Select Image", color = Color.LightGray, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyLarge)
                        //Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "camera",
                            tint = Color.LightGray
                        )
                    }
                } else {
                    TextButton(onClick = {
                        vm.removeImage()
                    }) {
                        //Text(text = "Remove Image", color = Color.LightGray, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.bodyLarge)
                        //Spacer(modifier = Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "remove",
                            tint = Color.LightGray
                        )
                    }
                }
            }
            Spacer(Modifier.size(16.dp))
        }
        item {
            OutlinedTextField(
                value = vm.name.value,
                onValueChange = { it -> vm.setTeamName(it) },
                label = { Text(vm.nameError.value.takeIf { it.isNotBlank() } ?: "Team Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = if (vm.nameError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = if (vm.nameError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
        }
        item {
            OutlinedTextField(value = vm.description.value,
                onValueChange = {it  -> vm.setTeamDescription(it)},
                label = { Text(vm.descriptionError.value.takeIf { it.isNotBlank() } ?: "Team Description") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = if (vm.descriptionError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = if (vm.descriptionError.value.isNotBlank()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary ,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
        }
        item {
            OutlinedTextField(
                value = vm.category.value,
                onValueChange = { it -> vm.setTeamCategory(it) },
                label = { Text("*Team Category") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )
            Spacer(modifier = Modifier.size(8.dp))
        }

        items(members.value.toList()){ member ->
            // Todo: Aggiungere quadrati con # team e # tasks
            val showRoles = remember{ mutableStateOf(false) }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    //.shadow(if(showRoles.value){8.dp} else {0.dp}, RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .padding(top = if(showRoles.value){8.dp} else {0.dp}, bottom = if(showRoles.value){8.dp} else {0.dp})
                    .heightIn(min = 56.dp)
                    .animateContentSize()
                    .combinedClickable(
                        onClick = {
                            if(showRoles.value){ showRoles.value = false }
                        },
                        onLongClick = {
                            showRoles.value = true
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(8.dp))
                ImagePic(member.profile, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Text(member.profile.name, style = MaterialTheme.typography.bodyLarge)
                    ChangeRoleButton(member, showRoles, setRole = {role -> vm.setRole(member.id, role)})
                }
                Spacer(modifier = Modifier.weight(1f))
                if(members.value.size>1){
                    TextButton(onClick = { vm.removeTeamMember(member) }) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "remove", tint = colors[4])
                    }
                }
            }
            Spacer(Modifier.size(8.dp))
        }
    }
}