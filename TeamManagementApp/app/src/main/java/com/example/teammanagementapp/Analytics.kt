package com.example.teammanagementapp

import android.content.res.Configuration
import android.graphics.Typeface
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.yml.charts.axis.AxisData
import co.yml.charts.axis.AxisData.*
import co.yml.charts.axis.DataCategoryOptions
import co.yml.charts.common.components.Legends
import co.yml.charts.common.model.PlotType
import co.yml.charts.common.model.Point
import co.yml.charts.common.utils.DataUtils
import co.yml.charts.ui.barchart.BarChart
import co.yml.charts.ui.barchart.models.BarChartData
import co.yml.charts.ui.barchart.models.BarChartType
import co.yml.charts.ui.barchart.models.BarData
import co.yml.charts.ui.barchart.models.BarStyle
import co.yml.charts.ui.barchart.models.SelectionHighlightData
import co.yml.charts.ui.piechart.charts.DonutPieChart
import co.yml.charts.ui.piechart.models.PieChartConfig
import co.yml.charts.ui.piechart.models.PieChartData
import com.example.teammanagementapp.models.PersonModel
import com.example.teammanagementapp.models.TaskActionModel
import com.example.teammanagementapp.models.TaskModel
import com.google.firebase.Timestamp
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

@RequiresApi(Build.VERSION_CODES.Q)
@Preview
@Composable
fun TeamAnalytics(teamId: String = "team1",
                  teamsVm: TeamsViewModel = viewModel(factory = Factory(LocalContext.current)),
                  tasksVm: TaskScreenViewModel = viewModel(factory = Factory(LocalContext.current)),
                  vmGeneral: TeamManagementGUIViewModel = viewModel(factory = Factory(LocalContext.current))
){
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val taskActions by tasksVm.model.getTaskAction().collectAsState(initial = listOf())
    val tasksDb by vmGeneral.getTasks_().collectAsState(initial = listOf())
    val teamTasks = tasksDb.filter { it.teamId == teamId }
    val profiles = teamsVm.getPerson().collectAsState(initial = listOf()).value


    val modifier = Modifier.width((configuration.screenWidthDp *
            if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) {0.9}
            else {0.6}).dp)

    val barDataList: MutableState<List<BarData>> = remember { mutableStateOf(listOf()) }
    val donutPieData : MutableState<List<PieChartData.Slice>> = remember { mutableStateOf(listOf()) }

    val memberStats: MutableState<List<BarData>> = remember { mutableStateOf(listOf()) }
    val memberAxis: MutableState<AxisData?> = remember { mutableStateOf(null) }

    LaunchedEffect(taskActions, teamTasks, profiles) {
        barDataList.value = weeklyStatistics(teamTasks, taskActions)
        donutPieData.value = tasksStatusStatistics(teamTasks)
        val pair = completedTasksPerMember(teamTasks, taskActions, profiles)
        memberStats.value = pair.first
        memberAxis.value = pair.second
    }

    if (barDataList.value.isEmpty() && donutPieData.value.isEmpty() && memberStats.value.isEmpty()){
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center){
            Text(text = "We are sorry, but", textAlign = TextAlign.Center)
            Text(text = "there are currently no analytics to show for this team", textAlign = TextAlign.Center)
        }

    }
    else {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            userScrollEnabled = true
        ) {
            if (barDataList.value.isNotEmpty()) {
                item {
                    Card(
                        modifier = modifier,
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE5EBEF)
                        )
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Weekly Overview", style = MaterialTheme.typography.titleLarge)
                            Text(getWeekString(), style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.size(8.dp))
                            val xAxisData = Builder()
                                .axisStepSize(30.dp)
                                .steps(barDataList.value.size - 1)
                                .bottomPadding(40.dp)
                                .axisLabelAngle(20f)
                                .startDrawPadding(48.dp)
                                .labelData { index ->
                                    dayOfWeekColors.keys.toList()[index].name.first().toString()
                                }
                                .build()
                            if (barDataList.value.isNotEmpty()) {
                                val barChartData =
                                    BarChartData(
                                        chartData = barDataList.value,
                                        xAxisData = xAxisData
                                    )
                                BarChart(
                                    modifier = Modifier.height(300.dp).clip(RoundedCornerShape(8.dp)),
                                    barChartData = barChartData
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(text = "Tasks completed before the expiration date")
                            } else {
                                Text(text = "No completed tasks in this week")
                            }
                        }
                    }
                }
            }
            if (donutPieData.value.isNotEmpty()) {
                item {
                    Card(
                        modifier = modifier,
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE5EBEF)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(465.dp)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Tasks Status", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.size(8.dp))
                            val pieChartConfig = PieChartConfig(
                                    labelVisible = true,
                                    strokeWidth = 120f,
                                    labelColor = Color.Black,
                                    activeSliceAlpha = .9f,
                                    isEllipsizeEnabled = true,
                                    labelTypeface = Typeface.defaultFromStyle(Typeface.BOLD),
                                    isAnimationEnable = true,
                                    chartPadding = 25,
                                    labelFontSize = 42.sp,
                                )


                                DonutPieChart(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(300.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    PieChartData(
                                        donutPieData.value,
                                        plotType = PlotType.Donut
                                    ),
                                    pieChartConfig
                                ) { slice ->
                                    Toast.makeText(context, slice.label, Toast.LENGTH_SHORT)
                                        .show()
                                }
                            Legends(
                                legendsConfig = DataUtils.getLegendsConfigFromPieChartData(
                                    pieChartData = PieChartData(donutPieData.value,
                                        plotType = PlotType.Donut),
                                    3
                                )
                            )
                        }

                    }
                }
            }
            if (memberStats.value.isNotEmpty()) {
                item {
                    Card(
                        modifier = modifier,
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE5EBEF)
                        )
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Member Statistics", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.size(8.dp))
                            val AxisData = memberAxis.value
                            if (memberStats.value.isNotEmpty() && AxisData!= null) {
                                val barChartData =
                                    BarChartData(
                                        chartData = memberStats.value,
                                        yAxisData = AxisData,
                                        barStyle = BarStyle(
                                            isGradientEnabled = false,
                                            paddingBetweenBars = 20.dp,
                                            barWidth = 35.dp,
                                            selectionHighlightData = SelectionHighlightData(
                                                highlightBarColor = Color.Red,
                                                highlightTextBackgroundColor = Color.Green,
                                                popUpLabel = { x, _ -> " Value : $x " },
                                                barChartType = BarChartType.HORIZONTAL
                                            ),
                                        ),
                                        showYAxis = true,
                                        showXAxis = true,
                                        horizontalExtraSpace = 20.dp,
                                        barChartType = BarChartType.HORIZONTAL
                                    )
                                BarChart(
                                    modifier = Modifier.height((70*memberStats.value.size).dp).clip(RoundedCornerShape(8.dp)),
                                    barChartData = barChartData
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(text = "Tasks completed by each member")
                            } else {
                                Text(text = "No completed task by members")
                            }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.size(44.dp))
            }
        }
    }

}

fun completedTasksPerMember(teamTasks: List<TaskModel>, taskActions: List<TaskActionModel>, profiles: List<PersonModel>): Pair<List<BarData>, AxisData> {
    val groupedTasks = teamTasks
        .filter{
            // with this we are sure that the last action is Done
            it.status==TeamManagementModel.TaskState.Done
        }.mapNotNull{
            val lastActionInfo = taskActions
                .filter {
                    // in the actions take the actions for that task
                        x -> x.taskId == it.id  // take the done actions
                        && x.data=="Done"
                }
                .sortedBy { x -> x.date }
                .lastOrNull()   // take the last Done action

            if (lastActionInfo != null){  // if exists
                // find the nickname of the profile
                val profile = profiles.find { it.id == lastActionInfo.personId }
                if (profile != null) {
                    Pair(listOf(lastActionInfo.personId, profile.nickName, profile.color), it.id)
                }
                else{ null }
            } else { null }
        }.groupBy { it.first }.map { Pair(it.key[1], Pair(it.key[2], it.value.size)) }

    val barDataList = groupedTasks.mapIndexed { index, pair ->
        BarData(
            Point(pair.second.second.toFloat(), //count of completed tasks
                index.toFloat()),
            stringToColor(pair.second.first),
            dataCategoryOptions = DataCategoryOptions(isDataCategoryInYAxis = true)
        ,)
    }.toList()

    val AxisData = AxisData.Builder()
        .axisStepSize(30.dp)
        .steps(groupedTasks.size - 1)
        .labelAndAxisLinePadding(20.dp)
        .axisOffset(20.dp)
        .setDataCategoryOptions(
            DataCategoryOptions(
                isDataCategoryInYAxis = true,
                isDataCategoryStartFromBottom = false
            )
        )
        .startDrawPadding(48.dp)
        .labelData { index -> groupedTasks.map {it.first}[index] }
        .build()


    return Pair(barDataList, AxisData)
}

suspend fun weeklyStatistics(tasks: List<TaskModel>, tasksActions: List<TaskActionModel>): List<BarData> {
    val now = LocalDate.now()
    val startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val endOfWeek = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

    // Convert start and end of week to Firebase Timestamps
    val startTimestamp = Timestamp(startOfWeek.atStartOfDay(ZoneId.systemDefault()).toEpochSecond(), 0)
    val endTimestamp = Timestamp(endOfWeek.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond(), 0) // Include the whole Sunday

    /*val taskIds = tasks.map { it.id }.toSet()

    var filteredTasks = tasksActions.filter { it.taskId in taskIds }.groupBy { it.taskId }.mapNotNull {
        val lastAction = it.value.sortedBy { it.date }.filter { it.type == "StateChange" }.lastOrNull()
        Log.d("1", lastAction?.data?:"null")
        val expDate = tasks.find { x -> x.id == it.key }?.expirationDate
        if (expDate != null && lastAction != null) {
            if (lastAction.data == "Done" && lastAction.date < expDate) {
                val instant = Instant.ofEpochSecond(
                    lastAction.date.seconds,
                    lastAction.date.nanoseconds.toLong()
                )
                val dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
                Pair(dateTime.dayOfWeek, it.key)
            } else {
                null
            }
        }
        else {null}
    }.groupBy { it.first }

    Log.d("1", filteredTasks.values.toString())

    val barData = filteredTasks.map {
        BarData(Point(it.key.ordinal.toFloat(), it.value.size.toFloat()), dayOfWeekColors[it.key] ?: Color.Gray) // Use color from the map or default to gray
    }.toList()*/

    val groupedTasks = tasks
        .filter{
            // with this we are sure that the last action is Done
            it.status==TeamManagementModel.TaskState.Done
        }.mapNotNull{
            val doneDate = tasksActions
                .filter {
                    // in the actions take the actions for that task
                    x -> x.taskId == it.id  // take the done actions
                        && x.data=="Done"   // and check if it was done in this week
                        && x.date >= startTimestamp && x.date<=endTimestamp
                }
                .sortedBy { x -> x.date }
                .map { x -> x.date }
                .lastOrNull()   // take the last date
            if (doneDate != null && doneDate < it.expirationDate){  // if effectively done before the expiration date
                // map the date in the day of the week
                val instant = Instant.ofEpochSecond(
                    doneDate.seconds,
                    doneDate.nanoseconds.toLong()
                )
                val dateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
                Log.d("1", dateTime.dayOfWeek.name)
                Pair(dateTime.dayOfWeek, it.id)
            } else { null }
        }.groupBy { it.first }  // group by date

    val allDaysOfWeek = DayOfWeek.values().associateWith { 0 }.toMutableMap()
    groupedTasks.forEach { (day, tasks) ->
        allDaysOfWeek[day] = tasks.size
    }
    var barData: List<BarData> = listOf()
    if (allDaysOfWeek.any { it.value != 0}) {
        barData = allDaysOfWeek.map { (day, count) ->
            BarData(
                Point(day.ordinal.toFloat(), count.toFloat()),
                dayOfWeekColors[day] ?: Color.Gray
            )
        }.toList()
    }
    return barData
}

fun tasksStatusStatistics(tasks: List<TaskModel>): List<PieChartData.Slice> {
    val slices = tasks
        .groupBy { it.status }
        .map { PieChartData.Slice(it.key.toString(), it.value.size.toFloat(), colors[it.key.ordinal]) }
        .toList()
    return slices
}

fun getWeekString(): String{
    val now = LocalDate.now()
    val startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val endOfWeek = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

    val result = "from $startOfWeek to $endOfWeek"
    return result
}

val dayOfWeekColors = mapOf(
    DayOfWeek.MONDAY to Color(0xFFFF6F61),    // Coral
    DayOfWeek.TUESDAY to Color(0xFF6B5B95),   // Royal Purple
    DayOfWeek.WEDNESDAY to Color(0xFF88B04B), // Pastel Green
    DayOfWeek.THURSDAY to Color(0xFFF7CAC9),  // Light Pink
    DayOfWeek.FRIDAY to Color(0xFF92A8D1),    // Cool Blue
    DayOfWeek.SATURDAY to Color(0xFF955251),  // Chestnut Rose
    DayOfWeek.SUNDAY to Color(0xFFB565A7)     // Deep Lilac
)