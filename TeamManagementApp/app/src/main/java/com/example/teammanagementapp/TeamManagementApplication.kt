package com.example.teammanagementapp

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.O)
class TeamManagementApplication: Application() {

    lateinit var model : TeamManagementModel

    override fun onCreate() {
        super.onCreate()
        model = TeamManagementModel(this)
    }

}