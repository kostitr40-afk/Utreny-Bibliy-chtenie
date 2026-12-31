package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.contrastColorOn
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reverent Christian card adapting cleanly to all 3 distinct themes:
 * - SYSTEM (isFlat = true): calm paper-like flat surface, crisp hairline border, zero shadows.
 * - LIGHT (isDark = false): raised 3D porcelain-white card with pillowy shadow & bevel rim.
 * - DARK (isDark = true): lifted velvet-indigo 3D card with specular top edge, deep bottom lip & soft aura.
 */
@Composable
fun SacredNeonCard(
    modifier: Modifier = Modifier,
    glowMultiplier: Float = 1f,
    cornerRadius: Dp = 18.dp,
    goldAccentBorder: Boolean = false,
    ornateCorners: Boolean = false,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalSacredNeon.current
    val effectiveAlpha = (tokens.neonIntensity * glowMultiplier).coerceIn(0f, 1f)
    val accent = if (goldAccentBorder) tokens.sacredGold else MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(cornerRadius)

    val borderBrush = when {
        tokens.isFlat -> Brush.verticalGradient(
            listOf(
                if (goldAccentBorder) tokens.sacredGold.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outline,
                if (goldAccentBorder) tokens.sacredGold.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outline
            )
        )
        tokens.isDark -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (0.36f + 0.16f * effectiveAlpha).coerceIn(0.28f, 0.56f)),
                accent.copy(alpha = (0.42f + 0.34f * effectiveAlpha).coerceIn(0.28f, 0.78f)),
                tokens.cardBevelBottom.copy(alpha = 0.92f),
                Color.Black
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color.White,
                tokens.cardGradMid,
                accent.copy(alpha = 0.24f + 0.20f * effectiveAlpha),
                tokens.cardBevelBottom.copy(alpha = 0.78f)
            )
        )
    }

    val cardGradient = when {
        tokens.isFlat -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceContainer,
                MaterialTheme.colorScheme.surfaceContainer
            )
        )
        tokens.isDark -> Brush.verticalGradient(
            listOf(
                tokens.cardGradTop,
                tokens.cardGradMid,
                tokens.cardGradBot
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                tokens.cardGradTop,
                tokens.cardGradMid,
                tokens.cardGradBot
            )
        )
    }

    val topSheenColor = when {
        tokens.isFlat -> Color.Transparent
        tokens.isDark -> Color.White.copy(alpha = 0.34f)
        else -> Color.White.copy(alpha = 0.96f)
    }
    val bottomRimColor = when {
        tokens.isFlat -> Color.Transparent
        tokens.isDark -> Color.Black.copy(alpha = 0.82f)
        else -> tokens.cardShadowTint.copy(alpha = 0.42f)
    }

    val outerLedgePadding = if (tokens.isDark && !tokens.isFlat) 3.dp else 0.dp
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = outerLedgePadding)
            .drawBehind {
                if (tokens.isFlat) return@drawBehind
                if (tokens.isDark) {
                    // Visible dark-mode 3D extruded plinth + soft neon underglow
                    val haloColor = if (goldAccentBorder) tokens.sacredGold else tokens.glowPrimary
                    if (effectiveAlpha > 0.05f) {
                        drawRoundRect(
                            color = haloColor.copy(alpha = 0.22f * effectiveAlpha),
                            topLeft = Offset(-2.dp.toPx(), -1.5.dp.toPx()),
                            size = Size(size.width + 4.dp.toPx(), size.height + 6.dp.toPx()),
                            cornerRadius = CornerRadius(cornerRadius.toPx() + 3.dp.toPx())
                        )
                    }
                    // Thick tactile 3D bottom ledge so card visibly pops upward off the dark screen
                    drawRoundRect(
                        color = tokens.cardBevelBottom,
                        topLeft = Offset(0.dp.toPx(), 3.5.dp.toPx()),
                        size = Size(size.width, size.height + 1.dp.toPx()),
                        cornerRadius = CornerRadius(cornerRadius.toPx())
                    )
                    drawRoundRect(
                        color = haloColor.copy(alpha = 0.32f),
                        topLeft = Offset(2.dp.toPx(), 3.dp.toPx()),
                        size = Size(size.width - 4.dp.toPx(), size.height),
                        cornerRadius = CornerRadius(cornerRadius.toPx())
                    )
                } else {
                    // Raised 3D pillowy light-mode under-shadow + bright top edge
                    drawRoundRect(
                        color = tokens.cardShadowTint.copy(alpha = 0.16f),
                        topLeft = Offset(1.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width - 2.dp.toPx(), size.height + 2.dp.toPx()),
                        cornerRadius = CornerRadius(cornerRadius.toPx() + 2.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.78f),
                        topLeft = Offset(-1.dp.toPx(), -1.5.dp.toPx()),
                        size = Size(size.width + 1.dp.toPx(), size.height),
                        cornerRadius = CornerRadius(cornerRadius.toPx() + 1.dp.toPx())
                    )
                }
            },
        shape = shape,
        color = Color.Transparent,
        tonalElevation = if (tokens.isFlat) 0.dp else if (tokens.isDark) 4.dp else 4.dp,
        shadowElevation = if (tokens.isFlat) 0.dp else if (tokens.isDark) 10.dp else 10.dp,
        border = BorderStroke(
            width = when {
                tokens.isFlat -> 1.dp
                tokens.isDark -> 1.5.dp
                else -> 1.65.dp
            },
            brush = borderBrush
        )
    ) {
        Column(
            modifier = Modifier
                .background(cardGradient)
                .drawWithContent {
                    drawContent()
                    if (!tokens.isFlat) {
                        val insetX = (cornerRadius.toPx() * 0.50f).coerceAtMost(size.width / 3.5f)
                        drawLine(
                            color = topSheenColor,
                            start = Offset(insetX, 1.3.dp.toPx()),
                            end = Offset(size.width - insetX, 1.3.dp.toPx()),
                            strokeWidth = if (tokens.isDark) 1.5.dp.toPx() else 2.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = bottomRimColor,
                            start = Offset(insetX, size.height - 1.5.dp.toPx()),
                            end = Offset(size.width - insetX, size.height - 1.5.dp.toPx()),
                            strokeWidth = if (tokens.isDark) 2.2.dp.toPx() else 2.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    if (ornateCorners && !tokens.isFlat && effectiveAlpha > 0.05f) {
                        val inset = 8.dp.toPx()
                        val arm = 11.dp.toPx()
                        val filigreeColor = accent.copy(alpha = (0.26f + 0.28f * effectiveAlpha).coerceIn(0.12f, 0.58f))
                        val stroke = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                        val dotR = 1.2.dp.toPx()

                        val tl = Path().apply {
                            moveTo(inset, inset + arm)
                            quadraticTo(inset, inset, inset + arm, inset)
                        }
                        drawPath(tl, filigreeColor, style = stroke)
                        drawCircle(filigreeColor, dotR, Offset(inset + 2.4.dp.toPx(), inset + 2.4.dp.toPx()))

                        val tr = Path().apply {
                            moveTo(size.width - inset - arm, inset)
                            quadraticTo(size.width - inset, inset, size.width - inset, inset + arm)
                        }
                        drawPath(tr, filigreeColor, style = stroke)
                        drawCircle(filigreeColor, dotR, Offset(size.width - inset - 2.4.dp.toPx(), inset + 2.4.dp.toPx()))

                        val bl = Path().apply {
                            moveTo(inset, size.height - inset - arm)
                            quadraticTo(inset, size.height - inset, inset + arm, size.height - inset)
                        }
                        drawPath(bl, filigreeColor, style = stroke)

                        val br = Path().apply {
                            moveTo(size.width - inset - arm, size.height - inset)
                            quadraticTo(size.width - inset, size.height - inset, size.width - inset, size.height - inset - arm)
                        }
                        drawPath(br, filigreeColor, style = stroke)
                    }
                }
                .padding(contentPadding),
            content = content
        )
    }
}

enum class CompactButtonStyle {
    PRIMARY, TONAL, OUTLINED
}

/**
 * Refined, compact button with a generous invisible 48.dp touch target for easy tapping
 * while displaying a sleek 34.dp–36.dp pill that honors all 3 themes (flat, light 3D, dark 3D).
 */
@Composable
fun SacredCompactButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: CompactButtonStyle = CompactButtonStyle.PRIMARY,
    accentColor: Color? = null,
    enabled: Boolean = true,
    fullWidthPill: Boolean = false,
    visualHeight: Dp = 35.dp,
    testTag: String? = null
) {
    val tokens = LocalSacredNeon.current
    val baseAccent = accentColor ?: MaterialTheme.colorScheme.primary
    val effectiveAlpha = if (enabled) 1f else 0.45f

    val bgBrush = when (style) {
        CompactButtonStyle.PRIMARY -> when {
            tokens.isFlat -> Brush.verticalGradient(listOf(baseAccent.copy(alpha = effectiveAlpha), baseAccent.copy(alpha = effectiveAlpha)))
            tokens.isDark -> Brush.verticalGradient(
                listOf(
                    baseAccent.copy(alpha = 0.96f * effectiveAlpha),
                    baseAccent.copy(alpha = 0.72f * effectiveAlpha)
                )
            )
            else -> Brush.verticalGradient(
                listOf(
                    baseAccent.copy(alpha = 0.96f * effectiveAlpha),
                    baseAccent.copy(alpha = 0.80f * effectiveAlpha)
                )
            )
        }
        CompactButtonStyle.TONAL -> Brush.verticalGradient(
            listOf(
                baseAccent.copy(alpha = (if (tokens.isDark) 0.28f else 0.14f) * effectiveAlpha),
                baseAccent.copy(alpha = (if (tokens.isDark) 0.16f else 0.10f) * effectiveAlpha)
            )
        )
        CompactButtonStyle.OUTLINED -> when {
            tokens.isFlat -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
            tokens.isDark -> Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = effectiveAlpha),
                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = effectiveAlpha)
                )
            )
            else -> Brush.verticalGradient(
                listOf(
                    MaterialTheme.colorScheme.surface.copy(alpha = effectiveAlpha),
                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = effectiveAlpha)
                )
            )
        }
    }

    val fgColor = when (style) {
        CompactButtonStyle.PRIMARY -> contrastColorOn(baseAccent)
        CompactButtonStyle.TONAL -> baseAccent
        CompactButtonStyle.OUTLINED -> if (accentColor != null) accentColor else MaterialTheme.colorScheme.onSurface
    }.copy(alpha = effectiveAlpha)

    val borderStroke = when {
        style == CompactButtonStyle.PRIMARY && tokens.isFlat -> null
        style == CompactButtonStyle.PRIMARY && tokens.isDark -> BorderStroke(1.dp, Color.White.copy(alpha = 0.28f * effectiveAlpha))
        style == CompactButtonStyle.PRIMARY -> BorderStroke(1.dp, Color.White.copy(alpha = 0.40f * effectiveAlpha))
        style == CompactButtonStyle.TONAL -> BorderStroke(
            width = if (tokens.isFlat) 0.8.dp else 1.dp,
            color = baseAccent.copy(alpha = (if (tokens.isDark) 0.42f else 0.26f) * effectiveAlpha)
        )
        tokens.isFlat -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        tokens.isDark -> BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.24f * effectiveAlpha),
                    baseAccent.copy(alpha = 0.30f * effectiveAlpha),
                    Color.Black.copy(alpha = 0.65f * effectiveAlpha)
                )
            )
        )
        else -> BorderStroke(
            1.2.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.85f * effectiveAlpha)
                )
            )
        )
    }

    val shadow = when {
        tokens.isFlat || !enabled -> 0.dp
        style == CompactButtonStyle.PRIMARY -> if (tokens.isDark) 5.dp else 6.dp
        style == CompactButtonStyle.OUTLINED -> if (tokens.isDark) 4.dp else 5.dp
        else -> if (tokens.isDark) 2.dp else 2.dp
    }

    val taggedMod = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = taggedMod
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = (if (fullWidthPill) Modifier.fillMaxWidth() else Modifier)
                .height(visualHeight),
            shape = RoundedCornerShape(11.dp),
            color = Color.Transparent,
            shadowElevation = shadow,
            border = borderStroke
        ) {
            Row(
                modifier = Modifier
                    .background(bgBrush)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = if (style == CompactButtonStyle.PRIMARY) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = fgColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Custom Canvas Christian hero artwork: radiant animated morning dawn arch with glowing cross,
 * breathing sunrise rays, pulsing golden nimbus, gently drifting sanctuary light motes, and open
 * Scripture silhouette. Adapts to AMOLED dark and lavender light.
 */
@Composable
fun ChristianDawnCrossArt(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    animate: Boolean = true
) {
    val tokens = LocalSacredNeon.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gold = tokens.sacredGold
    val intensity = tokens.neonIntensity

    val transition = rememberInfiniteTransition(label = "dawn_cross")
    val breath by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cross_breath"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    }
    val drift by if (animate) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cross_mote_drift"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.44f

        // Halo / Sanctuary Arch breathing glow
        val haloRadius = w * (0.52f + 0.07f * breath)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    gold.copy(alpha = (0.22f + 0.16f * intensity + 0.08f * breath).coerceIn(0f, 0.7f)),
                    primary.copy(alpha = (0.18f + 0.22f * intensity + 0.07f * breath).coerceIn(0f, 0.65f)),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = haloRadius
            ),
            radius = haloRadius,
            center = Offset(cx, cy)
        )

        // Delicate arched nimbus ring (Orthodox/Christian iconographic arch)
        drawCircle(
            color = gold.copy(alpha = (0.34f + 0.22f * intensity + 0.14f * breath).coerceIn(0.1f, 0.85f)),
            radius = w * (0.305f + 0.015f * breath),
            center = Offset(cx, cy),
            style = Stroke(width = 1.4.dp.toPx())
        )
        // Outer faint whisper ring
        drawCircle(
            color = secondary.copy(alpha = (0.12f + 0.14f * intensity + 0.06f * breath).coerceIn(0.05f, 0.45f)),
            radius = w * (0.385f + 0.02f * breath),
            center = Offset(cx, cy),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Dawn rays radiating gently behind the cross with soft breathing shimmer
        val rayCount = 8
        for (i in 0 until rayCount) {
            val angle = (i * (2.0 * PI / rayCount)) - PI / 2.0 + (drift * 0.12 * PI)
            val rayPhase = (sin((breath * PI + i * 0.85)).toFloat() + 1f) * 0.5f
            val startR = w * 0.17f
            val endR = if (i % 2 == 0) {
                w * (0.39f + 0.065f * rayPhase)
            } else {
                w * (0.33f + 0.045f * rayPhase)
            }
            val rayAlpha = ((if (i % 2 == 0) 0.28f else 0.22f) + 0.24f * intensity + 0.16f * rayPhase)
                .coerceIn(0.1f, 0.78f)
            drawLine(
                color = (if (i % 2 == 0) gold else secondary).copy(alpha = rayAlpha),
                start = Offset(cx + cos(angle).toFloat() * startR, cy + sin(angle).toFloat() * startR),
                end = Offset(cx + cos(angle).toFloat() * endR, cy + sin(angle).toFloat() * endR),
                strokeWidth = (if (i % 2 == 0) 1.75f else 1.35f).dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Gently drifting sanctuary light motes
        val moteCount = 6
        for (m in 0 until moteCount) {
            val angle = (m * (2.0 * PI / moteCount)) + drift * 2.0 * PI
            val orbitR = w * (0.33f + 0.08f * ((m % 3) / 2f))
            val mx = cx + cos(angle).toFloat() * orbitR
            val my = cy + sin(angle).toFloat() * orbitR * 0.85f
            val twinkle = (sin((drift * 2.0 * PI * 2.0 + m * 1.7)).toFloat() + 1f) * 0.5f
            drawCircle(
                color = (if (m % 2 == 0) gold else secondary).copy(
                    alpha = (0.18f + 0.45f * twinkle * (0.4f + 0.6f * intensity)).coerceIn(0.08f, 0.8f)
                ),
                radius = (1.1f + 1.1f * twinkle).dp.toPx(),
                center = Offset(mx, my)
            )
        }

        // Cross outer neon aura
        val barWidth = w * 0.088f
        val crossTop = cy - h * 0.27f
        val crossBottom = cy + h * 0.28f
        val armY = cy - h * 0.06f
        val armHalf = w * 0.19f

        val auraAlpha = (0.44f + 0.22f * breath).coerceIn(0.26f, 0.74f)
        drawLine(
            color = primary.copy(alpha = auraAlpha),
            start = Offset(cx, crossTop),
            end = Offset(cx, crossBottom),
            strokeWidth = barWidth * (1.88f + 0.18f * breath),
            cap = StrokeCap.Round
        )
        drawLine(
            color = primary.copy(alpha = auraAlpha),
            start = Offset(cx - armHalf, armY),
            end = Offset(cx + armHalf, armY),
            strokeWidth = barWidth * (1.88f + 0.18f * breath),
            cap = StrokeCap.Round
        )

        // Inner luminous cross (ivory-gold core)
        val crossCore = if (tokens.isDark) Color(0xFFFFF8E8) else gold
        drawLine(
            color = crossCore,
            start = Offset(cx, crossTop),
            end = Offset(cx, crossBottom),
            strokeWidth = barWidth * 0.88f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = crossCore,
            start = Offset(cx - armHalf, armY),
            end = Offset(cx + armHalf, armY),
            strokeWidth = barWidth * 0.88f,
            cap = StrokeCap.Round
        )

        // Graceful double-layered open Scripture book at the base
        val bookY = h * 0.80f
        val leftPage = Path().apply {
            moveTo(cx, bookY + h * 0.07f)
            quadraticTo(cx - w * 0.17f, bookY - h * 0.025f, cx - w * 0.34f, bookY + h * 0.03f)
        }
        val rightPage = Path().apply {
            moveTo(cx, bookY + h * 0.07f)
            quadraticTo(cx + w * 0.17f, bookY - h * 0.025f, cx + w * 0.34f, bookY + h * 0.03f)
        }
        val leftCover = Path().apply {
            moveTo(cx, bookY + h * 0.105f)
            quadraticTo(cx - w * 0.17f, bookY + h * 0.02f, cx - w * 0.36f, bookY + h * 0.07f)
        }
        val rightCover = Path().apply {
            moveTo(cx, bookY + h * 0.105f)
            quadraticTo(cx + w * 0.17f, bookY + h * 0.02f, cx + w * 0.36f, bookY + h * 0.07f)
        }
        drawPath(leftCover, color = primary.copy(alpha = 0.55f), style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round))
        drawPath(rightCover, color = primary.copy(alpha = 0.55f), style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round))
        drawPath(leftPage, color = secondary.copy(alpha = 0.94f), style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
        drawPath(rightPage, color = secondary.copy(alpha = 0.94f), style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
    }
}

/**
 * Small inline Christian cross glyph rendered cleanly with Canvas (no emoji dependencies).
 */
@Composable
fun SmallCrossGlyph(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val stroke = (this.size.width * 0.16f).coerceAtLeast(1.4.dp.toPx())
        drawLine(
            color = color,
            start = Offset(cx, this.size.height * 0.08f),
            end = Offset(cx, this.size.height * 0.92f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(this.size.width * 0.18f, this.size.height * 0.36f),
            end = Offset(this.size.width * 0.82f, this.size.height * 0.36f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Ornamental liturgical divider with centered cross motif and optional gentle shimmer.
 */
@Composable
fun ChristianCrossDivider(
    modifier: Modifier = Modifier,
    label: String? = null,
    animated: Boolean = false
) {
    val tokens = LocalSacredNeon.current
    val shimmer = if (animated) {
        val tr = rememberInfiniteTransition(label = "cross_divider")
        val v by tr.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "divider_shimmer"
        )
        v
    } else {
        1f
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f * shimmer + 0.1f)
        )
        Spacer(Modifier.width(10.dp))
        SmallCrossGlyph(color = tokens.sacredGold.copy(alpha = shimmer), size = 12.dp)
        if (!label.isNullOrBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.sacredGold.copy(alpha = (0.78f + 0.22f * shimmer).coerceIn(0f, 1f)),
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f * shimmer + 0.1f)
        )
    }
}

/**
 * Sacred badge chip used to highlight Ethiopian extended canon books, day numbers, or liturgical status.
 */
@Composable
fun SacredPillBadge(
    text: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Gentle sanctuary halo ring visualizer for the worship music player.
 */
@Composable
fun WorshipHaloVisualizer(
    isPlaying: Boolean,
    pulsePhase: Float,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gold = tokens.sacredGold

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = size.minDimension * 0.36f

        val ringCount = 3
        for (i in 0 until ringCount) {
            val wave = if (isPlaying) sin((pulsePhase * 2 * PI + i * 1.4).toDouble()).toFloat() else 0f
            val r = baseR + (i * 18.dp.toPx()) + wave * 6.dp.toPx()
            val alpha = (0.34f - i * 0.09f) * (0.4f + 0.6f * tokens.neonIntensity)
            drawCircle(
                color = (if (i == 0) gold else if (i == 1) secondary else primary).copy(alpha = alpha.coerceIn(0.06f, 0.5f)),
                radius = r.coerceAtLeast(10f),
                center = Offset(cx, cy),
                style = Stroke(width = (2.6f - i * 0.5f).dp.toPx())
            )
        }

        // Soft glowing core halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primary.copy(alpha = if (isPlaying) 0.42f else 0.22f),
                    secondary.copy(alpha = if (isPlaying) 0.16f else 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseR * 1.45f
            ),
            radius = baseR * 1.45f,
            center = Offset(cx, cy)
        )
    }
}
