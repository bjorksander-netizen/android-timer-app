package com.timerapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.cos
import kotlin.math.sin

// iOS 26 Liquid Glass Colors
private val GlassBlue = Color(0xFF007AFF)
private val GlassPurple = Color(0xFF5856D6)
private val GlassPink = Color(0xFFFF2D55)
private val GlassCyan = Color(0xFF30D158)
private val GlassOrange = Color(0xFFFF9F0A)
private val GlassBg1 = Color(0xFF667EEA)
private val GlassBg2 = Color(0xFF764BA2)

@Composable
fun TimerScreen(
    modifier: Modifier = Modifier,
    viewModel: TimerViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    // Animated background
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val bgOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bgAngle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e),
                        Color(0xFF16213e),
                        Color(0xFF0f3460),
                        Color(0xFF1a1a2e)
                    ),
                    start = Offset(
                        500f * kotlin.math.cos(Math.toRadians(bgOffset.toDouble())).toFloat(),
                        500f * kotlin.math.sin(Math.toRadians(bgOffset.toDouble())).toFloat()
                    ),
                    end = Offset(
                        500f * kotlin.math.cos(Math.toRadians((bgOffset + 180).toDouble())).toFloat(),
                        500f * kotlin.math.sin(Math.toRadians((bgOffset + 180).toDouble())).toFloat()
                    )
                )
            )
    ) {
        // Floating orbs for depth
        FloatingOrbs()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Text(
                text = "Timer",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 20.dp)
            )

            // Timer Display - Glass Card
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f)
            ) {
                // Progress ring
                TimerProgressRing(
                    progress = if (state.totalSeconds > 0) {
                        val initialTotal = state.hours * 3600L + state.minutes * 60L + state.seconds
                        if (initialTotal > 0) {
                            (state.totalSeconds.toFloat() / initialTotal.coerceAtLeast(1).toFloat())
                                .coerceIn(0f, 1f)
                        } else 0f
                    } else 0f,
                    isRunning = state.isRunning
                )

                // Timer digits
                GlassTimerCard(
                    hours = state.hours,
                    minutes = state.minutes,
                    seconds = state.seconds,
                    isFinished = state.isFinished
                )
            }

            // Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                // Picker Row (only when not running)
                AnimatedVisibility(
                    visible = !state.isRunning,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    GlassTimePicker(
                        hours = state.hours,
                        minutes = state.minutes,
                        seconds = state.seconds,
                        onHoursChange = viewModel::setHours,
                        onMinutesChange = viewModel::setMinutes,
                        onSecondsChange = viewModel::setSeconds
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Play / Pause / Reset
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reset
                    AnimatedVisibility(
                        visible = state.isRunning || state.totalSeconds > 0,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        GlassCircleButton(
                            onClick = viewModel::reset,
                            size = 56
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Play / Pause
                    GlassMainButton(
                        isRunning = state.isRunning,
                        onClick = {
                            if (state.isRunning) viewModel.pause() else viewModel.start()
                        }
                    )

                    // Spacer for symmetry
                    AnimatedVisibility(
                        visible = state.isRunning || state.totalSeconds > 0,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        Spacer(modifier = Modifier.size(56.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun GlassTimerCard(
    hours: Int,
    minutes: Int,
    seconds: Int,
    isFinished: Boolean
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(280.dp)
            .shadow(
                elevation = 24.dp,
                shape = CircleShape,
                ambientColor = GlassBlue.copy(alpha = 0.3f),
                spotColor = GlassPurple.copy(alpha = 0.3f)
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.2f),
                shape = CircleShape
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val timeText = String.format("%02d:%02d:%02d", hours, minutes, seconds)

            Text(
                text = timeText,
                fontSize = 52.sp,
                fontWeight = FontWeight.Thin,
                letterSpacing = 2.sp,
                color = if (isFinished) GlassPink else Color.White
            )

            if (isFinished) {
                Text(
                    text = "DONE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 4.sp,
                    color = GlassPink,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun GlassTimePicker(
    hours: Int,
    minutes: Int,
    seconds: Int,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
    onSecondsChange: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Hours
        GlassPickerColumn(
            value = hours,
            max = 23,
            label = "HRS",
            onValueChange = onHoursChange
        )

        Text(
            text = ":",
            fontSize = 32.sp,
            fontWeight = FontWeight.Light,
            color = Color.White.copy(alpha = 0.5f)
        )

        // Minutes
        GlassPickerColumn(
            value = minutes,
            max = 59,
            label = "MIN",
            onValueChange = onMinutesChange
        )

        Text(
            text = ":",
            fontSize = 32.sp,
            fontWeight = FontWeight.Light,
            color = Color.White.copy(alpha = 0.5f)
        )

        // Seconds
        GlassPickerColumn(
            value = seconds,
            max = 59,
            label = "SEC",
            onValueChange = onSecondsChange
        )
    }
}

@Composable
fun GlassPickerColumn(
    value: Int,
    max: Int,
    label: String,
    onValueChange: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Up arrow
        GlassMiniButton(
            onClick = { onValueChange((value + 1).coerceAtMost(max)) }
        ) {
            Text("▲", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
        }

        // Value
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(64.dp)
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
        ) {
            Text(
                text = String.format("%02d", value),
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        // Label
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            color = Color.White.copy(alpha = 0.4f)
        )

        // Down arrow
        GlassMiniButton(
            onClick = { onValueChange((value - 1).coerceAtLeast(0)) }
        ) {
            Text("▼", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun GlassMiniButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
    ) {
        content()
    }
}

@Composable
fun GlassCircleButton(
    onClick: () -> Unit,
    size: Int = 64,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = 0.05f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
    ) {
        content()
    }
}

@Composable
fun GlassMainButton(
    isRunning: Boolean,
    onClick: () -> Unit
) {
    val glowColor by animateColorAsState(
        targetValue = if (isRunning) GlassOrange else GlassCyan,
        animationSpec = tween(300),
        label = "glow"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(80.dp)
            .shadow(
                elevation = 20.dp,
                shape = CircleShape,
                ambientColor = glowColor.copy(alpha = 0.4f),
                spotColor = glowColor.copy(alpha = 0.6f)
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.4f),
                        glowColor.copy(alpha = 0.15f),
                        glowColor.copy(alpha = 0.05f)
                    )
                )
            )
            .border(1.5.dp, glowColor.copy(alpha = 0.3f), CircleShape)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
    ) {
        Icon(
            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (isRunning) "Pause" else "Start",
            tint = Color.White,
            modifier = Modifier.size(36.dp)
        )
    }
}

@Composable
fun TimerProgressRing(
    progress: Float,
    isRunning: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = LinearEasing),
        label = "progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(
        modifier = Modifier.size(300.dp)
    ) {
        val strokeWidth = 3.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        // Background ring
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        if (isRunning && animatedProgress > 0f) {
            // Animated gradient arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        GlassBlue,
                        GlassPurple,
                        GlassPink,
                        GlassOrange,
                        GlassCyan,
                        GlassBlue
                    ),
                    center = center
                ),
                startAngle = rotation,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth + 1.dp.toPx(), cap = StrokeCap.Round),
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
            )
        } else {
            // Static subtle gradient ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        GlassBlue.copy(alpha = 0.3f),
                        GlassPurple.copy(alpha = 0.3f),
                        GlassBlue.copy(alpha = 0.3f)
                    ),
                    center = center
                ),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun FloatingOrbs() {
    val infiniteTransition = rememberInfiniteTransition(label = "orbs")

    val orb1Y by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb1"
    )

    val orb2Y by infiniteTransition.animateFloat(
        initialValue = 20f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb2"
    )

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        // Orb 1
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GlassPurple.copy(alpha = 0.15f),
                    GlassPurple.copy(alpha = 0.0f)
                )
            ),
            radius = 120.dp.toPx(),
            center = Offset(size.width * 0.2f, size.height * 0.3f + orb1Y.dp.toPx())
        )

        // Orb 2
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GlassBlue.copy(alpha = 0.12f),
                    GlassBlue.copy(alpha = 0.0f)
                )
            ),
            radius = 100.dp.toPx(),
            center = Offset(size.width * 0.8f, size.height * 0.6f + orb2Y.dp.toPx())
        )

        // Orb 3
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    GlassPink.copy(alpha = 0.08f),
                    GlassPink.copy(alpha = 0.0f)
                )
            ),
            radius = 80.dp.toPx(),
            center = Offset(size.width * 0.5f, size.height * 0.8f)
        )
    }
}
