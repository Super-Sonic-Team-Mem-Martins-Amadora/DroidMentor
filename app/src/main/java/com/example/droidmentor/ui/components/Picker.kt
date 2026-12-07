package com.example.droidmentor.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.droidmentor.R

data class PickerOption(val id: String, val label: String, val disabled: Boolean = false)

@Composable
fun Picker(
    label: String,
    title: String,
    options: List<PickerOption>,
    modifier: Modifier = Modifier,
    initialPick: PickerOption? = null,
    onPick: (id: String) -> Unit = {}
){
    var dialogOpen by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf(initialPick ?: options.firstOrNull()) }
    var pickedLabel by remember { mutableStateOf(initialPick?.label ?: label) }

    if (options.distinctBy { it.id }.size != options.size) {
        Box {
            Text("!!Invalid Picker Options", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 20.dp),
        onClick = {
            dialogOpen = !dialogOpen
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(4.dp)
                .padding(start = 3.dp, end = 9.dp)
        ) {
            DroidIcon(
                iconFile = R.drawable.picker,
                iconSize = 21.dp,
                iconDesc = "Model Picker",
                //modifier = Modifier.size(24.dp)
            )
            Spacer(
                modifier = Modifier.width(10.dp)
            )
            Text(
                text = pickedLabel,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.surfaceDim
            )
        }

    }
    if (dialogOpen) {
        Dialog(
            onDismissRequest = {},
            confirmButton = {
                DroidButton(
                    label = "Confirm",
                    onClick = {
                        picked?.let {
                            pickedLabel = it.label
                            onPick(it.id)
                        }
                        dialogOpen = false
                    },
                ) 
            },
            title = title,
            titleLineHeight = 30.sp
        ) {
            Column {
                options.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = (option.id == picked?.id),
                            onCheckedChange = {
                                if (it) {
                                    picked = option
                                }
                            },
                            enabled = !option.disabled,
                            colors = SwitchDefaults.colors().copy(
                                checkedThumbColor = Color.White,
                            )
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.surfaceDim,
                            fontSize = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Model Picker")
@Composable
fun ModelPickerPreview() {
    PreviewBox {
        Picker(
            label = "Pick a model",
            title = "Pick a model",
            modifier = Modifier,
            options = listOf(
                PickerOption(
                    id = "gemini-4",
                    label = "gemini-4",
                ),
                PickerOption(
                    id = "bogos",
                    label = "bogos",
                ),
                PickerOption(
                    id = "binted",
                    label = "binted",
                ),
                PickerOption(
                    id = "lmao",
                    label = "lmao",
                    disabled = true,
                ),
            ),
        )
    }
}

@Preview(showBackground = true, name = "Dark Model Picker")
@Composable
fun DarkModelPickerPreview() {
    PreviewBox(dark = true) {
        Picker(
            label = "gemini-4",
            title = "Pick a model",
            modifier = Modifier,
            options = listOf(),
        )
    }
}

@Preview(showBackground = true, name = "Invalid Picker")
@Composable
fun InvalidPickerPreview() {
    PreviewBox {
        Picker(
            label = "Pick is Invalid",
            title = "ERR",
            modifier = Modifier,
            options = listOf(
                PickerOption(
                    id = "id",
                    label = "Hi",
                ),
                PickerOption(
                    id = "id",
                    label = "ERR",
                )
            ),
        )
    }
}