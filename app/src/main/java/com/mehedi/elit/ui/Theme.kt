package com.mehedi.elit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mehedi.elit.R

// Light, friendly education design system.
// Soft grey canvas, white rounded cards, pastel accents, black pill actions.
object C {
    val Bg = Color(0xFFF3F3F5)
    val Panel = Color(0xFFFFFFFF)
    val Panel2 = Color(0xFFF0F0F3)
    val Circle = Color(0xFFFFFFFF)
    val Border = Color(0xFFECECF0)
    val Divider = Color(0xFFECECF0)
    val Track = Color(0xFFE7E7EC)
    val Text = Color(0xFF141414)
    val Secondary = Color(0xFF8A8A93)
    val Tertiary = Color(0xFFA6A6AE)
    val OnWhite = Color(0xFF141414)
    val Ink = Color(0xFF141414)
    val Purple = Color(0xFF9B8CF2)
    val PurpleDeep = Color(0xFFA794F5)
    val Lavender = Color(0xFFD8D0FB)
    val LavenderSoft = Color(0xFFEFEBFE)
    val Mint = Color(0xFFA9EBC0)
    val MintChip = Color(0xFFC9F2D4)
    val MintSoft = Color(0xFFE4F8EA)
    val YellowChip = Color(0xFFFFD9A0)
    val PinkChip = Color(0xFFFFD6E0)
    val PinkSoft = Color(0xFFFFEDF1)
    val Green = Color(0xFF6FD68A)
    val GreenDark = Color(0xFF2E7D46)
    val RedSoft = Color(0xFFC2435E)
}

/** Pastel rotation for icon circles and tags. */
val Pastels = listOf(C.Lavender, C.MintChip, C.YellowChip, C.PinkChip)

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

/**
 * Light-only theme. NEVER dark, NEVER dynamic: the scheme is pinned to the
 * pastel design so a dark-mode phone renders exactly the light mock.
 * Every Material colour role is set explicitly (not just background/surface)
 * so Material defaults that read other roles — Switch, Slider, dialogs,
 * bottom sheets, menus, text-field indicators, ripples, selection handles —
 * can never fall back to a dark or system-derived value. The OS-level
 * Force-dark inversion is disabled separately (themes.xml + MainActivity).
 */
@Composable
fun ElitTheme(content: @Composable () -> Unit) {
    val scheme = lightColorScheme(
        primary = C.Purple,
        onPrimary = Color.White,
        primaryContainer = C.Lavender,
        onPrimaryContainer = C.Ink,
        inversePrimary = C.Lavender,
        secondary = Color(0xFF6C5BD8),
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
        scrim = Color(0xFF141414),
        surfaceBright = C.Panel,
        surfaceDim = C.Panel2,
        surfaceContainerLowest = C.Panel,
        surfaceContainerLow = C.Panel,
        surfaceContainer = C.Panel,
        surfaceContainerHigh = C.Panel2,
        surfaceContainerHighest = C.Track
    )
    val ink = TextStyle(fontFamily = ElitFont, color = C.Text)
    val type = Typography(
        displayLarge = ink.copy(fontSize = 34.sp, fontWeight = FontWeight.Bold, lineHeight = 40.sp),
        displayMedium = ink.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
        displaySmall = ink.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
        headlineLarge = ink.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
        headlineMedium = ink.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
        headlineSmall = ink.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp),
        titleLarge = ink.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
        titleMedium = ink.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 23.sp),
        titleSmall = ink.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp),
        bodyLarge = ink.copy(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = ink.copy(fontSize = 14.sp, lineHeight = 21.sp),
        bodySmall = ink.copy(fontSize = 12.sp, lineHeight = 17.sp),
        labelLarge = ink.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp),
        labelMedium = ink.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
        labelSmall = ink.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 15.sp)
    )
    MaterialTheme(colorScheme = scheme, typography = type) {
        CompositionLocalProvider(
            LocalContentColor provides C.Text,
            LocalTextStyle provides ink.copy(fontSize = 14.sp, lineHeight = 21.sp),
            LocalTextSelectionColors provides TextSelectionColors(
                handleColor = C.Purple,
                backgroundColor = C.Lavender.copy(alpha = 0.55f)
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
        color = C.Secondary,
        fontFamily = ElitFont,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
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
            fontSize = 19.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (action != null) {
            Text(
                action, color = C.Secondary, fontFamily = ElitFont,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = if (onAction != null) Modifier.clickable { onAction() } else Modifier
            )
        }
    }
}

/** White rounded card with a soft shadow. The workhorse surface. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    background: Color = C.Panel,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    var m = modifier
        .shadow(3.dp, shape)
        .clip(shape)
        .background(background)
        .border(1.dp, C.Border, shape)
    if (onClick != null) m = m.clickable { onClick() }
    Box(m.padding(18.dp)) { content() }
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
    val filled = primary || selected
    val bg = when {
        !enabled -> C.Track
        accent -> C.Purple
        filled -> C.Ink
        else -> C.Panel
    }
    val fg = when {
        !enabled -> C.Tertiary
        accent || filled -> Color.White
        else -> C.Text
    }
    Box(
        modifier = modifier
            .shadow(if (enabled && (accent || filled)) 4.dp else 2.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, if (enabled && (accent || filled)) bg else C.Border, RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = ElitFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Pill filter chip: selected = black fill / white text, else white with grey border. */
@Composable
fun Chip(text: String, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    var m = Modifier
        .shadow(if (selected) 3.dp else 1.dp, RoundedCornerShape(50))
        .clip(RoundedCornerShape(50))
        .background(if (selected) C.Ink else C.Panel)
        .border(1.dp, if (selected) C.Ink else C.Border, RoundedCornerShape(50))
    if (onClick != null) m = m.clickable { onClick() }
    Box(m.padding(horizontal = 16.dp, vertical = 9.dp)) {
        Text(
            text = text,
            color = if (selected) Color.White else C.Secondary,
            fontFamily = ElitFont,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/** Static pastel tag, e.g. a category or status label on a card. */
@Composable
fun TagChip(text: String, background: Color = C.Lavender, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 11.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = C.Ink,
            fontFamily = ElitFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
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
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            glyph, color = glyphColor, fontFamily = ElitFont,
            fontSize = (size * 0.42f).sp, fontWeight = FontWeight.Bold
        )
    }
}

/** ELit logo mark (icon B): near-black ring, broken inner arc with dashes, white open book. */
@Composable
fun LogoMark(modifier: Modifier = Modifier, ringColor: Color = Color(0xFF1F222B)) {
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
        drawPath(left, Color.White)
        drawPath(right, Color.White)
        drawPath(left, ringColor, style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
        drawPath(right, ringColor, style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
    }
}

/** Circular white icon button with a subtle shadow; selected = black fill. */
@Composable
fun CircleButton(glyph: String, selected: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(if (selected) C.Ink else C.Circle)
            .border(1.dp, if (selected) C.Ink else C.Border, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = if (selected) Color.White else C.Text,
            fontFamily = ElitFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Hatched progress bar: green fill over a diagonally striped track. */
@Composable
fun ThinProgress(fraction: Float, modifier: Modifier = Modifier) {
    val f = fraction.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(50))
    ) {
        // Track
        drawRect(color = C.Track)
        // Diagonal hatching on the track
        val step = size.height * 1.1f
        var x = -size.height
        while (x < size.width + size.height) {
            drawLine(
                color = Color.White.copy(alpha = 0.55f),
                start = Offset(x, size.height),
                end = Offset(x + size.height, 0f),
                strokeWidth = size.height * 0.32f
            )
            x += step
        }
        // Green fill
        val fillWidth = size.width * f
        if (fillWidth > 0f) {
            drawRect(color = C.Green, size = androidx.compose.ui.geometry.Size(fillWidth, size.height))
            var fx = -size.height
            while (fx < fillWidth + size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.35f),
                    start = Offset(fx, size.height),
                    end = Offset(fx + size.height, 0f),
                    strokeWidth = size.height * 0.32f
                )
                fx += step
            }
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
            .shadow(2.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(C.Panel)
            .border(1.dp, C.Border, RoundedCornerShape(50))
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = C.Tertiary, fontFamily = ElitFont, fontSize = 17.sp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, color = C.Tertiary, fontFamily = ElitFont, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = C.Text, fontFamily = ElitFont, fontSize = 14.sp),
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
            .clip(RoundedCornerShape(20.dp))
            .background(C.Panel2)
            .border(1.dp, C.Border, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        if (value.isEmpty()) {
            Text(placeholder, color = C.Tertiary, fontFamily = ElitFont, fontSize = 14.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                color = C.Text, fontFamily = ElitFont,
                fontSize = 14.sp, lineHeight = 21.sp
            ),
            cursorBrush = SolidColor(C.Purple),
            modifier = Modifier.fillMaxWidth()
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
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    lineHeight = 33.sp
                )
                if (subtitle != null) {
                    Text(subtitle, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp)
                }
            }
            if (trailing != null) trailing()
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
                fontSize = 17.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(body, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 19.sp)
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
