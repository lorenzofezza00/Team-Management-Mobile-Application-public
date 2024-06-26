package com.example.teammanagementapp


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teammanagementapp.calendar.Calendar
import com.example.teammanagementapp.models.TaskModel
import com.google.firebase.Timestamp
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit


@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun PersonalTaskList(vm: TaskScreenViewModel = viewModel(factory = Factory(LocalContext.current))){


    //val scrollState = rememberLazyListState()

    val listOfTask by vm.unfilteredTasks.collectAsState(initial = listOf())
    val taskAssignees by vm.tasksAssignees.collectAsState(initial = listOf())
    val currProfile by vm.curr_profile.collectAsState()
    val taskAssigneesFiltered = taskAssignees.filter { it.personId== currProfile.id }.map { it.taskId }//"WbuJukWBbRGFOFOOkdP1" }.map { it.taskId }
    val taskAssignedToMe = listOfTask.filter { taskAssigneesFiltered.contains(it.id) &&  it.status!=TeamManagementModel.TaskState.BackLog}



    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {

        if (vm.homeLayout == HomeLayouts.Calendar)
            BackProfileHandler {
                vm.setLayout( HomeLayouts.Personal)
            }
        Divider(
            color = Color.LightGray,
            thickness = 2.dp,
            modifier = Modifier.fillMaxWidth(1f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val isScreenWide = maxWidth > maxHeight
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = if (isScreenWide) Alignment.CenterStart else Alignment.TopCenter
            ){

                if (isScreenWide) {
                    PersonalRowLayout(vm, taskAssignedToMe)
                } else {
                    PersonalColumnLayout(vm, taskAssignedToMe)
                }
            }

        }
        //----
        /*
        SearchBar()
        if(vm.ly == Layouts.Calendar) {
            Calendar()
        }
        TaskCardList(/*tasklist = myTaskList, */vm,scrollState)

         */

    }
}
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun PersonalRowLayout(vm: TaskScreenViewModel, listOfTask: List<TaskModel>) {
    //val scrollState = rememberLazyListState()

    Row(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(if (vm.homeLayout == HomeLayouts.Personal) 1f else 1 / 2f)

        ) {
            //SearchBarSample()
            TaskCardList(vm, listOfTask)
        }
        if(vm.homeLayout == HomeLayouts.Calendar){
            Column(
                modifier = Modifier
                    //.fillMaxHeight()
                    .weight(1 / 2f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            ) {
                Calendar(startPeriod = vm.startPeriod, endPeriod = vm.endPeriod)
            }
        }

    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun PersonalColumnLayout(vm: TaskScreenViewModel, listOfTask: List<TaskModel>) {

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
       // SearchBarSample()
        if(vm.homeLayout == HomeLayouts.Calendar) {
            Spacer(modifier = Modifier.height(8.dp))
            Calendar(startPeriod = vm.startPeriod, endPeriod = vm.endPeriod)
        }
        TaskCardList(vm, listOfTask)
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun CalendarIcon(vm: TaskScreenViewModel ){
    Icon(imageVector = Icons.Default.CalendarMonth,
        contentDescription = "Calendar",
        modifier = Modifier
            .size(48.dp)
            .padding(end = 16.dp)
            .clickable {
                run {
                    if (vm.lastTaskSelected.value != "") {
                        //vm.selectTask(false, vm.lastTaskSelected.value)
                        //vm.updateLastTaskSelected("")
                        //vm.updatePeriod(null, null)
                    }
                    if (vm.homeLayout == HomeLayouts.Personal) vm.setLayout(HomeLayouts.Calendar)
                    else if (vm.homeLayout == HomeLayouts.Calendar) {vm.updateLastTaskSelected("");vm.setLayout(HomeLayouts.Personal)}

                }
            },
        tint = if(vm.homeLayout == HomeLayouts.Personal) Color.Black else Color.Blue
    )
}

fun selectFilter(name: String) {
    when(name) {
        "All" -> {}
        "State" -> {}
        "Tag" -> {}
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun TaskCardList(vm: TaskScreenViewModel, listOfTask: List<TaskModel>) {

    var scrollState by remember { mutableStateOf(LazyListState()) }
    var editTask by remember { mutableStateOf(false) }
    var indexToModify by remember { mutableLongStateOf(-1L) }
    var taskToModify by remember { mutableStateOf<TaskModel?>(null) }

    LaunchedEffect(vm.scrollposition) {
        scrollState.animateScrollToItem(vm.scrollposition)
    }
    if(editTask){

        Dialog(onDismissRequest = { editTask = false }){
            Surface(shape = MaterialTheme.shapes.medium
                ){
                    Column(
                        modifier = Modifier
                            .height(400.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceAround
                    ) {
                        Text(
                            text = "Edit Task",
                            style = androidx.compose.ui.text.TextStyle(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        )
                        TaskPreview(listOfTask.first{it.id == taskToModify?.id})
                    }
                }

        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        state = scrollState
    ) {
        itemsIndexed(listOfTask) { index, task ->

            if (vm.lastTaskSelected.value == task.id && vm.lastTaskSelected.value != "") {
                vm.updatePeriod(
                    task.dueDate
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        ?.toLocalDateTime(),
                    task.expirationDate
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        ?.toLocalDateTime(),
                )
            }




            Column {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()

                        .drawBehind {
                            drawRect(
                                color = Color.White,
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, size.height)
                            )
                        }
                        .drawBehind {
                            val startDate = task.dueDate
                                ?.toInstant()
                                ?.atZone(ZoneId.systemDefault())
                                ?.toLocalDateTime()
                            val endDate = task.expirationDate
                                ?.toInstant()
                                ?.atZone(ZoneId.systemDefault())
                                ?.toLocalDateTime()

                            if (startDate != null && endDate != null) {
                                val now = LocalDateTime.now()
                                val totalDuration = ChronoUnit.MINUTES.between(startDate, endDate)
                                val elapsedDuration = ChronoUnit.MINUTES.between(startDate, now)
                                val fractionElapsed = Math.min(elapsedDuration.toFloat() / totalDuration, 1f)
                                if (fractionElapsed > 0) {
                                    val width =  size.width * fractionElapsed
                                    println("" + index + "  "+width)

                                    drawRect(
                                        color =  if (task.status==TeamManagementModel.TaskState.Done)Color(0xFF22dd88).copy(0.5f) else Color(0xFF89D0FF).copy(alpha = 0.5f),
                                        topLeft = Offset(0f, 0f),
                                        size = Size(width, size.height)
                                    )
                                }
                            }
                        }
                        .clickable {


                            vm.updateLastTaskSelected(task.id)

                            vm.updatePeriod(
                                task.dueDate
                                    ?.toInstant()
                                    ?.atZone(ZoneId.systemDefault())
                                    ?.toLocalDateTime(),
                                task.expirationDate
                                    ?.toInstant()
                                    ?.atZone(ZoneId.systemDefault())
                                    ?.toLocalDateTime(),
                            )

                            vm.setLayout(HomeLayouts.Calendar)
                            vm.setScrollPosition(index)


                        },
                    elevation = CardDefaults.cardElevation(1.dp),
                    colors = CardDefaults.cardColors(if(task.id == vm.lastTaskSelected.value) Color.Blue else Color.Transparent),
                    shape = RoundedCornerShape(0.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${task.teamName} - ${task.status} - ${task.title}",
                                modifier = Modifier.padding(start = 24.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (task.id == vm.lastTaskSelected.value) Color.White else Color.Black
                            )
                            Icon(
                                imageVector = if (task.status!=TeamManagementModel.TaskState.Done)Icons.Default.NavigateNext else Icons.Default.Archive,
                                contentDescription = "ChangeStatus",
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(48.dp)
                                    .clickable {
                                        if (task.status != TeamManagementModel.TaskState.Done) {
                                            vm.setNextStatusValue(
                                                task
                                            )
                                            vm.addToHistory(
                                                task,
                                                TeamManagementModel.TaskActionType.StateChange,
                                                vm.getNextTaskStatus(task.status).name,
                                                vm.curr_profile.value.id
                                            )
                                        }
                                        else {
                                            vm.setStatusValue(task, TeamManagementModel.TaskState.BackLog)
                                            vm.addToHistory(
                                                task,
                                                TeamManagementModel.TaskActionType.StateChange,
                                                TeamManagementModel.TaskState.BackLog.name,
                                                vm.curr_profile.value.id
                                            )
                                        }
                                    },
                                tint = if (task.id == vm.lastTaskSelected.value) Color.White else Color.Black
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text =  if (ChronoUnit.DAYS.between(
                                        task.expirationDate.toInstant()
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDateTime(),
                                        LocalDateTime.now()
                                    )
                                        .toInt() == 0
                                ) "expires today"
                                else if (task.expirationDate > Timestamp.now()){
                                    "Due to:  ${
                                        task.expirationDate.toInstant().atZone(ZoneId.systemDefault())
                                            ?.toLocalDateTime()?.let { formatterDate(it) }
                                    }"
                                }
                                else{
                                    "Expired"
                                },
                                modifier = Modifier.padding(start = 24.dp, bottom = 10.dp),
                                fontSize = 20.sp,
                                color = if (task.id == vm.lastTaskSelected.value) Color.White else Color.Black,
                                textAlign = TextAlign.Center
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit task",
                                modifier = Modifier
                                    .padding(end = 29.dp, bottom = 10.dp)
                                    //.size(48.dp)
                                    .clickable {
                                        indexToModify = (index + 1).toLong()
                                        taskToModify = task
                                        editTask = true
                                    },
                                tint = if (task.id == vm.lastTaskSelected.value) Color.White else Color.Black
                            )
                        }
                    }

                }
                Spacer(modifier = Modifier.height(8.dp))
            }

        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatterDate(date: LocalDateTime): String {
    return date.format(DateTimeFormatter.ofPattern("MMM, d  HH:mm"))
}