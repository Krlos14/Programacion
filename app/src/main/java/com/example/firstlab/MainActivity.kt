package com.example.firstlab

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.firstlab.ui.theme.FirstLabTheme
import kotlin.math.max
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    companion object {
        const val TAG = "MainActivity"

        // Mantengo los nombres de las claves para compatibilidad
        const val SCORE_KEY = "score"
        const val LEVEL_KEY = "level"
        const val GAME_FINISHED_AUTOMATICALLY = "game_finished_auto"
    }

    // ► Nombres más claros para el estado interno
    private var playerName: String = "Player"
    private var points: Int = 0
    private var stage: Int = 0

    // ► Suma puntos y actualiza la etapa (antes incrementScoreAndLevel)
    private val addPointsAndUpdateStage: (Int) -> Map<String, Int> = { _ ->
        val upperBound = if (stage >= 1) stage else 1
        val gained = Random.nextInt(1, upperBound + 1)
        points += gained
        stage = points / 10
        mapOf(SCORE_KEY to points, LEVEL_KEY to stage)
    }

    // ► Resta puntos según la etapa (antes decrementScore)
    private val applyStagePenalty: () -> Map<String, Int> = {
        val penalty = 2 * stage
        points -= penalty
        stage = max(0, points / 10)
        mapOf(SCORE_KEY to points, LEVEL_KEY to stage)
    }

    // ► Navega a la pantalla final (antes goToEndGameActivity)
    private val openEndGameScreen: (Boolean) -> Unit = { autoFinish ->
        val intent = Intent(this, EndGameActivity::class.java)
        intent.putExtra(SCORE_KEY, points)
        intent.putExtra(LEVEL_KEY, stage)
        intent.putExtra(GAME_FINISHED_AUTOMATICALLY, autoFinish)
        // Nota: el username lo leyó EndGame si venía desde Launcher; aquí no es estrictamente necesario reenviarlo
        startActivity(intent)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Restaurar estado tras recreación
        savedInstanceState?.let {
            points = it.getInt(SCORE_KEY, 0)
            stage = it.getInt(LEVEL_KEY, 0)
        }

        // Recoger nombre desde Launcher
        intent?.getStringExtra(LauncherActivity.USERNAME_KEY)?.let { incoming ->
            if (!incoming.isNullOrBlank()) playerName = incoming
        }

        enableEdgeToEdge()

        setContent {
            FirstLabTheme {
                // Fondo con gradiente suave usando la paleta de Material 3
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surface,
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                )
                            )
                        )
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = { Text(text = stringResource(R.string.app_name)) }
                            )
                        }
                    ) { innerPadding ->
                        // ► UI principal del juego (antes GameStateDisplay)
                        GameDashboard(
                            displayName = playerName,
                            initialPoints = points,
                            initialStage = stage,
                            modifier = Modifier
                                .padding(innerPadding)
                                .padding(16.dp),
                            onAddPoints = addPointsAndUpdateStage,
                            onApplyPenalty = applyStagePenalty,
                            onFinish = openEndGameScreen
                        )
                    }
                }
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SCORE_KEY, points)
        outState.putInt(LEVEL_KEY, stage)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState")
    }
}

/* ---------- UI Composables (renombrados y comentados) ---------- */

@Composable
fun GameDashboard(
    displayName: String,
    initialPoints: Int,
    initialStage: Int,
    modifier: Modifier = Modifier,
    onAddPoints: (Int) -> Map<String, Int>,
    onApplyPenalty: () -> Map<String, Int>,
    onFinish: (Boolean) -> Unit
) {
    var points by remember { mutableIntStateOf(initialPoints) }
    var stage by remember { mutableIntStateOf(initialStage) }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            WelcomeBanner(displayName)
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color contextual del panel según la etapa
                val stageTint = when (stage) {
                    in 0..2 -> colorResource(id = R.color.level_low)
                    in 3..6 -> colorResource(id = R.color.level_mid)
                    in 7..9 -> colorResource(id = R.color.level_high)
                    else -> colorResource(id = R.color.level_high)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(stageTint, RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    StatRow(stringResource(R.string.score_label), points)
                    Spacer(Modifier.height(8.dp))
                    StatRow(stringResource(R.string.level_label), stage)
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight()
                        .padding(4.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (stage == 5) {
                        Text(
                            text = stringResource(R.string.good_progress),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    PrimaryButton(label = stringResource(R.string.increase_button)) {
                        val result = onAddPoints(1)
                        points = result[MainActivity.SCORE_KEY]!!
                        stage = result[MainActivity.LEVEL_KEY]!!
                        if (stage >= 10) onFinish(true) // fin automático
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(onClick = {
                        val result = onApplyPenalty()
                        points = result[MainActivity.SCORE_KEY]!!
                        stage = result[MainActivity.LEVEL_KEY]!!
                    }) {
                        Text(stringResource(R.string.decrease_button))
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            PrimaryButton(label = stringResource(R.string.endgame_button)) {
                onFinish(false)
            }
        }
    }
}

@Composable
fun WelcomeBanner(displayName: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $displayName!",
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
fun StatRow(label: String, value: Int, modifier: Modifier = Modifier) {
    Text(
        text = "$label → $value",
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Composable
fun PrimaryButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier) {
        Text(text = label)
    }
}
