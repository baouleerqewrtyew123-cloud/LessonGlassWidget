package com.glassschool.widget.ui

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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.ui.theme.LocalGlassPalette
import com.glassschool.widget.ui.theme.paletteFor
import kotlinx.coroutines.delay

/**
 * Fades and slides content in the first time it is composed.
 * Used for headers, cards and list rows to get a staggered, fully animated UI.
 */
@Composable
fun Reveal(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    offsetY: Dp = 20.dp,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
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
 * Text with a slowly moving gradient fill. The brush offset loops back and forth,
 * so the highlight shimmers without any visible seam.
 */
@Composable
fun AnimatedGradientText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 38,
    lineHeight: Int = fontSize + 4,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Center,
    letterSpacing: Float = (-0.4f),
) {
    val palette = LocalGlassPalette.current
    val infinite = rememberInfiniteTransition(label = "gradient_text")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "gradient_text_phase",
    )
    val shift = phase * 700f - 180f
    Text(
        text = text,
        modifier = modifier,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            brush = Brush.linearGradient(
                colors = listOf(Color.White, palette.accent, palette.accentSecondary, palette.accent, Color.White),
                start = Offset(shift, 0f),
                end = Offset(shift + 520f, 420f),
            ),
            fontSize = fontSize.sp,
            lineHeight = lineHeight.sp,
            fontWeight = fontWeight,
            textAlign = textAlign,
            letterSpacing = letterSpacing.sp,
        ),
    )
}

@Composable
fun ScreenHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val infinite = rememberInfiniteTransition(label = "header_eyebrow")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "header_dot_alpha",
    )
    Reveal(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val pillShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.34f), pillShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = dotAlpha)),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = eyebrow.uppercase(),
                        color = palette.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.size(9.dp))
            Text(
                text = title,
                style = TextStyle(
                    brush = Brush.linearGradient(
                        listOf(Color.White, palette.accent.copy(alpha = 0.88f)),
                    ),
                    fontSize = 31.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.size(6.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = modifier.padding(start = 4.dp, top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 13.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(listOf(palette.accent, palette.accentSecondary)),
                ),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = text.uppercase(),
            color = palette.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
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
) {
    val palette = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "primary_button_press",
    )
    val shape = RoundedCornerShape(20.dp)
    // Dark ink on the bright accent gradient — readable in every theme, including
    // Minimal where the "accent" itself is near-white.
    val contentColor = if (enabled) palette.onAccent else Color.White.copy(alpha = 0.78f)
    val brush = if (enabled) {
        Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))
    } else {
        Brush.linearGradient(listOf(palette.accent.copy(alpha = 0.26f), palette.accent.copy(alpha = 0.16f)))
    }
    val infinite = rememberInfiniteTransition(label = "primary_button_shimmer")
    val shimmer by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
        ),
        label = "primary_button_shimmer_value",
    )
    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(brush)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (enabled) 0.24f else 0.08f),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.3f)),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (enabled && !palette.minimal) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        val band = size.width * 0.35f + 1f
                        val x = -band + (size.width + band * 2f) * shimmer
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.20f),
                                    Color.Transparent,
                                ),
                                start = Offset(x, 0f),
                                end = Offset(x + band, 0f),
                            ),
                            topLeft = Offset(x, 0f),
                            size = Size(band, size.height),
                        )
                    },
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = contentColor,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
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
) {
    val palette = LocalGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.955f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 700f),
        label = "secondary_button_press",
    )
    val shape = RoundedCornerShape(20.dp)
    // Dark glass fill + white label: contrast stays high on any background or photo.
    val contentColor = if (enabled) Color.White.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.55f)
    val borderColor by animateColorAsState(
        targetValue = if (enabled) palette.accent.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "secondary_button_border",
    )
    val fill = Brush.verticalGradient(
        listOf(
            Color.Black.copy(alpha = if (enabled) 0.56f else 0.30f),
            Color.Black.copy(alpha = if (enabled) 0.42f else 0.22f),
        ),
    )
    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(fill)
            .border(width = if (pressed && enabled) 1.5.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.22f)),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = contentColor,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
) {
    val palette = LocalGlassPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder) }
        } else {
            null
        },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        keyboardOptions = keyboardOptions,
        isError = isError,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White.copy(alpha = 0.94f),
            disabledTextColor = Color.White.copy(alpha = 0.4f),
            errorTextColor = Color.White,
            focusedContainerColor = Color.Black.copy(alpha = 0.36f),
            unfocusedContainerColor = Color.Black.copy(alpha = 0.28f),
            disabledContainerColor = Color.Black.copy(alpha = 0.18f),
            errorContainerColor = Color.Black.copy(alpha = 0.28f),
            cursorColor = palette.accent,
            errorCursorColor = MaterialTheme.colorScheme.error,
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
            disabledBorderColor = Color.White.copy(alpha = 0.08f),
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedLabelColor = palette.accent,
            unfocusedLabelColor = Color.White.copy(alpha = 0.62f),
            disabledLabelColor = Color.White.copy(alpha = 0.35f),
            errorLabelColor = MaterialTheme.colorScheme.error,
            focusedPlaceholderColor = Color.White.copy(alpha = 0.42f),
            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.36f),
            errorPlaceholderColor = Color.White.copy(alpha = 0.36f),
        ),
    )
}

@Composable
fun GlassPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(50)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.32f),
        animationSpec = tween(240),
        label = "pill_background",
    )
    val border by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.16f),
        animationSpec = tween(240),
        label = "pill_border",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) palette.accent else Color.White.copy(alpha = 0.82f),
        animationSpec = tween(240),
        label = "pill_text",
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "pill_selected_scale",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "pill_press_scale",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = selectedScale * pressScale
                scaleY = selectedScale * pressScale
            }
            .clip(shape)
            .background(background)
            .border(width = 1.dp, color = border, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = textColor.copy(alpha = 0.28f)),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun ThemeSwatch(
    option: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val preview = paletteFor(option)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val selectScale by animateFloatAsState(
        targetValue = if (selected) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 520f),
        label = "theme_swatch_select",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "theme_swatch_press",
    )
    val ringColor by animateColorAsState(
        targetValue = if (selected) palette.accent else Color.White.copy(alpha = 0.24f),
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
            .size(50.dp)
            .graphicsLayer {
                scaleX = selectScale * pressScale
                scaleY = selectScale * pressScale
            }
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    listOf(
                        preview.accent,
                        preview.accentSecondary,
                        preview.background,
                        preview.accent,
                    ),
                ),
            )
            .border(width = if (selected) 2.5.dp else 1.dp, color = ringColor, shape = CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                role = Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(preview.background.copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = preview.accent,
                modifier = Modifier
                    .size(14.dp)
                    .graphicsLayer {
                        alpha = checkAlpha
                        scaleX = 0.6f + 0.4f * checkAlpha
                        scaleY = 0.6f + 0.4f * checkAlpha
                    },
            )
        }
    }
}

/**
 * Compact horizontal theme picker shown right on the welcome screen.
 * The current theme name cross-fades underneath the swatches.
 */
@Composable
fun ThemeSwatchRow(
    theme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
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
                color = palette.accent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ThemeTile(
    option: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val preview = paletteFor(option)
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.30f),
        animationSpec = tween(220),
        label = "theme_tile_background",
    )
    val border by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.12f),
        animationSpec = tween(220),
        label = "theme_tile_border",
    )
    val selectScale by animateFloatAsState(
        targetValue = if (selected) 1.025f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "theme_tile_scale",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "theme_tile_press",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.5f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "theme_tile_check",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(180),
        label = "theme_tile_check_alpha",
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = selectScale * pressScale
                scaleY = selectScale * pressScale
            }
            .clip(shape)
            .background(background)
            .border(width = if (selected) 1.5.dp else 1.dp, color = border, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accent.copy(alpha = 0.28f)),
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 9.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            preview.accent,
                            preview.background,
                            preview.accentSecondary.copy(alpha = 0.7f),
                        ),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = option.title,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(3.dp))
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = if (selected) "Выбрано" else null,
            tint = palette.accent,
            modifier = Modifier
                .size(16.dp)
                .graphicsLayer {
                    alpha = checkAlpha
                    scaleX = checkScale
                    scaleY = checkScale
                },
        )
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White.copy(alpha = 0.82f),
    buttonSize: Dp = 34.dp,
    iconSize: Dp = 18.dp,
    background: Color = Color.White.copy(alpha = 0.06f),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "icon_button_press",
    )
    val animatedBackground by animateColorAsState(
        targetValue = background,
        animationSpec = tween(220),
        label = "icon_button_background",
    )
    Box(
        modifier = modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(animatedBackground)
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = tint.copy(alpha = 0.3f)),
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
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
    val palette = LocalGlassPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = palette.surfaceSolid,
        title = {
            Text(
                text = title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmText,
                    color = if (destructive) MaterialTheme.colorScheme.error else palette.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена", color = Color.White.copy(alpha = 0.72f))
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
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(palette.accent.copy(alpha = 0.14f))
            .border(1.dp, palette.accent.copy(alpha = 0.3f), shape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = text.uppercase(),
            color = palette.accent,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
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