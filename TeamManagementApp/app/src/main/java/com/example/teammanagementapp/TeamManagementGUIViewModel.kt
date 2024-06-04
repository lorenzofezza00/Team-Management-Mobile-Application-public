package com.example.teammanagementapp

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammanagementapp.models.TaskModel
import com.example.teammanagementapp.models.TaskPersonModel
import com.example.teammanagementapp.models.TaskTeamModel
import com.example.teammanagementapp.searchbar.FilterUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@RequiresApi(Build.VERSION_CODES.Q)

class TeamManagementGUIViewModel(val model: TeamManagementModel) : ViewModel() {


    var text by mutableStateOf("")
        private set

    fun setTextValue(value: String) {
        text = value
    }

    var filters by mutableStateOf(FilterUtils.getFilters())
        private set

    fun setFiltersValue(value: List<FilterUtils>) {
        filters = value
    }

    var active by mutableStateOf(false)
        private set

    fun setActiveValue(value: Boolean) {
        active = false
    }

    private val _tasks = MutableStateFlow(listOf(TaskModel()))

    val tasks : StateFlow<List<TaskModel>>
        get() = _tasks

    var firstRun by mutableStateOf(0)
    private set
    fun setFirstRunValue(){
        if(firstRun==0)        firstRun++
    }

    fun getTeamPerson() = model.getTeamPersons()
    fun getTasks_() = model.getTasks_()

    @RequiresApi(Build.VERSION_CODES.Q)
    fun getTasks() = model.getTasks()


    fun getTasksTest() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                getTasks_().collect { tasks ->
                    _tasks.value = tasks
                }
            }
        }
    }

    fun getTeams() = model.getTeams()
    fun getPersons() = model.getPersons()
    fun getTaskState() = model.getTaskState()
    fun getTaskTeam() = model.getTaskTeam()
    fun getTaskAction() = model.getTaskAction()
    fun getAttachments() = model.getAttachments()
    fun getTaskPerson() = model.getTaskPerson()
    fun addTask(taskModel: TaskModel) = model.addTask(taskModel)
    fun addTaskTeam(taskTeamModel: TaskTeamModel) = model.addTaskTeam(taskTeamModel)
    fun addTaskPerson(taskPersonModel: TaskPersonModel) = model.addTaskPerson(taskPersonModel)


    /// filter

    private suspend fun getTasksByTitle(title: String){
        return getTasks()
            .collect{
                    it ->
                _tasks.value = it
                    .filter {
                        it.title.contains(title, true)
                    }
            }
    }

    private suspend fun getTasksByStatus(status: String){
        getTasks()
            .collect{
                    it ->
                _tasks.value = it
                    .filter {
                        it.status.name.contains(status, true)
                    }
            }
    }

    private suspend fun getTaskByDescriptionContainingWord(word: String){
        getTasks()
            .collect{
                it ->
                _tasks.value = it
                    .filter {
                        it.description.contains(word, true)
                    }
            }
    }

//    private suspend fun getTaskByMemberName(name: String): List<TaskModel> {
//
//        val personIds = getPersons()
//            .toList()
//            .flatten()
//            .filter {
//                it.name.contains(name, true)
//            }
//            .map {
//                it.id
//            }
//
//        val teamIds = getTeamPerson()
//            .toList()
//            .flatten()
//            .filter {
//                personIds.contains(it.personId)
//            }
//            .map {
//                it.teamId
//            }
//
//        val taskIdsFromTaskTeam = getTaskTeam()
//            .toList()
//            .flatten()
//            .filter {
//                teamIds.contains(it.teamId)
//            }
//            .map {
//                it.taskId
//            }
//
//        val taskIdsFromTaskPerson = getTaskPerson()
//            .toList()
//            .flatten()
//            .filter {
//                personIds.contains(it.taskId)
//            }
//            .map {
//                it.taskId
//            }
//
//        return getTasks_()
//            .toList()
//            .flatten()
//            .filter {
//                taskIdsFromTaskTeam.contains(it.id)
//                        &&
//                        taskIdsFromTaskPerson.contains(it.id)
//            }
//
//    }

    private suspend fun getTaskByTagName(tag: String){
        getTasks()
            .collect{
                    it ->
                _tasks.value = it
                    .filter {
                        it.tag.any {
                            it.contains(tag, true)
                        }
                    }
            }

    }

    fun getTaskRelatedToFilter(text: String, valueToSearch: String){
//        val result: MutableList<TaskModel> = mutableListOf()

       viewModelScope.launch {
            withContext(Dispatchers.IO) {
                when (text) {
                    "title" -> getTasksByTitle(valueToSearch)
                    "status" -> getTasksByStatus(valueToSearch)
                   //"member" -> getTaskByMemberName(valueToSearch)
                    "tag" -> getTaskByTagName(valueToSearch)
                    "description" -> getTaskByDescriptionContainingWord(valueToSearch)
                    else -> getTasks().collect { tasks ->
                        _tasks.value = tasks
                    }
                }
            }
        }
    }

    fun setTasks(tasks: List<TaskModel>) {
        _tasks.value = tasks
    }

    // end

//    suspend fun getTasksAssignedToTeam(teamId: String): List<TaskModel> {
//        val taskIdsRetrievedByTeamId = model.getTaskTeamByTeamId(teamId)
//            .toList()
//            .map {
//                val result = it as TaskTeamModel
//                result.taskId
//            }
//            .toMutableList()
//        return model.getTaskByIds(taskIdsRetrievedByTeamId)
//            .toList()
//            .map {
//                it as TaskModel
//            }
//    }
//
//    suspend fun getTaskAssignedToPerson(personId: String): List<TaskModel> {
//        val taskIdsRetrievedByPersonId = model.getTaskPersonByPersonId(personId)
//            .toList()
//            .map {
//                val result = it as TaskPersonModel
//                result.taskId
//            }
//            .toMutableList()
//        return model.getTaskByIds(taskIdsRetrievedByPersonId)
//            .toList()
//            .map {
//                it as TaskModel
//            }
//    }

}