package com.example.teammanagementapp

import android.content.ContentValues
import android.content.ContentValues.TAG
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pageview
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TaskActionModel
import com.example.teammanagementapp.models.TaskModel
import com.example.teammanagementapp.models.TaskPersonModel
import com.example.teammanagementapp.models.TaskStateModel
import com.example.teammanagementapp.models.TeamModel
import com.example.teammanagementapp.searchbar.SearchBarSample
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.delay
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID
import kotlin.math.roundToInt


enum class HomeLayouts {
    Personal,
    Calendar
}

@RequiresApi(Build.VERSION_CODES.Q)
class TaskScreenViewModel(val model:TeamManagementModel): ViewModel() {
    val curr_profile: StateFlow<PersonModel> = model.curr_profile
    var homeLayout by mutableStateOf(HomeLayouts.Personal)
        private set
    fun setLayout(ly:HomeLayouts) { homeLayout = ly}

    val unfilteredTasks: Flow<List< TaskModel>> = model.getTasks()
    val teams: Flow<List< TeamModel>> = model.getTeams()
    val tasksAssignees = model.getTaskPerson()
    val teamPerson = model.getTeamPerson()


    val tasksState: Flow<List< TaskStateModel>> = model.getTaskState()

    private val _taskSections = mutableStateListOf("All", "Todo", "In Progress", "In Revision", "Done")
    val taskSections: List<String> get() = _taskSections
    fun addSection(value: String){
        _taskSections.add(value)
    }
    fun removeSection(value: String) {
        _taskSections.remove(value)
    }
    var expanded by mutableIntStateOf(-1)
        private set
    fun setExpandedSection(value: Int){
        expanded = value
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

    fun add(teamId:String, teamName: String, personModel: PersonModel){
        val task = TaskModel(
            id = UUID.randomUUID().toString(),
            teamId = teamId,
            teamName = teamName,
            title = "New Task",
            description = "New Description"
        )
        viewModelScope.launch {
            model.addTask(task).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "Task added successfully")
                    addNewAssignee(task, personModel.id)
                    setExpandedSection(TeamManagementModel.TaskState.BackLog.ordinal)
                } else {
                    Log.w(ContentValues.TAG, "Error creating task")
                }
            }
        }
    }

    fun getPrevTaskStatus(status:TeamManagementModel.TaskState) = model.getPrevTaskStatus(status.name)
    fun getNextTaskStatus(status:TeamManagementModel.TaskState) = model.getNextTaskStatus(status.name)


    fun setNextStatusValue(task: TaskModel ){
        var expDate = task.expirationDate;

        val oneWeekInSeconds = 7 * 24 * 60 * 60;
        val oneWeekLater = Timestamp(Timestamp.now().seconds + oneWeekInSeconds, Timestamp.now().nanoseconds);

        if (task.status==TeamManagementModel.TaskState.BackLog && task.expirationDate <= Timestamp.now()){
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
            task.dueDate,
            status = getNextTaskStatus(task.status),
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

    fun setPrevStatusValue(task: TaskModel  ) {

        val taskUpdated = TaskModel(
            task.id,
            task.title,
            task.description,
            task.expirationDate,
            task.recurrent,
            task.teamName,
            task.teamId,
            task.dueDate,
            status = getPrevTaskStatus(task.status),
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

    fun addToHistory(task: TaskModel, type: TeamManagementModel.TaskActionType, data:String, personId:String) {
        val actionToAdd = TaskActionModel(
            UUID.randomUUID().toString(),
            task.id,
            type.name,
            data,
            personId
        )
        viewModelScope.launch {
            model.addTaskAction(actionToAdd).collect { result ->
                if (result.isNotEmpty()) {
                    Log.d(ContentValues.TAG, "History updated successfully")
                } else {
                    Log.w(ContentValues.TAG, "Error updating task")
                }
            }
        }
    }

    //fun selectTask(value: Boolean, idx: Long) =model.selectTask(value, idx)

    var lastTaskSelected: MutableState<String> = mutableStateOf( "")
    fun updateLastTaskSelected(value: String) {
        this.lastTaskSelected.value = value
    }

    var startPeriod by mutableStateOf<LocalDateTime?>(null)
    var endPeriod by mutableStateOf<LocalDateTime?>(null)
    fun updatePeriod(start: LocalDateTime?, end: LocalDateTime?) {
        this.startPeriod = start
        this.endPeriod = end
    }

    var scrollposition by mutableIntStateOf(0)
    fun setScrollPosition(value: Int){
        this.scrollposition = value
    }



    var text by mutableStateOf("")
        private set

    fun setTextValue(value: String) {
        text = value
    }

//    var filters by mutableStateOf(FilterUtils.getFilters())
//        private set
//
//    fun setFiltersValue(value: List<FilterUtils>) {
//        filters = value
//    }
//
//    var tasks by mutableStateOf(model.stubList())
//        private set
//
//    fun setTasksValue(value: List<com.example.teammanagementapp.utils.classes.Task>) {
//        tasks = value
//    }

    var active by mutableStateOf(false)
        private set

    fun setActiveValue(value: Boolean) {
        active = false
    }

}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun TeamTaskList(teamId: String = "DrIBjsezrcmk7x0Vf7Ie", action: Actions, vm: TaskScreenViewModel = viewModel(factory = Factory(LocalContext.current)), vmGeneral: TeamManagementGUIViewModel = viewModel(factory = Factory(LocalContext.current))) {

    val teams by vm.teams.collectAsState(initial = listOf())

    val teamDetail = if (teams.isNotEmpty()) teams.first { it.id == teamId } else TeamModel()
    val tasks by vmGeneral.tasks.collectAsState(listOf())
    println(tasks)
    val teamTasks =tasks.filter { it.teamId==teamId }
    println("TEAM TASK"+teamTasks)
    val me by vm.curr_profile.collectAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
    ) {
//        Row(Modifier.fillMaxWidth()){
//            Text(text = teamDetail.name, style = MaterialTheme.typography.headlineLarge)
//            Spacer(Modifier.weight(1f))
//            TextButton(onClick = { action.goAnalytics(teamId)}) {
//                Icon(imageVector = Icons.Default.Analytics, contentDescription = "analytics")
//            }
//        }
//        Spacer(modifier = Modifier.size(16.dp))
        SearchBarSample(vmGeneral)
        Sections(vm, teamTasks)
        Spacer(modifier = Modifier.size(8.dp))
        Row {
            Spacer(modifier = Modifier.weight(1f))
            FloatingActionButton(
                shape = CircleShape,
                onClick = { vm.add(teamId, teamName = teamDetail.name, me) },
                containerColor = Color(0xFFE5EBEF),
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "New task")
            }
        }
    }
}
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun Sections(vm: TaskScreenViewModel, teamTasks:List<TaskModel>){
    //val isScreenWide = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    Column(
        horizontalAlignment = Alignment.CenterHorizontally) {
        for (section in 0..TeamManagementModel.TaskState.entries.size-1) {
            TasksList(vm = vm, TeamManagementModel.TaskState.entries[section], teamTasks)
            Spacer(modifier = Modifier.size(8.dp))
//            if (section == TaskState.entries.size-1)
//                Spacer(modifier = Modifier.size(44.dp))
        }
    }

}
@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TasksList(vm: TaskScreenViewModel, taskSection: TeamManagementModel.TaskState, teamTasks: List<TaskModel>) {

    var tasksFiltered:MutableList<TaskModel> = mutableListOf()
    teamTasks.filter { it.status==taskSection }.let { tasksFiltered.addAll(it) }
    tasksFiltered = tasksFiltered.sortedBy { it.id }.toMutableList()


    val (icon, tint) = when (taskSection) {
        TeamManagementModel.TaskState.BackLog -> Icons.Default.ListAlt to colors[0]
        TeamManagementModel.TaskState.ToDo -> Icons.Default.List to colors[1]
        TeamManagementModel.TaskState.InProgress -> Icons.Default.AccessTime to colors[2]
        TeamManagementModel.TaskState.InReview -> Icons.Default.Pageview to colors[3]
        TeamManagementModel.TaskState.Done -> Icons.Default.CheckCircle to colors[4]
        // else -> Icons.Default.Error to colors[5]
    }

    Card(modifier = Modifier
        .heightIn(min = 48.dp, max = (LocalConfiguration.current.screenHeightDp * 0.75).dp)
        .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE5EBEF)
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = "section ${taskSection.name}",
                    tint = tint
                )
                Spacer(Modifier.size(20.dp))
                Text(
                    text = taskSection.name, style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(Modifier.size(20.dp))
                Badge(
                    containerColor = Color.LightGray
                ) {
                    Text(
                        text = tasksFiltered.size.toString(), style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(Modifier.weight(1f))
                val degrees: Float by animateFloatAsState(if (vm.expanded == taskSection.ordinal) 0f else 90f)
                Badge(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            if (vm.expanded == taskSection.ordinal)
                                vm.setExpandedSection(-1)
                            else
                                vm.setExpandedSection(taskSection.ordinal)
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
            if (vm.expanded == taskSection.ordinal && tasksFiltered.size > 0) {
                Row {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Adaptive(256.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalItemSpacing = 8.dp,
                        userScrollEnabled = true,
                    ) {
                        items(tasksFiltered.size) { idx ->
                            println("abceu "+idx)
                            Box(modifier = Modifier.animateItemPlacement(
                                animationSpec = tween(
                                    durationMillis = 500,
                                    easing = LinearOutSlowInEasing,
                                )
                            )){
                                TaskWrapper(
                                    vm = vm,
                                    tasksFiltered = tasksFiltered[idx]
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskWrapper(vm: TaskScreenViewModel,
                tasksFiltered: TaskModel){
    val density = LocalDensity.current
    var key by remember {
        mutableStateOf(0)
    }
    val taskPeople by vm.tasksAssignees.collectAsState(initial = listOf())
    val allTeamPeople by vm.teamPerson.collectAsState(initial = listOf())
    val teamPeople = if (allTeamPeople.isNotEmpty())allTeamPeople.filter { it.teamId==tasksFiltered.teamId }else listOf()
    val me by vm.curr_profile.collectAsState()
    val defaultActionSize = 64.dp
    val actionSizePx = with(density) { defaultActionSize.toPx() }
    val endActionSizePx = with(density) { (defaultActionSize * 2).toPx() }
    val state = remember { AnchoredDraggableState(
        initialValue = DragAnchors.Center,
        anchors = DraggableAnchors {
            DragAnchors.Start at -actionSizePx
            DragAnchors.Center at 0f
            DragAnchors.End at endActionSizePx
        },
        positionalThreshold = { distance: Float -> distance * 0.5f },
        velocityThreshold = { with(density) { 100.dp.toPx() } },
        animationSpec = tween(),
    ) }
    val shakeAnimationSpec: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
        animation = tween<Float>(durationMillis = 100, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
    )

    LaunchedEffect(key) {
        state.snapTo(DragAnchors.Center)
        key = 0
    }
    var wrong by remember {
        mutableStateOf(-1)
    }
    LaunchedEffect(wrong) {
        if (wrong >= 0) {
            delay(Duration.ofMillis(1000))
            wrong = -1
            //key += 1
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (teamPeople.find {it.personId==me.id}?.role =="Project Manager" || taskPeople.filter { it.taskId==tasksFiltered.id }.map { it.personId }.contains(me.id))
        DraggableItem(state = state,
            startAction = {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.CenterStart),
                ) {
                    ControlButton(modifier = Modifier
                        .width(defaultActionSize)
                        .fillMaxHeight()
                        .offset {
                            IntOffset(
                                ((-state
                                    .requireOffset() - actionSizePx))
                                    .roundToInt(), 0
                            )
                        }
                        .animateShake(
                            shakeAnimationSpec,
                            ((TeamManagementModel.TaskState.entries[vm.expanded] == TeamManagementModel.TaskState.ToDo ||
                                    TeamManagementModel.TaskState.entries[vm.expanded] == TeamManagementModel.TaskState.BackLog) &&
                                    wrong == 0)
                        )
                        .background(
                            color = if (TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.ToDo &&
                                TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.BackLog
                            )
                                Color(0xFF4285F4)
                            else Color.LightGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            if (TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.ToDo &&
                                TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.BackLog
                            ) {
                                key += 1
                                vm.setPrevStatusValue(tasksFiltered)
                                vm.addToHistory(
                                    tasksFiltered,
                                    TeamManagementModel.TaskActionType.StateChange,
                                    vm.getPrevTaskStatus(tasksFiltered.status).name,
                                    vm.curr_profile.value.id
                                )
                            } else {
                                wrong = 0
                            }
                        },
                        title = "Previous", icon = Icons.Default.ArrowBackIos)
                }
            },
            endAction = {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd),
                ) {
                    ControlButton(Modifier
                        .width(defaultActionSize)
                        .fillMaxHeight()
                        .offset {
                            IntOffset(
                                ((-state
                                    .requireOffset()) + actionSizePx)
                                    .roundToInt(), 0
                            )
                        }
                        .animateShake(
                            shakeAnimationSpec,
                            (TeamManagementModel.TaskState.entries[vm.expanded] == TeamManagementModel.TaskState.Done && wrong == 1)
                        )
                        .background(
                            color = if (TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.Done)
                                Color(0xFFF4B400)
                            else Color.LightGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            if (TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.Done) {
                                key += 1
                                vm.setNextStatusValue(tasksFiltered)
                                vm.addToHistory(
                                    tasksFiltered,
                                    TeamManagementModel.TaskActionType.StateChange,
                                    vm.getNextTaskStatus(tasksFiltered.status).name,
                                    vm.curr_profile.value.id
                                )
                            } else {
                                wrong = 1
                            }
                        },
                        title = "Next", icon = Icons.Default.ArrowForwardIos)

                    ControlButton(Modifier
                        .width(defaultActionSize)
                        .fillMaxHeight()
                        .offset {
                            IntOffset(
                                ((-state
                                    .requireOffset() * 0.5f) + actionSizePx)
                                    .roundToInt(), 0
                            )
                        }
                        .animateShake(
                            shakeAnimationSpec,
                            (TeamManagementModel.TaskState.entries[vm.expanded] == TeamManagementModel.TaskState.BackLog && wrong == 1)
                        )
                        .background(
                            color = if (TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.BackLog)
                                Color(0xFFEA4335)
                            else Color.LightGray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            if (TeamManagementModel.TaskState.entries[vm.expanded] != TeamManagementModel.TaskState.BackLog) {
                                key += 1
                                vm.setStatusValue(
                                    tasksFiltered,
                                    TeamManagementModel.TaskState.BackLog
                                )
                                vm.addToHistory(
                                    tasksFiltered,
                                    TeamManagementModel.TaskActionType.StateChange,
                                    TeamManagementModel.TaskState.BackLog.name,
                                    vm.curr_profile.value.id
                                )
                            } else {
                                wrong = 1
                            }
                        },
                        title = "Archive", icon = Icons.Default.Archive)
                }
            },
            content = { TaskPreview(tasksFiltered) })
        else
            TaskPreview(task = tasksFiltered)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

fun Modifier.animateShake(animSpec: InfiniteRepeatableSpec<Float>, isEnabled: Boolean): Modifier = composed {
    if (isEnabled) {
        val animatableOffset = remember { Animatable(-5f) }

        LaunchedEffect(key1 = animatableOffset) {
            animatableOffset.animateTo(
                targetValue = 5f,
                animSpec
            )
        }

        val offset = animatableOffset.value
        this.offset(
            x = offset.dp,
            y = offset.dp
        )
    }
    else {
        this
    }
}



enum class DragAnchors {
    Start,
    Center,
    End,
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableItem(
    state: AnchoredDraggableState<DragAnchors>,
    content: @Composable BoxScope.() -> Unit,
    startAction: @Composable (BoxScope.() -> Unit)? = {},
    endAction: @Composable (BoxScope.() -> Unit)? = {}
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RectangleShape),
    ) {

        endAction?.let {
            endAction()
        }

        startAction?.let {
            startAction()
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterStart)
                .offset {
                    IntOffset(
                        x = -state
                            .requireOffset()
                            .roundToInt(),
                        y = 0,
                    )
                }
                .anchoredDraggable(state, Orientation.Horizontal, reverseDirection = true),
            content = content
        )
    }
}

@Composable
fun ControlButton(modifier: Modifier, title: String, icon: ImageVector){
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .padding(horizontal = 4.dp)
                    .size(22.dp),
                imageVector = icon,
                contentDescription = null,
                tint = Color.White
            )
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
            )
        }
    }
}