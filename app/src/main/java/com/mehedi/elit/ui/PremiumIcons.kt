package com.mehedi.elit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Premium vector icons: one geometry, one stroke weight, rounded joins.
 *  Drawn on Canvas so no icon font / glyph tofu, identical on every device. */
enum class PIcon {
    Gift, Bank, Sprout, Pen, Book, Briefcase, Money, Ruler, Doc, Scale,
    Nurse, Stethoscope, Building, Shield, Heart, Archive, Badge, Calendar,
    Wrong, Chart, Chevron, Layers, Shuffle, Clock, Star, Target, Refresh
}

@Composable
fun PremiumIcon(
    icon: PIcon,
    color: Color = C.PurpleDeep,
    size: Dp = 26.dp,
    filled: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier.size(size)) {
        val w = this.size.minDimension
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thin = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun pt(x: Float, y: Float) = Offset(w * x, w * y)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, s: Stroke = stroke) =
            drawLine(color, pt(x1, y1), pt(x2, y2), strokeWidth = s.width, cap = StrokeCap.Round)
        // block last so call sites can use trailing-lambda syntax: path { ... }
        fun path(s: Stroke = stroke, block: Path.() -> Unit) {
            val p = Path().apply(block)
            if (filled) drawPath(p, color) else drawPath(p, color, style = s)
        }
        fun rrect(x: Float, y: Float, rw: Float, rh: Float, r: Float, s: Stroke = stroke) {
            if (filled) drawRoundRect(color, pt(x, y), Size(w * rw, w * rh), CornerRadius(w * r, w * r))
            else drawRoundRect(color, pt(x, y), Size(w * rw, w * rh), CornerRadius(w * r, w * r), style = s)
        }
        when (icon) {
            PIcon.Gift -> {
                // Box + lid + ribbon + two clear bow loops.
                drawCircle(color, w * 0.11f, pt(0.36f, 0.24f), style = stroke)
                drawCircle(color, w * 0.11f, pt(0.64f, 0.24f), style = stroke)
                rrect(0.14f, 0.36f, 0.72f, 0.14f, 0.04f)
                path { moveTo(w*.20f,w*.50f); lineTo(w*.20f,w*.86f); lineTo(w*.80f,w*.86f); lineTo(w*.80f,w*.50f) }
                line(0.50f, 0.36f, 0.50f, 0.86f)
            }
            PIcon.Bank -> {
                path { moveTo(w*.12f,w*.34f); lineTo(w*.50f,w*.14f); lineTo(w*.88f,w*.34f); close() }
                line(0.14f, 0.42f, 0.86f, 0.42f)
                listOf(0.24f, 0.42f, 0.58f, 0.76f).forEach { line(it, 0.50f, it, 0.76f) }
                line(0.14f, 0.84f, 0.86f, 0.84f)
                drawCircle(color, w * 0.045f, pt(0.50f, 0.30f))
            }
            PIcon.Sprout -> {
                // Stem with two solid-reading leaves.
                line(0.50f, 0.88f, 0.50f, 0.48f)
                path { moveTo(w*.50f,w*.54f); lineTo(w*.24f,w*.34f); lineTo(w*.20f,w*.14f); lineTo(w*.42f,w*.18f); lineTo(w*.50f,w*.38f); close() }
                path { moveTo(w*.50f,w*.46f); lineTo(w*.76f,w*.26f); lineTo(w*.80f,w*.08f); lineTo(w*.58f,w*.12f); lineTo(w*.50f,w*.30f); close() }
                line(0.26f, 0.88f, 0.74f, 0.88f)
            }
            PIcon.Pen -> {
                path { moveTo(w*.68f,w*.14f); lineTo(w*.86f,w*.32f); lineTo(w*.38f,w*.80f); lineTo(w*.16f,w*.86f); lineTo(w*.22f,w*.64f); close() }
                line(0.60f, 0.22f, 0.78f, 0.40f, thin)
                line(0.16f, 0.92f, 0.62f, 0.92f, thin)
            }
            PIcon.Book -> {
                path { moveTo(w*.50f,w*.24f); lineTo(w*.18f,w*.17f); lineTo(w*.18f,w*.78f); lineTo(w*.50f,w*.85f); close() }
                path { moveTo(w*.50f,w*.24f); lineTo(w*.82f,w*.17f); lineTo(w*.82f,w*.78f); lineTo(w*.50f,w*.85f); close() }
                line(0.50f, 0.24f, 0.50f, 0.85f, thin)
            }
            PIcon.Briefcase -> {
                rrect(0.38f, 0.14f, 0.24f, 0.16f, 0.05f)
                rrect(0.12f, 0.30f, 0.76f, 0.54f, 0.08f)
                line(0.12f, 0.52f, 0.88f, 0.52f, thin)
                rrect(0.43f, 0.46f, 0.14f, 0.12f, 0.03f, thin)
            }
            PIcon.Money -> {
                rrect(0.10f, 0.24f, 0.80f, 0.52f, 0.08f)
                drawCircle(color, w * 0.14f, pt(0.50f, 0.50f), style = thin)
                drawCircle(color, w * 0.035f, pt(0.20f, 0.34f))
                drawCircle(color, w * 0.035f, pt(0.80f, 0.66f))
            }
            PIcon.Ruler -> {
                // Diagonal ruler: closed band + ticks inside it.
                path { moveTo(w*.18f,w*.76f); lineTo(w*.76f,w*.18f); lineTo(w*.90f,w*.32f); lineTo(w*.32f,w*.90f); close() }
                line(0.36f, 0.62f, 0.44f, 0.70f, thin)
                line(0.50f, 0.48f, 0.58f, 0.56f, thin)
                line(0.64f, 0.34f, 0.72f, 0.42f, thin)
            }
            PIcon.Doc -> {
                path { moveTo(w*.26f,w*.10f); lineTo(w*.58f,w*.10f); lineTo(w*.76f,w*.28f); lineTo(w*.76f,w*.90f); lineTo(w*.26f,w*.90f); close() }
                path { moveTo(w*.58f,w*.10f); lineTo(w*.58f,w*.28f); lineTo(w*.76f,w*.28f) }
                line(0.36f, 0.46f, 0.66f, 0.46f, thin)
                line(0.36f, 0.60f, 0.66f, 0.60f, thin)
                line(0.36f, 0.74f, 0.56f, 0.74f, thin)
            }
            PIcon.Scale -> {
                line(0.50f, 0.16f, 0.50f, 0.80f)
                line(0.16f, 0.26f, 0.84f, 0.26f)
                drawCircle(color, w * 0.05f, pt(0.50f, 0.16f))
                listOf(0.22f, 0.78f).forEach { cx ->
                    line(cx, 0.26f, cx - 0.12f, 0.52f, thin)
                    line(cx, 0.26f, cx + 0.12f, 0.52f, thin)
                    path { moveTo(w*(cx-.15f),w*.52f); quadraticBezierTo(w*cx,w*.68f,w*(cx+.15f),w*.52f) }
                }
                line(0.32f, 0.88f, 0.68f, 0.88f)
            }
            PIcon.Nurse -> {
                drawCircle(color, w * 0.16f, pt(0.50f, 0.32f), style = stroke)
                path { moveTo(w*.20f,w*.88f); quadraticBezierTo(w*.24f,w*.62f,w*.50f,w*.62f); quadraticBezierTo(w*.76f,w*.62f,w*.80f,w*.88f) }
                line(0.50f, 0.24f, 0.50f, 0.40f, thin)
                line(0.42f, 0.32f, 0.58f, 0.32f, thin)
            }
            PIcon.Stethoscope -> {
                path { moveTo(w*.28f,w*.16f); lineTo(w*.28f,w*.42f); quadraticBezierTo(w*.28f,w*.64f,w*.50f,w*.64f); quadraticBezierTo(w*.72f,w*.64f,w*.72f,w*.42f); lineTo(w*.72f,w*.16f) }
                drawCircle(color, w * 0.06f, pt(0.28f, 0.14f))
                drawCircle(color, w * 0.06f, pt(0.72f, 0.14f))
                line(0.50f, 0.64f, 0.50f, 0.80f, thin)
                drawCircle(color, w * 0.10f, pt(0.62f, 0.80f), style = stroke)
                drawCircle(color, w * 0.035f, pt(0.62f, 0.80f))
            }
            PIcon.Building -> {
                rrect(0.24f, 0.12f, 0.52f, 0.76f, 0.05f)
                listOf(0.28f, 0.44f, 0.60f).forEach { y ->
                    listOf(0.38f, 0.54f).forEach { x -> drawCircle(color, w * 0.032f, pt(x + 0.04f, y)) }
                }
                path { moveTo(w*.44f,w*.88f); lineTo(w*.44f,w*.74f); quadraticBezierTo(w*.50f,w*.68f,w*.56f,w*.74f); lineTo(w*.56f,w*.88f) }
            }
            PIcon.Shield -> {
                path { moveTo(w*.50f,w*.10f); lineTo(w*.82f,w*.22f); lineTo(w*.82f,w*.48f); quadraticBezierTo(w*.82f,w*.76f,w*.50f,w*.90f); quadraticBezierTo(w*.18f,w*.76f,w*.18f,w*.48f); lineTo(w*.18f,w*.22f); close() }
                path { moveTo(w*.36f,w*.50f); lineTo(w*.46f,w*.60f); lineTo(w*.66f,w*.38f) }
            }
            PIcon.Heart -> {
                path {
                    moveTo(w*.50f,w*.86f)
                    cubicTo(w*.16f,w*.62f,w*.12f,w*.40f,w*.24f,w*.26f)
                    cubicTo(w*.36f,w*.13f,w*.50f,w*.22f,w*.50f,w*.34f)
                    cubicTo(w*.50f,w*.22f,w*.64f,w*.13f,w*.76f,w*.26f)
                    cubicTo(w*.88f,w*.40f,w*.84f,w*.62f,w*.50f,w*.86f)
                    close()
                }
            }
            PIcon.Archive -> {
                rrect(0.14f, 0.16f, 0.72f, 0.18f, 0.05f)
                path { moveTo(w*.20f,w*.34f); lineTo(w*.20f,w*.84f); lineTo(w*.80f,w*.84f); lineTo(w*.80f,w*.34f) }
                line(0.40f, 0.56f, 0.60f, 0.56f)
            }
            PIcon.Badge -> {
                // Rosette seal with check.
                val cx = 0.50f; val cy = 0.44f
                for (i in 0 until 10) {
                    val a = Math.toRadians(i * 36.0 - 90.0)
                    val r = if (i % 2 == 0) 0.34f else 0.29f
                    drawCircle(color, w * 0.028f,
                        pt(cx + (r * kotlin.math.cos(a)).toFloat(), cy + (r * kotlin.math.sin(a)).toFloat()))
                }
                drawCircle(color, w * 0.27f, pt(cx, cy), style = thin)
                path { moveTo(w*.38f,w*.45f); lineTo(w*.47f,w*.54f); lineTo(w*.64f,w*.34f) }
                path { moveTo(w*.36f,w*.68f); lineTo(w*.30f,w*.90f); lineTo(w*.46f,w*.80f) }
                path { moveTo(w*.64f,w*.68f); lineTo(w*.70f,w*.90f); lineTo(w*.54f,w*.80f) }
            }
            PIcon.Calendar -> {
                rrect(0.14f, 0.20f, 0.72f, 0.66f, 0.08f)
                line(0.14f, 0.38f, 0.86f, 0.38f, thin)
                line(0.32f, 0.12f, 0.32f, 0.28f)
                line(0.68f, 0.12f, 0.68f, 0.28f)
                drawCircle(color, w * 0.04f, pt(0.34f, 0.56f))
                drawCircle(color, w * 0.04f, pt(0.52f, 0.56f))
                drawCircle(color, w * 0.04f, pt(0.34f, 0.72f))
            }
            PIcon.Wrong -> {
                // Octagon with X, like reference.
                val p = Path()
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0 + 22.5)
                    val x = 0.50f + 0.38f * kotlin.math.cos(a).toFloat()
                    val y = 0.50f + 0.38f * kotlin.math.sin(a).toFloat()
                    if (i == 0) p.moveTo(w * x, w * y) else p.lineTo(w * x, w * y)
                }
                p.close()
                if (filled) drawPath(p, color) else drawPath(p, color, style = stroke)
                line(0.38f, 0.38f, 0.62f, 0.62f)
                line(0.62f, 0.38f, 0.38f, 0.62f)
            }
            PIcon.Chart -> {
                line(0.16f, 0.86f, 0.88f, 0.86f)
                listOf(0.30f to 0.58f, 0.50f to 0.38f, 0.70f to 0.24f).forEach { (x, top) ->
                    line(x, 0.86f, x, top)
                }
            }
            PIcon.Chevron -> path { moveTo(w*.38f,w*.20f); lineTo(w*.64f,w*.50f); lineTo(w*.38f,w*.80f) }
            PIcon.Layers -> {
                path { moveTo(w*.50f,w*.14f); lineTo(w*.88f,w*.34f); lineTo(w*.50f,w*.54f); lineTo(w*.12f,w*.34f); close() }
                path { moveTo(w*.12f,w*.54f); lineTo(w*.50f,w*.74f); lineTo(w*.88f,w*.54f) }
                path { moveTo(w*.12f,w*.72f); lineTo(w*.50f,w*.90f); lineTo(w*.88f,w*.72f) }
            }
            PIcon.Shuffle -> {
                path { moveTo(w*.14f,w*.30f); cubicTo(w*.44f,w*.30f,w*.56f,w*.70f,w*.78f,w*.70f) }
                path { moveTo(w*.14f,w*.70f); cubicTo(w*.44f,w*.70f,w*.56f,w*.30f,w*.78f,w*.30f) }
                path { moveTo(w*.66f,w*.18f); lineTo(w*.82f,w*.30f); lineTo(w*.66f,w*.42f) }
                path { moveTo(w*.66f,w*.58f); lineTo(w*.82f,w*.70f); lineTo(w*.66f,w*.82f) }
            }
            PIcon.Clock -> {
                drawCircle(color, w * 0.38f, pt(0.50f, 0.50f), style = stroke)
                line(0.50f, 0.50f, 0.50f, 0.30f)
                line(0.50f, 0.50f, 0.64f, 0.58f)
            }
            PIcon.Star -> {
                val p = Path()
                for (i in 0 until 10) {
                    val a = Math.toRadians(i * 36.0 - 90.0)
                    val r = if (i % 2 == 0) 0.40f else 0.17f
                    val x = 0.50f + r * kotlin.math.cos(a).toFloat()
                    val y = 0.52f + r * kotlin.math.sin(a).toFloat()
                    if (i == 0) p.moveTo(w * x, w * y) else p.lineTo(w * x, w * y)
                }
                p.close()
                if (filled) drawPath(p, color) else drawPath(p, color, style = stroke)
            }
            PIcon.Target -> {
                drawCircle(color, w * 0.38f, pt(0.50f, 0.50f), style = stroke)
                drawCircle(color, w * 0.22f, pt(0.50f, 0.50f), style = thin)
                drawCircle(color, w * 0.07f, pt(0.50f, 0.50f))
            }
            PIcon.Refresh -> {
                drawArc(color, 35f, 300f, false, pt(0.18f, 0.18f),
                    Size(w * 0.64f, w * 0.64f), style = stroke)
                path { moveTo(w*.84f,w*.14f); lineTo(w*.84f,w*.40f); lineTo(w*.58f,w*.40f) }
            }
        }
    }
}

/** Premium icon in a soft tinted rounded-square / circle holder. */
@Composable
fun PremiumIconBadge(
    icon: PIcon,
    background: Color = C.Lavender,
    iconColor: Color = C.PurpleDeep,
    size: Dp = 48.dp,
    circle: Boolean = false
) {
    androidx.compose.foundation.layout.Box(
        Modifier
            .size(size)
            .neuSurface(if (circle) 999.dp else 12.dp, background, C.NeuOutline)
            .clip(if (circle) androidx.compose.foundation.shape.CircleShape else androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        PremiumIcon(icon, iconColor, size * 0.56f)
    }
}
