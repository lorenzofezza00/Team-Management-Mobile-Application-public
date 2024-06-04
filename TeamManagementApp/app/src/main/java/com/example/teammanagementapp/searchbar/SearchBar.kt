package com.example.teammanagementapp.searchbar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teammanagementapp.Factory
import com.example.teammanagementapp.TeamManagementGUIViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking


@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.Q)
@Preview
@Composable
fun SearchBarSample(
    vmTeamManagementGUIViewModel: TeamManagementGUIViewModel = viewModel(
        factory = Factory(
            LocalContext.current
        )
    )
) {

    if(vmTeamManagementGUIViewModel.firstRun == 0){
        runBlocking {        vmTeamManagementGUIViewModel
            .getTaskRelatedToFilter(                "",
                ""            )
            vmTeamManagementGUIViewModel            .setFirstRunValue()
        }}

    Column(
        Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        SearchBar(
            modifier = Modifier
                .semantics { traversalIndex = -1f },
            colors = SearchBarDefaults.colors(Color.White),
            query = vmTeamManagementGUIViewModel.text,
            onQueryChange = {
                vmTeamManagementGUIViewModel.setTextValue(it)
                runBlocking {
                    vmTeamManagementGUIViewModel
                        .getTaskRelatedToFilter(
                            vmTeamManagementGUIViewModel.filters.first { it.selected }.text,
                            vmTeamManagementGUIViewModel.text
                        )
                }
            },
            onSearch = {
                vmTeamManagementGUIViewModel.setActiveValue(false)
                runBlocking {
                    vmTeamManagementGUIViewModel
                        .getTaskRelatedToFilter(
                            vmTeamManagementGUIViewModel.filters.first { it.selected }.text,
                            vmTeamManagementGUIViewModel.text
                        )
                }
            },
            active = vmTeamManagementGUIViewModel.active,
            onActiveChange = {
                vmTeamManagementGUIViewModel.setActiveValue(it)
            },
            placeholder = { Text("Hinted search text") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        ) {
        }
        LazyRow(
            Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val list = vmTeamManagementGUIViewModel.filters
            items(count = list.size) {
                DisplayButtons(list[it], vmTeamManagementGUIViewModel)
            }
        }
//        LazyColumn(
//            Modifier
//                .fillMaxWidth(),
//            verticalArrangement = Arrangement.SpaceBetween,
//            horizontalAlignment = Alignment.Start
//        ) {
//            val list = tasks
//            items(count = list.size) {
//                Text(list[it].title)
//                //Spacer(modifier = Modifier.size(16.dp))
//            }
//        }
    }

}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun DisplayButtons(filter: FilterUtils, vmTeamManagementGUIViewModel: TeamManagementGUIViewModel) {
    if (filter.selected)
        FilledButtonHandling(
            filter,
            vmTeamManagementGUIViewModel
        ) {

        }
    else
        ElevatedButtonHandling(
            filter,
            vmTeamManagementGUIViewModel
        ) {

        }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun ElevatedButtonHandling(
    filter: FilterUtils,
    vmTeamManagementGUIViewModel: TeamManagementGUIViewModel,
    onClick: () -> Unit
) {

//    val tasks by vmTeamManagementGUIViewModel
//        .getTasks()
//        .collectAsState(initial = listOf())

    ElevatedButton(
        modifier = Modifier
            .padding(2.dp)
            .padding(4.dp),
        colors = ButtonDefaults.buttonColors(Color.White),
        onClick = {
            runBlocking {
                vmTeamManagementGUIViewModel.setFiltersValue(
                    async {
                        FilterUtils
                            .updateFilter(
                                filter
                                //vmSearchBarViewModel.text,
                                //tasks
                            )
                    }.await()
                )
                vmTeamManagementGUIViewModel
                    .getTaskRelatedToFilter(
                        vmTeamManagementGUIViewModel.filters.first { it.selected }.text,
                        vmTeamManagementGUIViewModel.text
                    )

            }
        }
    ) {
        Text(
            filter.text,
            color = Color.Black
        )
    }
}

@Composable
fun FilledButtonHandling(
    filter: FilterUtils,
    vmTeamManagementGUIViewModel: TeamManagementGUIViewModel,
    onClick: () -> Unit
) {
    Button(
        modifier = Modifier
            .padding(2.dp)
            .padding(4.dp),
        colors = ButtonDefaults.buttonColors(Color.LightGray),
        onClick = { onClick() }
    ) {
        Text(filter.text)
    }
}




