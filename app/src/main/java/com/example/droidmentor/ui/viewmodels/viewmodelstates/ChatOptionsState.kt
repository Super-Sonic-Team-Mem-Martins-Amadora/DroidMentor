package com.example.droidmentor.ui.viewmodels.viewmodelstates

import com.example.droidmentor.ChatAlert
import com.example.droidmentor.ChatUser
import com.example.droidmentor.core.domain.Chat
import com.example.droidmentor.core.domain.Msg
import com.example.droidmentor.core.repositoriesinterfaces.TextSize
import com.example.droidmentor.ui.components.PickerOption

data class ChatOptionsState(
    val ball: Boolean,
    val textSize: TextSize,
    val curMod: String?,
    val models: List<PickerOption>,
    val alert: ChatAlert?
)