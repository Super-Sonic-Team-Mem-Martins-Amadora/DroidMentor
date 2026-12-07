package com.example.droidmentor.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.droidmentor.R
import com.example.droidmentor.ui.components.AboutCredits
import com.example.droidmentor.ui.components.DroidIcon
import com.example.droidmentor.ui.components.Header
import com.example.droidmentor.ui.components.IconButton
import com.example.droidmentor.ui.components.PreviewBox
import com.example.droidmentor.ui.components.headerSize


const val version = "1.0"

private data class Contributor(
    val name: String,
    val githubUrl: String,
    @field:DrawableRes val avatar: Int,
    val avatarDesc: String,
)

private val contributors = listOf(
    Contributor("Maximus Delorey", "https://github.com/Baaaahhh", R.drawable.shadow, "Dark and edgy"),
    Contributor("Manuel Abreu", "https://github.com/Turntap", R.drawable.tails, "yellow caramello"),
    Contributor("Ricardo Martins", "https://github.com/RicardoAMMartins", R.drawable.sonic, "blue hue"),
)

private const val REPO_URL =
    "https://github.com/Super-Sonic-Team-Mem-Martins-Amadora/DroidMentor"

@Composable
fun About(
    onBack: () -> Unit = {}
){
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            Column{
                Header(
                    title = "About",
                    button = {
                        IconButton(
                            icon = {
                                DroidIcon(
                                    iconFile = R.drawable.back,
                                    iconDesc = "Back",
                                    iconSize = headerSize,
                                )
                            },
                            onClick = onBack,
                            modifier = Modifier.size(headerSize)
                        )
                    },
                    icon = {
                        DroidIcon(
                            iconFile = R.drawable.info,
                            iconDesc = "Info",
                            iconSize = headerSize
                        )
                    },
                    modifier = Modifier.padding(20.dp)
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val baseSize = 300.dp

                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds, // stretch instead of keeping aspect ratio
                    modifier = Modifier.size(
                        width = baseSize * 2f,
                        height = baseSize * 0.5f,
                    ),
                )

            }

        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AboutCredits(
                    label = "DroidMentor $version",
                    onClick = { uriHandler.openUri("https://github.com/Super-Sonic-Team-Mem-Martins-Amadora/DroidMentor") },
                    modifier = Modifier.fillMaxWidth(),
                    avatar = {
                        DroidIcon(
                            iconFile = R.drawable.logo,
                            iconSize = 50.dp,
                            tint = Color.Unspecified,
                            iconDesc = "DroidMentor",
                        )
                    },
                    icon = {
                        DroidIcon(
                            iconFile = R.drawable.github,
                            iconSize = 35.dp,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            iconDesc = "GitHub icon",
                        )
                    },
                )

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "Produly built by:",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier,
                )

                contributors.forEach { person ->
                    AboutCredits(
                        label = person.name,
                        onClick = { uriHandler.openUri(person.githubUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        avatar = {
                            DroidIcon(
                                iconFile = person.avatar,
                                iconSize = 50.dp,
                                tint = Color.Unspecified,
                                iconDesc = person.avatarDesc,
                            )
                        },
                        icon = {
                            DroidIcon(
                                iconFile = R.drawable.github,
                                iconSize = 35.dp,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                iconDesc = "GitHub icon",
                            )
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AboutPreview(){
    PreviewBox(padding = 0.dp, dark = true) {
        About()
    }
}