package com.example.teammanagementapp.searchbar
import android.os.Build
import androidx.annotation.RequiresApi

class FilterUtils(
    var text: String,
    var selected: Boolean
   // var tasks: List<TaskModel>?
) {
    constructor(): this("dummy", false)
    companion object {
        fun getFilters(): List<FilterUtils> {
            return listOf(
                FilterUtils(
                    "title",
                    true
                ),
                FilterUtils(
                    "status",
                    false
                ),
//                FilterUtils(
//                    "member",
//                    false
//                ),
                FilterUtils(
                    "tag",
                    false
                ),
                FilterUtils(
                    "description",
                    false
                )
            )
        }

         @RequiresApi(Build.VERSION_CODES.O)
         fun updateFilter(
            filter: FilterUtils
           // valueToSearch: String,
           // tasks: List<TaskModel>
        ): List<FilterUtils> {
            return getFilters()
                    .map {
                        if (it.text == filter.text) {
                            it.selected = true
                            //it.tasks = getTaskRelatedToFilter( it.text, valueToSearch, tasks )
                            it
                        } else {
                            it.selected = false
                            //it.tasks = getTaskRelatedToFilter( it.text, valueToSearch, tasks )
                            it
                        }
                    }
        }


    }
}