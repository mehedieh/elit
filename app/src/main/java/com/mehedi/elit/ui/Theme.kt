package com.mehedi.elit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mehedi.elit.R

// Expert light design system.
object C {
    // Expert light design system (references: clean light hierarchy/spacing,
    // green #168E6A + amber #FBB03B palette, ink #292D32, grey #B4B6B7).
    // Token names kept; values are the light palette so every screen inherits.
    val Bg = Color(0xFFF7F8F6)          // off-white canvas, white space
    val Panel = Color(0xFFFFFFFF)       // white cards
    val Panel2 = Color(0xFFF0F3F1)      // soft grey-green fill
    val Circle = Color(0xFFFFFFFF)
    val Border = Color(0xFFE3E8E4)
    val Divider = Color(0xFFE9EDEA)
    val Track = Color(0xFFE6EBE8)
    val Text = Color(0xFF292D32)        // ink
    val Secondary = Color(0xFF6B747A)
    val Tertiary = Color(0xFF8A9299)
    val OnWhite = Color(0xFFFFFFFF)
    val Ink = Color(0xFF292D32)
    val Purple = Color(0xFF168E6A)      // primary green
    val PurpleDeep = Color(0xFF0F6B4F)  // deep green CTA / header
    val Lavender = Color(0xFFE3F2EB)    // green tint
    val LavenderSoft = Color(0xFFEDF6F1)
    val Mint = Color(0xFFE3F2EB)
    val MintChip = Color(0xFFD6EDDF)
    val MintSoft = Color(0xFFEDF6F1)
    val YellowChip = Color(0xFFFDEBC8)  // amber tint
    val PinkChip = Color(0xFFFBE3E0)    // soft red tint
    val PinkSoft = Color(0xFFFDF0EE)
    val Green = Color(0xFF168E6A)
    val GreenDark = Color(0xFF0F6B4F)
    val RedSoft = Color(0xFFD64541)
    val Orange = Color(0xFFE8930C)      // amber darkened for text contrast
    val Amber = Color(0xFFFBB03B)
    val StatGreen = Color(0xFF168E6A)
    val StatRed = Color(0xFFE0524D)
    val StatBlue = Color(0xFF292D32)    // ink stat card
    val StatOrange = Color(0xFFFBB03B)  // amber, ink text
    // Solid matte buttons: flat fills, hairline edge, centred text.
    val MattePrimary = Color(0xFF168E6A)
    val MattePrimaryPressed = Color(0xFF0F6B4F)
    val MatteSecondary = Color(0xFFFFFFFF)
    val MatteSecondaryPressed = Color(0xFFEEF2EF)
    val MatteEdge = Color(0xFFDDE4DF)
    val MattePrimaryEdge = Color(0xFF0F6B4F)
    val MatteDisabled = Color(0xFFE6EBE8)
    // Outlined neumorphism adapted light: white raised face, soft grey
    // shadow bottom-right, white highlight top-left, thin outline.
    // Pressed = inset. Primary/selected CTA = solid green, white text.
    val NeuFace = Color(0xFFFFFFFF)
    val NeuFacePressed = Color(0xFFF2F5F3)
    val NeuPrimaryFace = Color(0xFF168E6A)
    val NeuPrimaryPressed = Color(0xFF0F6B4F)
    val NeuSelectedFace = Color(0xFFE3F2EB)
    val NeuOutline = Color(0xFFDDE4DF)
    val NeuLight = Color(0xFFFFFFFF)
    val NeuDark = Color(0xFFB4B6B7)
    val NeuDisabledFace = Color(0xFFEEF1EF)
    val NeuDisabledOutline = Color(0xFFE0E5E1)
}

/**
 * Outlined-neumorphism surface drawn behind the content: soft dual-tone
 * outer edges (light top-left, dark bottom-right) for the raised look,
 * a thin outline, and an inner dual-tone edge. [pressed] reverses the
 * edges and sinks the face (inset). Content stays centred by callers.
 * Pass radius 999.dp for a full pill/circle.
 */
fun Modifier.neuSurface(
    radius: androidx.compose.ui.unit.Dp,
    face: Color,
    outline: Color,
    pressed: Boolean = false,
    enabled: Boolean = true
): Modifier = drawBehind {
    val r = if (radius.value >= 999f) size.minDimension / 2f
            else radius.toPx().coerceAtMost(size.minDimension / 2f)
    val corner = CornerRadius(r, r)
    if (enabled && !pressed) {
        // Soft raised edges: layered offset silhouettes, light then dark.
        for (i in 4 downTo 1) {
            val d = i * 1.1.dp.toPx()
            drawRoundRect(
                color = C.NeuLight.copy(alpha = 0.9f),
                topLeft = Offset(-d, -d), size = size, cornerRadius = corner
            )
            drawRoundRect(
                color = C.NeuDark.copy(alpha = 0.20f),
                topLeft = Offset(d, d * 1.4f), size = size, cornerRadius = corner
            )
        }
    }
    drawRoundRect(color = face, size = size, cornerRadius = corner)
    // Inner dual-tone edge: raised = light top-left fading to dark
    // bottom-right; pressed/inset = the reverse.
    val hi = C.NeuLight.copy(alpha = if (pressed) 0.35f else 0.95f)
    val lo = C.NeuDark.copy(alpha = if (pressed) 0.45f else 0.28f)
    val edgeBrush = Brush.linearGradient(
        colors = if (pressed) listOf(lo, Color.Transparent, hi)
                 else listOf(hi, Color.Transparent, lo),
        start = Offset(0f, 0f), end = Offset(size.width, size.height)
    )
    val inset = 1.6.dp.toPx()
    drawRoundRect(
        brush = edgeBrush,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        cornerRadius = CornerRadius((r - inset).coerceAtLeast(0f), (r - inset).coerceAtLeast(0f)),
        style = Stroke(width = 1.6.dp.toPx())
    )
    // Thin outline on top.
    drawRoundRect(
        color = outline, size = size, cornerRadius = corner,
        style = Stroke(width = 1.25.dp.toPx())
    )
}

/** Pastel rotation for icon circles and tags. */
val Pastels = listOf(C.Lavender, C.MintChip, C.YellowChip, C.PinkChip) // dark tints

fun pastelFor(index: Int): Color = Pastels[((index % Pastels.size) + Pastels.size) % Pastels.size]

/** Thousands-safe count label: 534 -> "534", 1234 -> "1,234". */
fun formatCount(n: Int): String = String.format(java.util.Locale.US, "%,d", n)

/** Hind Siliguri covers Latin + Bangla conjuncts; bundled for offline use. */
val ElitFont = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
    Font(R.font.hind_siliguri_bold, FontWeight.SemiBold)
)

val DisplayFont = FontFamily(Font(R.font.inter, FontWeight.Bold))

/** Light theme pinned to the reference palette: off-white canvas,
 * white cards, green primary, amber accent. Every Material role set explicitly so dialogs,
 * sheets, switches and fields never fall back to system values.
 * Force-dark inversion disabled separately (themes.xml + MainActivity). */
@Composable
fun ElitTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = C.Purple,
        onPrimary = Color.White,
        primaryContainer = C.Lavender,
        onPrimaryContainer = C.Ink,
        inversePrimary = C.Lavender,
        secondary = C.PurpleDeep,
        onSecondary = Color.White,
        secondaryContainer = C.LavenderSoft,
        onSecondaryContainer = C.Ink,
        tertiary = C.GreenDark,
        onTertiary = Color.White,
        tertiaryContainer = C.MintChip,
        onTertiaryContainer = C.Ink,
        background = C.Bg,
        onBackground = C.Text,
        surface = C.Panel,
        onSurface = C.Text,
        surfaceVariant = C.Panel2,
        onSurfaceVariant = C.Secondary,
        surfaceTint = C.Panel,
        inverseSurface = C.Ink,
        inverseOnSurface = Color.White,
        error = C.RedSoft,
        onError = Color.White,
        errorContainer = C.PinkChip,
        onErrorContainer = C.Ink,
        outline = C.Border,
        outlineVariant = C.Divider,
        scrim = Color(0xFF000000),
        surfaceBright = C.Panel,
        surfaceDim = C.Panel2,
        surfaceContainerLowest = C.Panel,
        surfaceContainerLow = C.Panel,
        surfaceContainer = C.Panel,
        surfaceContainerHigh = C.Panel2,
        surfaceContainerHighest = C.Panel2
    )
    val ink = TextStyle(
        fontFamily = ElitFont, color = C.Text,
        platformStyle = PlatformTextStyle(includeFontPadding = true),
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None
        )
    )
    val type = Typography(
        displayLarge = ink.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
        displayMedium = ink.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
        displaySmall = ink.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
        headlineLarge = ink.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
        headlineMedium = ink.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
        headlineSmall = ink.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
        titleLarge = ink.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
        titleMedium = ink.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
        titleSmall = ink.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
        bodyLarge = ink.copy(fontSize = 16.sp, lineHeight = 26.sp),
        bodyMedium = ink.copy(fontSize = 14.sp, lineHeight = 22.sp),
        bodySmall = ink.copy(fontSize = 12.sp, lineHeight = 18.sp),
        labelLarge = ink.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp),
        labelMedium = ink.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp),
        labelSmall = ink.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
    )
    MaterialTheme(colorScheme = scheme, typography = type) {
        CompositionLocalProvider(
            LocalContentColor provides C.Text,
            LocalTextStyle provides ink.copy(fontSize = 14.sp, lineHeight = 22.sp),
            LocalTextSelectionColors provides TextSelectionColors(
                handleColor = C.Purple,
                backgroundColor = C.Purple.copy(alpha = 0.45f)
            )
        ) {
            // Opaque light canvas under everything, dialogs included.
            Box(Modifier.fillMaxSize().background(C.Bg)) { content() }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = C.Purple,
        fontFamily = ElitFont,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp, lineHeight = 16.sp,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/** Friendly bold section heading with an optional trailing action label. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title, color = C.Text, fontFamily = ElitFont,
            fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (action != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                action, color = C.Purple, fontFamily = ElitFont,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = (if (onAction != null) Modifier.clickable { onAction() } else Modifier)
                    .padding(vertical = 6.dp)
            )
        }
    }
}

/** White rounded card, soft neumorphic edge. The workhorse surface. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = C.Panel,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val isPressed = pressed && onClick != null
    val face = if (isPressed) C.NeuFacePressed else background
    var m = modifier
        .neuSurface(24.dp, face, C.NeuOutline, pressed = isPressed)
        .clip(RoundedCornerShape(24.dp))
    if (onClick != null) m = m.clickable(interactionSource = interaction, indication = null) { onClick() }
    Box(m.padding(20.dp)) { content() }
}

@Composable
fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    selected: Boolean = false,
    accent: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val filled = primary || selected || accent
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg = when {
        !enabled -> C.NeuDisabledFace
        filled && pressed -> C.NeuPrimaryPressed
        filled -> C.NeuPrimaryFace
        pressed -> C.NeuFacePressed
        else -> C.NeuFace
    }
    val fg = when {
        !enabled -> C.Tertiary
        filled -> Color.White
        else -> C.Text
    }
    val edge = when {
        !enabled -> C.NeuDisabledOutline
        filled -> C.MattePrimaryEdge
        else -> C.NeuOutline
    }
    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .neuSurface(999.dp, bg, edge, pressed = pressed && enabled, enabled = enabled)
            .clip(RoundedCornerShape(50))
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 24.dp, vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = ElitFont,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Filter chip: selected = solid green / white text, else white outlined. */
@Composable
fun Chip(text: String, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg = when {
        selected && pressed -> C.NeuPrimaryPressed
        selected -> C.NeuPrimaryFace
        pressed && onClick != null -> C.NeuFacePressed
        else -> C.NeuFace
    }
    var m = Modifier
        .heightIn(min = 44.dp)
        .neuSurface(999.dp, bg, if (selected) C.MattePrimaryEdge else C.NeuOutline,
            pressed = pressed && onClick != null)
        .clip(RoundedCornerShape(50))
    if (onClick != null) m = m.clickable(interactionSource = interaction, indication = null) { onClick() }
    Box(m.padding(horizontal = 18.dp, vertical = 11.dp), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = if (selected) Color.White else C.Text,
            fontFamily = ElitFont,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Static pastel tag, e.g. a category or status label on a card. */
@Composable
fun TagChip(text: String, background: Color = C.Lavender, modifier: Modifier = Modifier) {
    Box(
        modifier
            .neuSurface(999.dp, background, C.NeuOutline)
            .clip(RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = C.Ink,
            fontFamily = ElitFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Pastel (or white) circular glyph holder used inside cards and rows. */
@Composable
fun IconCircle(
    glyph: String,
    background: Color = C.Lavender,
    size: Int = 46,
    glyphColor: Color = C.Ink
) {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    Box(
        Modifier
            .size(size.dp)
            .neuSurface(999.dp, background, C.NeuOutline)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            glyph, color = glyphColor, fontFamily = ElitFont,
            fontSize = (size * 0.42f / fontScale).sp, fontWeight = FontWeight.Bold,
            lineHeight = (size * 0.52f / fontScale).sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** ELit logo mark (icon B): near-black ring, broken inner arc with dashes, white open book. */
@Composable
fun LogoMark(modifier: Modifier = Modifier, ringColor: Color = Color(0xFF168E6A)) {
    Canvas(modifier) {
        val w = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = w * 0.46f
        drawCircle(ringColor, radius = r, center = Offset(cx, cy),
            style = Stroke(width = w * 0.045f))
        drawArc(
            color = ringColor, startAngle = 55f, sweepAngle = 250f, useCenter = false,
            topLeft = Offset(cx - r * 0.82f, cy - r * 0.82f),
            size = androidx.compose.ui.geometry.Size(r * 1.64f, r * 1.64f),
            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
        )
        // Right-side dashes following the ring.
        drawArc(
            color = ringColor, startAngle = -38f, sweepAngle = 14f, useCenter = false,
            topLeft = Offset(cx - r * 0.82f, cy - r * 0.82f),
            size = androidx.compose.ui.geometry.Size(r * 1.64f, r * 1.64f),
            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
        )
        drawArc(
            color = ringColor, startAngle = -16f, sweepAngle = 12f, useCenter = false,
            topLeft = Offset(cx - r * 0.82f, cy - r * 0.82f),
            size = androidx.compose.ui.geometry.Size(r * 1.64f, r * 1.64f),
            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
        )
        // Open book: two white pages with near-black outline.
        val bw = w * 0.30f
        val top = cy - w * 0.20f
        val bottom = cy + w * 0.24f
        val left = Path().apply {
            moveTo(cx - bw, top + w * 0.05f)
            quadraticBezierTo(cx - bw * 0.45f, top - w * 0.04f, cx - w * 0.025f, top + w * 0.06f)
            lineTo(cx - w * 0.025f, bottom)
            quadraticBezierTo(cx - bw * 0.5f, bottom - w * 0.13f, cx - bw, bottom - w * 0.07f)
            close()
        }
        val right = Path().apply {
            moveTo(cx + bw, top + w * 0.05f)
            quadraticBezierTo(cx + bw * 0.45f, top - w * 0.04f, cx + w * 0.025f, top + w * 0.06f)
            lineTo(cx + w * 0.025f, bottom)
            quadraticBezierTo(cx + bw * 0.5f, bottom - w * 0.13f, cx + bw, bottom - w * 0.07f)
            close()
        }
        drawPath(left, Color(0xFFFDEBC8))
        drawPath(right, Color(0xFFFDEBC8))
        drawPath(left, ringColor, style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
        drawPath(right, ringColor, style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
    }
}

/** Circular icon button; selected = solid green. */
@Composable
fun CircleButton(glyph: String, selected: Boolean = false, onClick: () -> Unit) {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val bg = when {
        selected && pressed -> C.NeuPrimaryPressed
        selected -> C.NeuPrimaryFace
        pressed -> C.NeuFacePressed
        else -> C.NeuFace
    }
    Box(
        modifier = Modifier
            .size(46.dp)
            .neuSurface(999.dp, bg, if (selected) C.MattePrimaryEdge else C.NeuOutline, pressed = pressed)
            .clip(CircleShape)
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = if (selected) Color.White else C.Text,
            fontFamily = ElitFont,
            fontSize = (18f / fontScale).sp,
            lineHeight = (22f / fontScale).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1, textAlign = TextAlign.Center
        )
    }
}

/** Green progress bar on a light track. */
@Composable
fun ThinProgress(fraction: Float, modifier: Modifier = Modifier) {
    val f = fraction.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
    ) {
        drawRect(color = C.Track)
        if (f > 0f) {
            drawRect(
                color = C.Purple,
                size = androidx.compose.ui.geometry.Size(size.width * f, size.height)
            )
        }
    }
}

/** Score ring for the quiz result screen (green arc, score in centre). */
@Composable
fun ScoreRing(score: Int, total: Int, modifier: Modifier = Modifier) {
    val f = if (total == 0) 0f else (score.toFloat() / total).coerceIn(0f, 1f)
    Box(modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2f
            drawArc(
                color = C.Track, startAngle = -90f, sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (f > 0f) {
                drawArc(
                    color = C.Purple, startAngle = -90f, sweepAngle = 360f * f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$score/$total", color = C.Text, fontFamily = ElitFont,
                fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 29.sp,
                textAlign = TextAlign.Center, maxLines = 1
            )
            Text(
                "your score", color = C.Secondary, fontFamily = ElitFont,
                fontSize = 11.sp, lineHeight = 15.sp, textAlign = TextAlign.Center, maxLines = 1
            )
        }
    }
}

/** Coloured result stat card (green/red/ink/amber). */
@Composable
fun StatCard(
    value: String,
    label: String,
    background: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .heightIn(min = 76.dp)
            .neuSurface(18.dp, background, C.NeuOutline)
            .clip(RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        val fg = if (background == C.StatOrange) C.Ink else Color.White
        Column {
            Text(
                value, color = fg, fontFamily = ElitFont,
                fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                label, color = fg.copy(alpha = 0.92f), fontFamily = ElitFont,
                fontSize = 12.sp, lineHeight = 17.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .neuSurface(999.dp, C.NeuFace, C.NeuOutline, pressed = true)
            .clip(RoundedCornerShape(50))
            .padding(horizontal = 20.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = C.Tertiary, fontFamily = ElitFont, fontSize = 17.sp, lineHeight = 20.sp, maxLines = 1)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, color = C.Tertiary, fontFamily = ElitFont, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = C.Text, fontFamily = ElitFont, fontSize = 14.sp, lineHeight = 20.sp),
                cursorBrush = SolidColor(C.Purple),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun NoteField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .neuSurface(999.dp, C.NeuFace, C.NeuOutline, pressed = true)
            .clip(RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                placeholder, color = C.Tertiary, fontFamily = ElitFont,
                fontSize = 14.sp, lineHeight = 21.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                color = C.Text, fontFamily = ElitFont,
                fontSize = 14.sp, lineHeight = 22.sp
            ),
            cursorBrush = SolidColor(C.Purple),
            modifier = Modifier.fillMaxWidth().padding(top = 1.dp)
        )
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            if (onBack != null) {
                CircleButton("‹") { onBack() }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = C.Text,
                    fontFamily = ElitFont,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 36.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 19.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (trailing != null) { Spacer(Modifier.width(12.dp)); trailing() }
        }
    }
}

@Composable
fun EmptyState(title: String, body: String) {
    Panel(Modifier.fillMaxWidth()) {
        Column {
            IconCircle("✦", C.Lavender, 44)
            Spacer(Modifier.height(12.dp))
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(body, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
fun DividerLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(C.Divider)
    )
}
