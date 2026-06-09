package com.example.pomodorotimer.ui.pomodoro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pomodorotimer.PomodoroPhase
import com.example.pomodorotimer.PomodoroViewModel
import com.example.pomodorotimer.SessionRecord
import com.example.pomodorotimer.TimerStatus
import com.example.pomodorotimer.theme.BreakCoral
import com.example.pomodorotimer.theme.BreakCoralDark
import com.example.pomodorotimer.theme.DarkSurface
import com.example.pomodorotimer.theme.FocusTeal
import com.example.pomodorotimer.theme.FocusTealDark
import com.example.pomodorotimer.theme.TextSecondary
import com.example.pomodorotimer.theme.TrackColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PomodoroScreen(
    modifier: Modifier = Modifier,
    viewModel: PomodoroViewModel = viewModel { PomodoroViewModel() },
) {
    val timeLeft by viewModel.timeLeftMillis.collectAsStateWithLifecycle()
    val timerStatus by viewModel.timerStatus.collectAsStateWithLifecycle()
    val currentPhase by viewModel.currentPhase.collectAsStateWithLifecycle()
    val completedPomodoros by viewModel.completedPomodoros.collectAsStateWithLifecycle()
    val sessionHistory by viewModel.sessionHistory.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    val phaseColor by animateColorAsState(
        targetValue = if (currentPhase == PomodoroPhase.Focus) FocusTeal else BreakCoral,
        animationSpec = tween(600),
        label = "phaseColor",
    )

    val phaseColorDark by animateColorAsState(
        targetValue = if (currentPhase == PomodoroPhase.Focus) FocusTealDark else BreakCoralDark,
        animationSpec = tween(600),
        label = "phaseColorDark",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Phase label
        Text(
            text = currentPhase.displayName,
            style = MaterialTheme.typography.headlineMedium,
            color = phaseColor,
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Circular timer
        CircularTimer(
            progress = progress,
            timeLeftMillis = timeLeft,
            phaseColor = phaseColor,
            phaseColorDark = phaseColorDark,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Session dots
        SessionDots(
            completedPomodoros = completedPomodoros,
            activeColor = phaseColor,
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Control buttons
        ControlButtons(
            timerStatus = timerStatus,
            phaseColor = phaseColor,
            onStart = { viewModel.start() },
            onPause = { viewModel.pause() },
            onResume = { viewModel.resume() },
            onReset = { viewModel.reset() },
            onSkip = { viewModel.skip() },
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Session history
        SessionHistoryCard(
            sessions = sessionHistory,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun CircularTimer(
    progress: Float,
    timeLeftMillis: Long,
    phaseColor: androidx.compose.ui.graphics.Color,
    phaseColorDark: androidx.compose.ui.graphics.Color,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300),
        label = "progress",
    )

    val trackColor = TrackColor
    val strokeWidth = 12.dp
    val glowStrokeWidth = 20.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(280.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = size.minDimension
            val strokePx = strokeWidth.toPx()
            val glowStrokePx = glowStrokeWidth.toPx()
            val arcSize = Size(canvasSize - strokePx, canvasSize - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            val sweepAngle = animatedProgress * 360f

            // Background track
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Glow arc
            if (sweepAngle > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            phaseColorDark.copy(alpha = 0.0f),
                            phaseColor.copy(alpha = 0.3f),
                        ),
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = glowStrokePx, cap = StrokeCap.Round),
                )
            }

            // Progress arc
            if (sweepAngle > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(phaseColorDark, phaseColor, phaseColor),
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }

        // Center text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatTime(timeLeftMillis),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SessionDots(
    completedPomodoros: Int,
    activeColor: androidx.compose.ui.graphics.Color,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(4) { index ->
            val isFilled = index < (completedPomodoros % 4)
            val dotColor by animateColorAsState(
                targetValue = if (isFilled) activeColor else androidx.compose.ui.graphics.Color.Transparent,
                animationSpec = tween(400),
                label = "dot$index",
            )

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .then(
                        if (isFilled) {
                            Modifier.background(dotColor, CircleShape)
                        } else {
                            Modifier.border(1.5.dp, TrackColor, CircleShape)
                        }
                    ),
            )
        }
    }
}

@Composable
private fun ControlButtons(
    timerStatus: TimerStatus,
    phaseColor: androidx.compose.ui.graphics.Color,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit,
    onSkip: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Reset button
        FilledTonalIconButton(
            onClick = onReset,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Reset",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Play/Pause button
        FilledIconButton(
            onClick = {
                when (timerStatus) {
                    TimerStatus.Idle -> onStart()
                    TimerStatus.Running -> onPause()
                    TimerStatus.Paused -> onResume()
                }
            },
            modifier = Modifier.size(64.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = phaseColor,
            ),
        ) {
            Icon(
                imageVector = if (timerStatus == TimerStatus.Running) {
                    Icons.Filled.Pause
                } else {
                    Icons.Filled.PlayArrow
                },
                contentDescription = if (timerStatus == TimerStatus.Running) "Pause" else "Play",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(32.dp),
            )
        }

        // Skip button
        FilledTonalIconButton(
            onClick = onSkip,
            modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = "Skip",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SessionHistoryCard(
    sessions: List<SessionRecord>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Session History",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (sessions.isEmpty()) {
                Text(
                    text = "No sessions yet. Press play to start your first pomodoro!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(
                        items = sessions.reversed(),
                        key = { index, session -> "${session.completedAt}_$index" },
                    ) { index, session ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(300)) + slideInVertically(tween(300)),
                        ) {
                            SessionHistoryItem(session = session)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryItem(session: SessionRecord) {
    val dotColor = if (session.phase == PomodoroPhase.Focus) FocusTeal else BreakCoral
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Colored dot
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, CircleShape),
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Phase name
        Text(
            text = session.phase.displayName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )

        // Timestamp
        Text(
            text = timeFormat.format(Date(session.completedAt)),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
    }
}

private fun formatTime(millis: Long): String {
    val totalSeconds = (millis + 999) / 1000 // Round up
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
