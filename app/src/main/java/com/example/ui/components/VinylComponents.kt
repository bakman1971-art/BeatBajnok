package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.RoundSpecialType
import com.example.data.Song
import com.example.ui.theme.CoralNeon
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintTurntable
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SkyWave
import com.example.ui.theme.SleeveCard
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VinylGold
import com.example.ui.theme.WarmCream
import com.example.ui.theme.decadeAccentColor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SpinningVinylDisc(
    isSpinning: Boolean,
    centerLabel: String,
    accentColor: Color,
    size: Dp = 176.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_spin")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_rotation"
    )
    val rotationDeg = if (isSpinning) angle else 18f

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Subtle ambient rim glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius
            )

            val discRadius = radius * 0.90f
            rotate(degrees = rotationDeg, pivot = center) {
                // Glossy vinyl body
                drawCircle(
                    color = Color(0xFF0D0C12),
                    radius = discRadius,
                    center = center
                )

                // Specular sheen wedge
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.12f to Color.White.copy(alpha = 0.14f),
                        0.25f to Color.Transparent,
                        0.62f to accentColor.copy(alpha = 0.12f),
                        0.75f to Color.Transparent,
                        1.0f to Color.Transparent,
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(center.x - discRadius, center.y - discRadius),
                    size = Size(discRadius * 2f, discRadius * 2f)
                )

                // Concentric grooves
                for (i in 1..6) {
                    val grooveR = discRadius * (0.48f + i * 0.068f)
                    drawCircle(
                        color = if (i % 2 == 0) accentColor.copy(alpha = 0.18f) else Color(0xFF282538),
                        radius = grooveR,
                        center = center,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }

                // Center sleeve label
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(accentColor, accentColor.copy(alpha = 0.65f))
                    ),
                    radius = discRadius * 0.41f,
                    center = center
                )
                drawCircle(
                    color = ObsidianCanvas,
                    radius = discRadius * 0.08f,
                    center = center
                )
            }

            // Outer ring crisp border
            drawCircle(
                color = OutlineSubtle,
                radius = discRadius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        // Crisp stationary center label overlay for maximum legibility
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size * 0.34f)
                .clip(CircleShape)
                .background(ObsidianCanvas.copy(alpha = 0.72f))
        ) {
            Text(
                text = centerLabel,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                color = WarmCream
            )
        }
    }
}

@Composable
fun EqualizerBars(
    isActive: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val heights = (0 until 5).map { idx ->
        val animated by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 360 + idx * 95,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$idx"
        )
        if (isActive) animated else 0.22f + (idx % 2) * 0.14f
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.height(24.dp)
    ) {
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight(frac)
                    .clip(RoundedCornerShape(3.dp))
                    .background(barColor.copy(alpha = if (isActive) 1f else 0.45f))
            )
        }
    }
}

@Composable
fun RecordSleeveCard(
    song: Song,
    isYearHidden: Boolean = false,
    highlightColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val accent = highlightColor ?: decadeAccentColor(song.decade)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (highlightColor != null) 2.dp else 1.dp,
            color = highlightColor ?: OutlineSubtle
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Decade color vinyl spine strip
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(74.dp)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Year badge styled like stamp
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Text(
                    text = if (isYearHidden) "????" else song.year.toString(),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Origin pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (song.isHungarian) CoralNeon.copy(alpha = 0.16f) else SkyWave.copy(alpha = 0.16f),
                modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(
                    text = if (song.isHungarian) "HU" else "INT",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (song.isHungarian) CoralNeon else SkyWave,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun TimelineDropSlot(
    slotIndex: Int,
    label: String,
    isSelected: Boolean,
    accentColor: Color = VinylGold,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 450f),
        label = "slot_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentColor.copy(alpha = 0.22f) else SleeveCard.copy(alpha = 0.5f),
        label = "slot_bg"
    )
    val strokeColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else OutlineSubtle,
        label = "slot_stroke"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .minimumInteractiveComponentSize()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .testTag("timeline_slot_$slotIndex")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = strokeColor,
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = if (isSelected) 2.2.dp.toPx() else 1.2.dp.toPx(),
                    pathEffect = if (isSelected) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Icon(
                imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircle,
                contentDescription = null,
                tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isSelected) "Kiválasztva: $label" else label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun RoundTypePill(
    roundType: RoundSpecialType,
    modifier: Modifier = Modifier
) {
    val (color, icon) = when (roundType) {
        RoundSpecialType.NORMAL -> VinylGold to Icons.Rounded.MusicNote
        RoundSpecialType.INTRO_DUEL -> CoralNeon to Icons.Rounded.Timer
        RoundSpecialType.INSTRUMENTAL -> ElectricViolet to Icons.Rounded.GraphicEq
        RoundSpecialType.YEAR_TRAP -> MintTurntable to Icons.Rounded.AutoAwesome
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = roundType.label,
                style = MaterialTheme.typography.labelLarge,
                color = color
            )
        }
    }
}

@Composable
fun TokenPillButton(
    label: String,
    count: Int,
    icon: ImageVector,
    color: Color,
    isActive: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isActive -> color
        enabled && count > 0 -> color.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val contentColor = when {
        isActive -> ObsidianCanvas
        enabled && count > 0 -> color
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (enabled && count > 0 || isActive) color.copy(alpha = if (isActive) 1f else 0.5f) else OutlineSubtle
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled && (count > 0 || isActive), onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$label ($count)",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiniTokenCounterRow(
    swaps: Int,
    doubles: Int,
    steals: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        SmallStatIcon(icon = Icons.Rounded.SwapHoriz, value = swaps, tint = MintTurntable)
        SmallStatIcon(icon = Icons.Rounded.ElectricBolt, value = doubles, tint = CoralNeon)
        SmallStatIcon(icon = Icons.Rounded.Bolt, value = steals, tint = VinylGold)
    }
}

@Composable
private fun SmallStatIcon(icon: ImageVector, value: Int, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint.copy(alpha = if (value > 0) 1f else 0.35f),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (value > 0) WarmCream else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        )
    }
}

@Composable
fun ConfettiBurstCanvas(modifier: Modifier = Modifier) {
    val particles = remember {
        val rng = Random(42)
        val colors = listOf(VinylGold, MintTurntable, CoralNeon, SkyWave, ElectricViolet, WarmCream)
        List(36) {
            Triple(
                Offset(rng.nextFloat(), rng.nextFloat()),
                rng.nextFloat() * 6f + 4f,
                colors[rng.nextInt(colors.size)]
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )

    Canvas(modifier = modifier) {
        particles.forEachIndexed { idx, (pos, radius, color) ->
            val y = ((pos.y + progress + idx * 0.03f) % 1f) * size.height
            val x = pos.x * size.width + sin(progress * 6.28f + idx) * 14f
            drawCircle(
                color = color.copy(alpha = 0.6f),
                radius = radius.dp.toPx() * 0.55f,
                center = Offset(x, y)
            )
            drawLine(
                color = color.copy(alpha = 0.3f),
                start = Offset(x, y),
                end = Offset(
                    x + cos(idx.toFloat()) * 10f,
                    y - 10f
                ),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
