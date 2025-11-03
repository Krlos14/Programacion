package com.example.firstlab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firstlab.ui.theme.FirstLabTheme

class EndGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Leer estado final con las mismas claves (compatibilidad)
        val finalPoints = intent.getIntExtra(MainActivity.SCORE_KEY, 0)
        val finalStage = intent.getIntExtra(MainActivity.LEVEL_KEY, 0)
        val finishedByAuto = intent.getBooleanExtra(MainActivity.GAME_FINISHED_AUTOMATICALLY, false)
        val username = intent.getStringExtra(LauncherActivity.USERNAME_KEY) ?: "Jugador"

        setContent {
            FirstLabTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.game_over_title),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            if (finishedByAuto)
                                stringResource(R.string.congrats_message)
                            else
                                stringResource(R.string.game_end_message)
                        )

                        Spacer(Modifier.height(16.dp))

                        // Tarjetita con los resultados
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("${stringResource(R.string.final_score)} $finalPoints")
                                Text("${stringResource(R.string.final_level)} $finalStage")
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.gal),
                                contentDescription = "Trofeo",
                                modifier = Modifier.size(100.dp)
                            )
                            Button(
                                onClick = {
                                    // Preparar texto para compartir resultados
                                    val subject = getString(R.string.subject_template, username)
                                    val body = getString(
                                        R.string.body_template,
                                        username,
                                        finalPoints,
                                        finalStage
                                    )
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, subject)
                                        putExtra(Intent.EXTRA_TEXT, body)
                                    }
                                    val chooser = Intent.createChooser(
                                        sendIntent,
                                        getString(R.string.send_title)
                                    )
                                    startActivity(chooser)
                                }
                            ) {
                                Text(stringResource(R.string.send_button))
                            }
                        }
                    }
                }
            }
        }
    }
}
