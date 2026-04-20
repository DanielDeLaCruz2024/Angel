package com.tuapp.cronometro.presentation

import android.content.Context
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Text
import kotlinx.coroutines.delay

// ── Paleta glassmorphism ─────────────────────────────────────
val BgDark       = Color(0xFF0A0A1A)
val GlassWhite   = Color(0x22FFFFFF)
val AccentPurple = Color(0xFFB388FF)
val AccentCyan   = Color(0xFF80DEEA)
val AccentGreen  = Color(0xFF69F0AE)
val AccentOrange = Color(0xFFFFAB40)
val AccentRed    = Color(0xFFFF5252)
val TextPrimary  = Color(0xFFFFFFFF)
val TextSecondary= Color(0xAAFFFFFF)
val TrackGlass   = Color(0x33FFFFFF)

// ── Pantallas ────────────────────────────────────────────────
enum class Screen { CRONOMETRO, LAPS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CronometroTheme {
                CronometroApp()
            }
        }
    }
}

@Composable
fun CronometroApp() {
    val context = LocalContext.current

    var isRunning   by remember { mutableStateOf(false) }
    var elapsedTime by remember { mutableLongStateOf(0L) }
    var lastLapTime by remember { mutableLongStateOf(0L) }
    var screen      by remember { mutableStateOf(Screen.CRONOMETRO) }
    val laps        = remember { mutableStateListOf<Long>() }

    // Tick del cronómetro
    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(10L)
            elapsedTime += 10L
        }
    }

    // Fondo animado
    val infiniteTransition = rememberInfiniteTransition(label = "bg")

    val gradientAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 360f,
        animationSpec = infiniteRepeatable(
            animation  = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientAngle"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = if (isRunning) 1.03f else 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Fondo con orbes animados
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = BgDark)

            val cx = size.width / 2f
            val cy = size.height / 2f
            val r  = size.minDimension * 0.55f
            val rad = Math.toRadians(gradientAngle.toDouble())

            // Orbe púrpura
            val o1 = Offset(
                cx + r * 0.4f * kotlin.math.cos(rad).toFloat(),
                cy + r * 0.4f * kotlin.math.sin(rad).toFloat()
            )
            drawCircle(
                brush  = Brush.radialGradient(
                    colors = listOf(Color(0x55B388FF), Color(0x00B388FF)),
                    center = o1, radius = r * 0.9f
                ),
                radius = r * 0.9f,
                center = o1
            )

            // Orbe cian opuesto
            val rad2 = Math.toRadians((gradientAngle + 180f).toDouble())
            val o2 = Offset(
                cx + r * 0.35f * kotlin.math.cos(rad2).toFloat(),
                cy + r * 0.35f * kotlin.math.sin(rad2).toFloat()
            )
            drawCircle(
                brush  = Brush.radialGradient(
                    colors = listOf(Color(0x4480DEEA), Color(0x0080DEEA)),
                    center = o2, radius = r * 0.75f
                ),
                radius = r * 0.75f,
                center = o2
            )
        }

        // Contenido según pantalla activa
        when (screen) {
            Screen.CRONOMETRO -> CronometroScreen(
                isRunning   = isRunning,
                elapsedTime = elapsedTime,
                pulseScale  = pulseScale,
                lapsCount   = laps.size,
                onPlayPause = {
                    vibrate(context)
                    isRunning = !isRunning
                },
                onStop = {
                    vibrate(context)
                    isRunning   = false
                    elapsedTime = 0L
                    lastLapTime = 0L
                    laps.clear()
                },
                onLap = {
                    vibrate(context)
                    laps.add(0, elapsedTime - lastLapTime)
                    lastLapTime = elapsedTime
                    screen = Screen.LAPS
                }
            )
            Screen.LAPS -> LapsScreen(
                laps      = laps,
                isRunning = isRunning,
                onBack    = { screen = Screen.CRONOMETRO }
            )
        }
    }
}

// ── Pantalla principal ───────────────────────────────────────
@Composable
fun CronometroScreen(
    isRunning   : Boolean,
    elapsedTime : Long,
    pulseScale  : Float,
    lapsCount   : Int,
    onPlayPause : () -> Unit,
    onStop      : () -> Unit,
    onLap       : () -> Unit
) {
    val progress   = (elapsedTime % 60000L) / 60000f
    val minutes    = (elapsedTime / 60000).toInt()
    val seconds    = ((elapsedTime % 60000) / 1000).toInt()
    val millis     = ((elapsedTime % 1000) / 10).toInt()
    val timeText   = "%02d:%02d".format(minutes, seconds)
    val millisText = ".%02d".format(millis)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

        // Arco de progreso
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            val inset  = stroke / 2f + 2.dp.toPx()
            val arcSz  = Size(size.width - inset * 2, size.height - inset * 2)

            drawArc(
                color      = TrackGlass,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter  = false,
                topLeft    = Offset(inset, inset),
                size       = arcSz,
                style      = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            if (progress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = if (isRunning)
                            listOf(AccentPurple, AccentCyan, AccentPurple)
                        else
                            listOf(AccentOrange, AccentRed, AccentOrange),
                        center = Offset(size.width / 2f, size.height / 2f)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter  = false,
                    topLeft    = Offset(inset, inset),
                    size       = arcSz,
                    style      = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            // Pill de estado
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GlassWhite)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = when {
                        isRunning        -> "● CORRIENDO"
                        elapsedTime > 0L -> "⏸ PAUSADO"
                        else             -> "LISTO"
                    },
                    fontSize      = 8.sp,
                    color = when {
                        isRunning        -> AccentCyan
                        elapsedTime > 0L -> AccentOrange
                        else             -> TextSecondary
                    },
                    fontWeight    = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tiempo con pulso
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.scale(pulseScale)
            ) {
                Text(
                    text       = timeText,
                    fontSize   = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary
                )
                Text(
                    text     = millisText,
                    fontSize = 16.sp,
                    color    = AccentPurple,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            // Contador laps
            if (lapsCount > 0) {
                Text(
                    text          = "Lap $lapsCount",
                    fontSize      = 9.sp,
                    color         = TextSecondary,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Botones
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Stop
                if (elapsedTime > 0L) {
                    Button(
                        onClick  = onStop,
                        colors   = ButtonDefaults.buttonColors(backgroundColor = GlassWhite),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text("■", fontSize = 10.sp, color = AccentRed)
                    }
                }

                // Play / Pausa
                Button(
                    onClick  = onPlayPause,
                    colors   = ButtonDefaults.buttonColors(
                        backgroundColor = if (isRunning) AccentOrange else AccentPurple
                    ),
                    modifier = Modifier.size(50.dp)
                ) {
                    Text(
                        text       = if (isRunning) "II" else "▶",
                        fontSize   = if (isRunning) 13.sp else 17.sp,
                        fontWeight = FontWeight.Bold,
                        color      = BgDark
                    )
                }

                // Lap
                if (isRunning) {
                    Button(
                        onClick  = onLap,
                        colors   = ButtonDefaults.buttonColors(backgroundColor = GlassWhite),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text("⊕", fontSize = 13.sp, color = AccentGreen)
                    }
                }
            }
        }
    }
}

// ── Pantalla de laps ─────────────────────────────────────────
@Composable
fun LapsScreen(
    laps      : List<Long>,
    isRunning : Boolean,
    onBack    : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text          = "VUELTAS",
            fontSize      = 9.sp,
            color         = AccentPurple,
            fontWeight    = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        LazyColumn(
            modifier            = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding      = PaddingValues(vertical = 4.dp)
        ) {
            items(laps.size) { index ->
                val lapNum = laps.size - index
                val lapMs  = laps[index]
                val fastest = laps.min()
                val m  = (lapMs / 60000).toInt()
                val s  = ((lapMs % 60000) / 1000).toInt()
                val ms = ((lapMs % 1000) / 10).toInt()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (lapMs == fastest) Color(0x2269F0AE) else GlassWhite
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text       = "Lap $lapNum",
                            fontSize   = 10.sp,
                            color      = if (lapMs == fastest) AccentGreen else TextSecondary,
                            fontWeight = if (lapMs == fastest) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text       = "%02d:%02d.%02d".format(m, s, ms),
                            fontSize   = 11.sp,
                            color      = if (lapMs == fastest) AccentGreen else TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick  = onBack,
            colors   = ButtonDefaults.buttonColors(backgroundColor = GlassWhite),
            modifier = Modifier.size(width = 70.dp, height = 26.dp)
        ) {
            Text("← Volver", fontSize = 9.sp, color = TextPrimary)
        }
    }
}

// ── Vibración háptica ────────────────────────────────────────
@Suppress("DEPRECATION")
fun vibrate(context: Context) {
    val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    vib?.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
}