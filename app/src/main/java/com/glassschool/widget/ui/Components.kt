package com.glassschool.widget.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.data.AppBackgroundMode
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.ui.theme.LocalBackground
import com.glassschool.widget.ui.theme.LocalGlassAlpha
import com.glassschool.widget.ui.theme.LocalGlassColors
import com.glassschool.widget.ui.theme.LocalStyleMode
import com.glassschool.widget.ui.theme.paletteFor
import com.glassschool.widget.ui.theme.palettePreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** Springy press scale used by every tappable glass surface. */
@Composable
fun rememberPressScale(
    interaction: MutableInteractionSource,
    enabled: Boolean = true,
): Float {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 720f),
        label = "pressScale",
    )
    return scale
}

/**
 * Fades and slides content in the first time it is composed.
 * Used for headers, cards and list rows to get a staggered, fully animated UI.
 */
@Composable
fun Reveal(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    offsetY: Dp = 18.dp,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
        label = "reveal_progress",
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * offsetY.toPx()
        },
    ) {
        content()
    }
}

/**
 * Full-screen liquid glass background (ported from GlassAlarm 2.4):
 * gradient base → optional user photo with scrim → two GPU-translated canvases with
 * soft colour orbs, a diagonal light sheet and static micro specks.
 *
 * Performance: the glow layers are only translated by [graphicsLayer], so the drift
 * costs no recomposition and no per-frame draw recording.
 */
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = LocalGlassColors.current
    val bg = LocalBackground.current
    val imagePath = if (bg.appMode == AppBackgroundMode.IMAGE && bg.imagePath.isNotBlank()) {
        bg.imagePath
    } else {
        null
    }
    var bitmap by remember(imagePath) { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(imagePath) {
        bitmap = if (imagePath == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(imagePath) }.getOrNull()
            }
        }
    }
    val imageAlpha by animateFloatAsState(
        targetValue = if (bitmap != null) 1f else 0f,
        animationSpec = tween(600),
        label = "bgImageAlpha",
    )

    val transition = rememberInfiniteTransition(label = "bg")
    val driftState: State<Float> = transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )
    val drift: () -> Float = if (animated) ({ driftState.value }) else ({ 0f })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom))),
    ) {
        val picture = bitmap
        if (picture != null) {
            Image(
                bitmap = picture.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = imageAlpha
                        scaleX = 1.06f
                        scaleY = 1.06f
                    }
                    .blur(bg.blur.coerceIn(0f, 40f).dp),
            )
            val dim = bg.dim.coerceIn(0f, 0.8f)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                c.scrim.copy(alpha = (dim * 0.70f).coerceIn(0f, 0.9f)),
                                c.scrim.copy(alpha = dim.coerceIn(0f, 0.9f)),
                                c.scrim.copy(alpha = (dim + 0.16f).coerceIn(0f, 0.94f)),
                            ),
                        ),
                    ),
            )
        }

        // Layer A — two soft colour orbs drifting right/down.
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    val d = drift()
                    translationX = d * 26.dp.toPx()
                    translationY = d * 18.dp.toPx()
                },
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val strength = (if (c.isGlass) 1f else 0.18f) * (if (picture != null) 0.5f else 1f)
                val orbAlpha = if (c.isFrosted) 0.36f else 0.44f

                val r1 = w * 0.86f
                val c1 = Offset(w * 0.92f, h * 0.06f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            c.glowA.copy(alpha = orbAlpha * strength),
                            c.glowA.copy(alpha = 0.12f * strength),
                            Color.Transparent,
                        ),
                        center = c1,
                        radius = r1,
                    ),
                    radius = r1,
                    center = c1,
                )

                val r2 = w * 0.74f
                val c2 = Offset(w * 0.04f, h * 0.42f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            c.glowB.copy(alpha = 0.30f * strength),
                            c.glowB.copy(alpha = 0.07f * strength),
                            Color.Transparent,
                        ),
                        center = c2,
                        radius = r2,
                    ),
                    radius = r2,
                    center = c2,
                )
            }
        }

        // Layer B — third orb, light sheet and fine specks drifting the other way.
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    val d = drift()
                    translationX = -d * 18.dp.toPx()
                    translationY = d * 10.dp.toPx()
                },
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val strength = (if (c.isGlass) 1f else 0.16f) * (if (picture != null) 0.5f else 1f)

                val r3 = w * 0.9f
                val c3 = Offset(w * 0.86f, h * 0.96f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            c.glowC.copy(alpha = 0.28f * strength),
                            c.glowC.copy(alpha = 0.05f * strength),
                            Color.Transparent,
                        ),
                        center = c3,
                        radius = r3,
                    ),
                    radius = r3,
                    center = c3,
                )

                if (c.isGlass) {
                    // Faint diagonal light sheet, like light across glass.
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                c.specular.copy(alpha = if (c.isFrosted) 0.30f else 0.055f),
                                Color.Transparent,
                                c.specular.copy(alpha = if (c.isFrosted) 0.14f else 0.022f),
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h * 0.55f),
                        ),
                    )
                    if (!c.isFrosted) {
                        // Static micro specks (drawn once, not animated).
                        for (i in 0 until 30) {
                            val x = ((i * 73 + 17) % 101) / 101f * w
                            val y = ((i * 37 + 11) % 97) / 97f * h
                            val a = 0.035f + 0.075f * (((i * 13) % 7) / 7f)
                            drawCircle(
                                Color.White.copy(alpha = a),
                                radius = 1.1f * density,
                                center = Offset(x, y),
                            )
                        }
                    }
                }
            }
        }
        content()
    }
}

/**
 * Thin glass card: hairline 0.8dp rim, soft top gloss, generous corner radius.
 * [highlight] adds an accent rim.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    highlight: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalGlassColors.current
    val glassAlpha = LocalGlassAlpha.current
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction, onClick != null)
    var base = modifier
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .clip(shape)
    if (onClick != null) {
        base = base.clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        )
    }
    base = base
        .drawWithCache {
            val top = c.cardTop.copy(alpha = c.cardTop.alpha * glassAlpha)
            val bottom = c.cardBottom.copy(alpha = c.cardBottom.alpha * glassAlpha)
            val fill = Brush.verticalGradient(listOf(top, bottom))
            val gloss = Brush.verticalGradient(
                colors = listOf(
                    c.specular.copy(alpha = if (c.isFrosted) 0.55f else if (c.isGlass) 0.16f else 0.035f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = size.height * 0.46f,
            )
            val specularLine = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    c.specular.copy(alpha = if (c.isFrosted) 0.95f else if (c.isGlass) 0.62f else 0f),
                    Color.Transparent,
                ),
            )
            val lineY = 0.7.dp.toPx()
            val lineStroke = 0.9.dp.toPx()
            val showSpecular = c.isGlass
            onDrawBehind {
                drawRect(fill)
                drawRect(gloss)
                if (showSpecular) {
                    drawLine(
                        brush = specularLine,
                        start = Offset(size.width * 0.07f, lineY),
                        end = Offset(size.width * 0.93f, lineY),
                        strokeWidth = lineStroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        .border(
            width = if (c.isGlass) 0.8.dp else 1.dp,
            brush = if (highlight != null) {
                Brush.linearGradient(
                    listOf(highlight.copy(alpha = 0.95f), highlight.copy(alpha = 0.30f)),
                )
            } else {
                Brush.linearGradient(listOf(c.cardBorderStrong, c.cardBorder, c.cardBorderSoft))
            },
            shape = shape,
        )
    Column(modifier = base.padding(padding), content = content)
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    tint: Color? = null,
    background: Color? = null,
) {
    val c = LocalGlassColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .size(size)
            .clip(CircleShape)
            .background(background ?: c.surface)
            .border(0.75.dp, c.cardBorder, CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: c.textPrimary,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    compact: Boolean = false,
) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction, enabled)
    Box(
        modifier = modifier
            .height(if (compact) 42.dp else 52.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .drawWithCache {
                val fill = if (c.isGlass) {
                    Brush.horizontalGradient(listOf(c.accent, c.accentSecondary))
                } else {
                    Brush.horizontalGradient(listOf(c.accent, c.accent))
                }
                val gloss = Brush.verticalGradient(
                    colors = listOf(c.specular.copy(alpha = if (c.isGlass) 0.30f else 0.12f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.6f,
                )
                onDrawBehind {
                    drawRect(fill)
                    drawRect(gloss)
                }
            }
            .border(
                width = 0.8.dp,
                color = if (c.isGlass) c.specular.copy(alpha = 0.40f) else Color.Transparent,
                shape = shape,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = c.onAccent,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    compact: Boolean = false,
) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction, enabled)
    Box(
        modifier = modifier
            .height(if (compact) 42.dp else 50.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.cardTop, c.cardBottom)))
            .border(0.8.dp, c.cardBorderStrong, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = c.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = c.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Thin glass switch (46×28dp) with a springy thumb. */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = LocalGlassColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 560f),
        label = "switchProgress",
    )
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 620f),
        label = "switchPress",
    )
    val trackOff = if (c.isLight) c.textPrimary.copy(alpha = 0.16f) else c.surfaceHigh
    val trackColor by animateColorAsState(
        targetValue = if (checked) c.accent else trackOff,
        animationSpec = tween(240),
        label = "switchTrack",
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            c.isGlass -> c.specular.copy(alpha = 1f)
            checked -> c.onAccent
            else -> Color(0xFFD4D4D8)
        },
        animationSpec = tween(200),
        label = "switchThumb",
    )

    val trackWidth = 46.dp
    val trackHeight = 28.dp
    val inset = 3.dp
    val thumbSize = 22.dp

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .alpha(if (enabled) 1f else 0.4f)
            .graphicsLayer {
                scaleX = 1f + 0.06f * press
                scaleY = 1f + 0.06f * press
            }
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .border(
                width = 0.8.dp,
                color = if (c.isLight) c.specular.copy(alpha = 0.95f) else c.cardBorder,
                shape = RoundedCornerShape(50),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
            ) { onCheckedChange(!checked) }
            .semantics {
                role = Role.Switch
                stateDescription = if (checked) "On" else "Off"
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = inset)
                .offset {
                    val travel = (trackWidth - thumbSize - inset * 2).toPx()
                    IntOffset((travel * progress).roundToInt(), 0)
                }
                .size(thumbSize)
                .graphicsLayer {
                    scaleX = 1f - 0.06f * press
                    scaleY = 1f - 0.06f * press
                }
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(thumbColor, thumbColor.copy(alpha = 0.86f))),
                )
                .border(0.6.dp, c.specular.copy(alpha = 0.55f), CircleShape),
        )
    }
}

/**
 * iOS-style segmented toggle with a springy glass thumb that slides between options.
 * Used for style/language pickers and multi-option settings.
 */
@Composable
fun <T> SegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    val selectedIndex = options.indexOfFirst { it.first == selected }
        .coerceAtLeast(0)
        .coerceAtMost((options.size - 1).coerceAtLeast(0))
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 480f),
        label = "segmentedIndex",
    )
    val shape = RoundedCornerShape(50)
    val thumbShape = RoundedCornerShape(50)
    val thumbBrush = when {
        c.isFrosted -> Brush.verticalGradient(listOf(Color.White, Color(0xFFF1F5FD)))
        c.isGlass -> Brush.horizontalGradient(listOf(c.accent, c.accentSecondary))
        else -> Brush.horizontalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFEDEDF2)))
    }
    val thumbText = if (c.isFrosted) Color(0xFF0F1320) else if (c.isGlass) c.onAccent else Color(0xFF101014)
    val trackColor = if (c.isGlass) c.surface else Color(0xFF16161B)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(shape)
            .background(trackColor)
            .border(0.8.dp, c.cardBorder, shape)
            .padding(3.dp),
    ) {
        if (options.isNotEmpty()) {
            val itemWidth = maxWidth / options.size
            val itemWidthPx = with(LocalDensity.current) { itemWidth.toPx() }

            Box(
                modifier = Modifier
                    .offset { IntOffset((animatedIndex * itemWidthPx).roundToInt(), 0) }
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 1.dp)
                    .clip(thumbShape)
                    .background(thumbBrush)
                    .border(
                        width = 0.7.dp,
                        color = when {
                            c.isFrosted -> Color.White.copy(alpha = 0.95f)
                            c.isGlass -> Color.White.copy(alpha = 0.35f)
                            else -> Color.Transparent
                        },
                        shape = thumbShape,
                    ),
            )

            Row(modifier = Modifier.fillMaxSize()) {
                options.forEachIndexed { index, (value, label) ->
                    val isSelected = value == selected
                    val foreground by animateColorAsState(
                        targetValue = if (isSelected) thumbText else c.textSecondary,
                        animationSpec = tween(200),
                        label = "segmentedFg$index",
                    )
                    val interaction = remember { MutableInteractionSource() }
                    val pressScale = rememberPressScale(interaction)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(thumbShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                            ) { onSelect(value) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val c = LocalGlassColors.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontSize = 11.sp),
        color = c.textTertiary,
        modifier = modifier.padding(top = 8.dp, bottom = 6.dp, start = 4.dp),
    )
}

@Composable
fun MainHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = LocalGlassColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = c.textPrimary,
            )
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing,
        )
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = LocalGlassColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Назад",
            onClick = onBack,
            size = 40.dp,
            iconSize = 19.dp,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = c.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        )
        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = trailing,
            )
        } else {
            Spacer(Modifier.width(40.dp))
        }
    }
}

@Composable
fun IconBubble(
    icon: ImageVector,
    tint: Color,
    background: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = RoundedCornerShape(14.dp),
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background)
            .border(0.75.dp, tint.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun TextFieldSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable () -> Unit,
) {
    val c = LocalGlassColors.current
    Box(
        modifier = modifier
            .clip(shape)
            .background(c.fieldBg)
            .border(0.8.dp, c.fieldBorder, shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        content()
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val c = LocalGlassColors.current
    GlassCard(modifier = modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconBubble(
                icon = icon,
                tint = c.accent,
                background = c.accent.copy(alpha = 0.12f),
                size = 54.dp,
                iconSize = 26.dp,
                shape = RoundedCornerShape(18.dp),
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                Spacer(Modifier.height(16.dp))
                action()
            }
        }
    }
}

@Composable
fun SelectableChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction, enabled)
    val background by animateColorAsState(
        targetValue = if (selected) c.accent.copy(alpha = 0.18f) else c.surface,
        animationSpec = tween(200),
        label = "chipBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) c.accent.copy(alpha = 0.85f) else c.cardBorder,
        animationSpec = tween(200),
        label = "chipBorder",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) c.accent else c.textSecondary,
        animationSpec = tween(200),
        label = "chipText",
    )
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(background)
            .border(0.8.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Small rounded preview of a chosen background image, with a gradient placeholder. */
@Composable
fun BackgroundImagePreview(
    path: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    label: String? = null,
) {
    val c = LocalGlassColors.current
    val bitmap = remember(path) {
        path?.takeIf { it.isNotBlank() }?.let { file ->
            runCatching { BitmapFactory.decodeFile(file) }.getOrNull()
        }
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.bgTop, c.bgBottom)))
            .border(0.8.dp, c.cardBorderStrong, shape),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(c.scrim.copy(alpha = 0.18f)),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                c.glowA.copy(alpha = 0.40f),
                                c.glowC.copy(alpha = 0.22f),
                                c.bgBottom,
                            ),
                        ),
                    ),
            )
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.76f, size.height * 0.3f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(c.accent.copy(alpha = 0.5f), Color.Transparent),
                        center = center,
                        radius = size.width * 0.45f,
                    ),
                    radius = size.width * 0.45f,
                    center = center,
                )
            }
        }
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
) {
    val c = LocalGlassColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines.coerceAtLeast(1),
        isError = isError,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.textPrimary),
        placeholder = if (placeholder.isNotBlank()) {
            { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = c.textTertiary) }
        } else {
            null
        },
        label = if (label != null) {
            { Text(label, style = MaterialTheme.typography.bodySmall) }
        } else {
            null
        },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.textPrimary,
            unfocusedTextColor = c.textPrimary,
            disabledTextColor = c.textTertiary,
            errorTextColor = c.textPrimary,
            focusedContainerColor = c.fieldBg,
            unfocusedContainerColor = c.fieldBg,
            disabledContainerColor = c.fieldBg,
            errorContainerColor = c.fieldBg,
            cursorColor = c.accent,
            errorCursorColor = c.danger,
            focusedBorderColor = c.accent,
            unfocusedBorderColor = c.fieldBorder,
            disabledBorderColor = c.divider,
            errorBorderColor = c.danger,
            focusedLabelColor = c.accent,
            unfocusedLabelColor = c.textSecondary,
            disabledLabelColor = c.textTertiary,
            errorLabelColor = c.danger,
            focusedPlaceholderColor = c.textTertiary,
            unfocusedPlaceholderColor = c.textTertiary,
            errorPlaceholderColor = c.textTertiary,
        ),
    )
}

@Composable
fun GlassSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
) {
    val c = LocalGlassColors.current
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = c.accent,
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onFinished,
            valueRange = range,
            steps = steps,
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = c.accent,
                activeTrackColor = c.accent,
                inactiveTrackColor = c.cardBorderStrong,
                activeTickColor = c.onAccent.copy(alpha = 0.35f),
                inactiveTickColor = c.cardBorderStrong,
            ),
        )
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
) {
    val c = LocalGlassColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = c.dialog,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = c.textPrimary,
            )
        },
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (destructive) c.danger else c.accent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Отмена",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.textSecondary,
                )
            }
        },
    )
}

@Composable
fun Dot(color: Color, size: Dp = 7.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
fun RowBadge(text: String, modifier: Modifier = Modifier) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(c.accent.copy(alpha = 0.14f))
            .border(0.8.dp, c.accent.copy(alpha = 0.30f), shape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
            fontWeight = FontWeight.SemiBold,
            color = c.accent,
            maxLines = 1,
        )
    }
}

@Composable
fun SmallMetaRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
    }
}

@Composable
fun ThemeSwatch(
    option: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    val style = LocalStyleMode.current
    val preview = paletteFor(option)
    val (first, second) = palettePreview(option, style)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction)
    val selectScale by animateFloatAsState(
        targetValue = if (selected) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 520f),
        label = "theme_swatch_select",
    )
    val ringColor by animateColorAsState(
        targetValue = if (selected) c.accent else c.cardBorder,
        animationSpec = tween(240),
        label = "theme_swatch_ring",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(200),
        label = "theme_swatch_check",
    )
    Box(
        modifier = modifier
            .semantics { contentDescription = option.title }
            .size(48.dp)
            .graphicsLayer {
                scaleX = selectScale * pressScale
                scaleY = selectScale * pressScale
            }
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    listOf(first, second, preview.background, first),
                ),
            )
            .border(width = if (selected) 2.dp else 0.8.dp, color = ringColor, shape = CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(preview.background.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = first,
                modifier = Modifier
                    .size(13.dp)
                    .graphicsLayer {
                        alpha = checkAlpha
                        scaleX = 0.6f + 0.4f * checkAlpha
                        scaleY = 0.6f + 0.4f * checkAlpha
                    },
            )
        }
    }
}

/** Compact horizontal theme picker with an animated theme name underneath. */
@Composable
fun ThemeSwatchRow(
    theme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTheme.entries.forEach { option ->
                ThemeSwatch(
                    option = option,
                    selected = option == theme,
                    onClick = { onThemeChange(option) },
                )
            }
        }
        AnimatedContent(
            targetState = theme,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.9f, animationSpec = tween(240))) togetherWith
                    fadeOut(tween(120))
            },
            label = "theme_swatch_name",
        ) { current ->
            Text(
                text = current.title,
                style = MaterialTheme.typography.labelMedium,
                color = c.accent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Palette cell for Settings: gradient swatch + name + check, in the GlassAlarm style. */
@Composable
fun ThemeTile(
    option: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    val style = LocalStyleMode.current
    val (first, second) = palettePreview(option, style)
    val shape = RoundedCornerShape(17.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction)
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(if (selected) c.accent.copy(alpha = 0.14f) else c.surface)
            .border(1.dp, if (selected) c.accent else c.cardBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(first, second)))
                .border(1.dp, c.cardBorderStrong, CircleShape),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = option.title,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) c.textPrimary else c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = c.accent,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
