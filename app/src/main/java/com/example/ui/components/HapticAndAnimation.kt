package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Custom modifier that adds both spring-based tactile scaling (physics)
 * and physical haptic feedback (buzz) to any interactive element.
 */
@Composable
fun Modifier.bounceClick(
    onClick: () -> Unit
): Modifier {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "clickBounce"
    )

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null, // Custom physical scale feedback, avoid muddy defaults
            onClick = {
                // Perform quick click haptic buzz
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
        )
}

/**
 * Standard M3 spring configuration for responsive item reveals
 */
fun <T> springSpec() = spring<T>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)

@Composable
fun EpicBannerCard(
    title: String,
    tagline: String,
    decorationEmoji: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("hero_quest_prefs", Context.MODE_PRIVATE) }
    val bannerKey = remember(title) { title.lowercase().trim().replace(" ", "_").replace("the_", "") }

    var currentTitle by remember { mutableStateOf(prefs.getString("banner_title_$bannerKey", title) ?: title) }
    var currentTagline by remember { mutableStateOf(prefs.getString("banner_tagline_$bannerKey", tagline) ?: tagline) }
    var currentEmoji by remember { mutableStateOf(prefs.getString("banner_emoji_$bannerKey", decorationEmoji) ?: decorationEmoji) }

    var showEditDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showEditDialog = true },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.04f)
                            )
                        )
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = currentEmoji,
                        fontSize = 24.sp
                    )
                }

                Column(modifier = Modifier.weight(1f).padding(end = 24.dp)) {
                    Text(
                        text = currentTitle,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentTagline,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 14.sp
                    )
                }
            }

            // Subtle Pencil Edit Indicator Icon in Top Right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Banner",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }

    if (showEditDialog) {
        var editTitle by remember { mutableStateOf(currentTitle) }
        var editTagline by remember { mutableStateOf(currentTagline) }
        var editEmoji by remember { mutableStateOf(currentEmoji) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    text = "Edit Banner Details",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = editEmoji,
                        onValueChange = { editEmoji = it },
                        label = { Text("Decoration Emoji") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Banner Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editTagline,
                        onValueChange = { editTagline = it },
                        label = { Text("Banner Tagline / Description") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        prefs.edit().apply {
                            putString("banner_title_$bannerKey", editTitle)
                            putString("banner_tagline_$bannerKey", editTagline)
                            putString("banner_emoji_$bannerKey", editEmoji)
                            apply()
                        }
                        currentTitle = editTitle
                        currentTagline = editTagline
                        currentEmoji = editEmoji
                        showEditDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProgressCurve(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f
        val points = 100
        val path = androidx.compose.ui.graphics.Path()
        val trackPath = androidx.compose.ui.graphics.Path()

        for (i in 0..points) {
            val x = (i.toFloat() / points) * width
            val y = centerY + 14f * kotlin.math.sin((x / width) * 4 * kotlin.math.PI.toFloat())
            if (i == 0) {
                path.moveTo(x, y)
                trackPath.moveTo(x, y)
            } else {
                trackPath.lineTo(x, y)
                if (x <= width * progress) {
                    path.lineTo(x, y)
                }
            }
        }

        drawPath(
            path = trackPath,
            color = trackColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 8f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        drawPath(
            path = path,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 8f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        if (progress > 0.01f) {
            val nodeX = width * progress
            val nodeY = centerY + 14f * kotlin.math.sin((nodeX / width) * 4 * kotlin.math.PI.toFloat())
            drawCircle(
                color = color,
                radius = 12f,
                center = androidx.compose.ui.geometry.Offset(nodeX, nodeY)
            )
            drawCircle(
                color = Color.White,
                radius = 6f,
                center = androidx.compose.ui.geometry.Offset(nodeX, nodeY)
            )
        }
    }
}

