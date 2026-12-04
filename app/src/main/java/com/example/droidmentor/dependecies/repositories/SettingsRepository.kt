package com.example.droidmentor.dependecies.repositories

import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.database.DroidMentorDatabase

class SettingsRepository(
    private val database: DroidMentorDatabase
) : SettingsRepositoryInterface {

}