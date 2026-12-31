package com.mehedi.elit.ui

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mehedi.elit.R

// Strict matte monochromatic design system (CKMRA camera-hardware language).
// No glass, no blur, no gradients, no colour washes. Selected = white fill.
object C {
    val Bg = Color(0xFF0B0B0B)
    val Panel = Color(0xFF161616)
    val Panel2 = Color(0xFF1E1E1E)
    val Circle = Color(0xFF1A1A1A)
    val Border = Color(0xFF2A2A2A)
    val Divider = Color(0xFF242424)
    val Track = Color(0xFF2E2E2E)
    val Text = Color(0xFFFFFFFF)
    val Secondary = Color(0xFF9A9A9A)
    val Tertiary = Color(0xFF6E6E6E)
    val OnWhite = Color(0xFF0B0B0B)
}

/** Hind Siliguri covers Latin + Bangla conjuncts; bundled for offline use. */
val ElitFont = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_medium, FontWeight.Medium),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
    Font(R.font.hind_siliguri_bold, FontWeight.SemiBold)
)

val DisplayFont = FontFamily(Font(R.font.inter, FontWeight.Bold))

@Composable
fun ElitTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        background = C.Bg,
        surface = C.Panel,
        onBackground = C.Text,
        onSurface = C.Text,
        primary = C.Text,
        onPrimary = C.OnWhite,
        secondary = C.Secondary,
        outline = C.Border
    )
    val type = Typography(
        bodyLarge = TextStyle(fontFamily = ElitFont, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = ElitFont, fontSize = 14.sp, lineHeight = 21.sp),
        titleLarge = TextStyle(
            fontFamily = ElitFont, fontSize = 22.sp,
            fontWeight = FontWeight.Bold, lineHeight = 28.sp
        ),
        titleMedium = TextStyle(
            fontFamily = ElitFont, fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold, lineHeight = 23.sp
        )
    )
    MaterialTheme(colorScheme = scheme, typography = type, content = content)
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = C.Secondary,
        fontFamily = ElitFont,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 2.sp,
        modifier = modifier
    )
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    var m = modifier
        .clip(RoundedCornerShape(20.dp))
        .background(C.Panel)
        .border(1.dp, C.Border, RoundedCornerShape(20.dp))
    if (onClick != null) m = m.clickable { onClick() }
    Box(m.padding(16.dp)) { content() }
}

@Composable
fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val filled = primary || selected
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (filled) C.Text else C.Panel2)
            .border(1.dp, if (filled) C.Text else C.Border, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (filled) C.OnWhite else C.Text,
            fontFamily = ElitFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Chip(text: String, selected: Boolean = false, onClick: (() -> Unit)? = null) {
    var m = Modifier
        .clip(RoundedCornerShape(50))
        .background(if (selected) C.Text else C.Panel2)
        .border(1.dp, if (selected) C.Text else C.Border, RoundedCornerShape(50))
    if (onClick != null) m = m.clickable { onClick() }
    Box(m.padding(horizontal = 12.dp, vertical = 6.dp)) {
        Text(
            text = text,
            color = if (selected) C.OnWhite else C.Secondary,
            fontFamily = ElitFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun CircleButton(glyph: String, selected: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (selected) C.Text else C.Circle)
            .border(1.dp, if (selected) C.Text else C.Border, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = if (selected) C.OnWhite else C.Text,
            fontFamily = ElitFont,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ThinProgress(fraction: Float, modifier: Modifier = Modifier) {
    val f = fraction.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(RoundedCornerShape(50))
            .background(C.Track)
    ) {
        Box(
            Modifier
                .fillMaxWidth(f)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(C.Text)
        )
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(C.Panel)
            .border(1.dp, C.Border, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (value.isEmpty()) {
            Text(placeholder, color = C.Tertiary, fontFamily = ElitFont, fontSize = 14.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(color = C.Text, fontFamily = ElitFont, fontSize = 14.sp),
            cursorBrush = SolidColor(C.Text),
            modifier = Modifier.fillMaxWidth()
        )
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
            .clip(RoundedCornerShape(16.dp))
            .background(C.Panel2)
            .border(1.dp, C.Border, RoundedCornerShape(16.dp))
            .padding(14.dp)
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
            cursorBrush = SolidColor(C.Text),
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
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 31.sp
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
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold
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
