package com.example.firstlab

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class LauncherActivity : ComponentActivity() {

    companion object {
        // Mantengo la clave original para no romper nada en otras pantallas
        const val USERNAME_KEY = "username"
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = { Text(text = stringResource(R.string.title_launcher)) }
                    )
                }
            ) { innerPadding ->
                var typedUsername by remember { mutableStateOf("") } // nombre de variable más expresivo

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.title_launcher),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = typedUsername,
                        onValueChange = { typedUsername = it },
                        label = { Text(stringResource(R.string.username_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    )

                    // Botón para pasar a la pantalla del juego
                    Button(
                        onClick = {
                            val intent = Intent(this@LauncherActivity, MainActivity::class.java)
                            intent.putExtra(USERNAME_KEY, typedUsername)
                            startActivity(intent)
                        },
                        enabled = typedUsername.isNotBlank()
                    ) {
                        Text(stringResource(R.string.play_button))
                    }
                }
            }
        }
    }
}
