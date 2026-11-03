package com.jayfay.trektheworld.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jayfay.trektheworld.ui.theme.LocalDimens

@Composable
fun BackgroundOrnate(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.onBackground,
    cornerMargin: Dp = 0.dp,
    cornerSize: Dp = 40.dp,
    strokeWidth: Dp = 2.dp,
    content: @Composable () -> Unit
) {

    val density = LocalDensity.current

    val ornatePath = remember(cornerSize, density) {
        val sizePx = with(density) { cornerSize.toPx() }
        val strokePx = with(density) { strokeWidth.toPx() }
        val marginPx = with(density) { cornerMargin.toPx() }

        Path().apply {

            val arcRadius = sizePx * 0.6f

            val startPoint = Offset(marginPx, marginPx + sizePx)
            moveTo(startPoint.x, startPoint.y)

            lineTo(marginPx, marginPx + arcRadius + strokePx)

            val arcEnd = Offset(marginPx + arcRadius, marginPx)

            val controlPoint1 = Offset(marginPx + arcRadius * 0.2f, marginPx + arcRadius * 0.2f)
            val controlPoint2 = Offset(marginPx + arcRadius * 0.2f, marginPx + arcRadius * 0.2f)

            cubicTo(
                x1 = controlPoint1.x, y1 = controlPoint1.y,
                x2 = controlPoint2.x, y2 = controlPoint2.y,
                x3 = arcEnd.x, y3 = arcEnd.y
            )

            lineTo(marginPx + sizePx, marginPx)

            moveTo(marginPx + sizePx, marginPx)
            lineTo(marginPx, marginPx)
            lineTo(marginPx, marginPx + sizePx)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val strokePx = strokeWidth.toPx()
                val style = Stroke(width = strokePx)

                val transforms = listOf(
                    Triple(Offset(0f, 0f), 0f, 0f),
                    Triple(Offset(size.width, 0f), 90f, 1f),
                    Triple(Offset(size.width, size.height), 180f, 2f),
                    Triple(Offset(0f, size.height), 270f, 3f)
                )

                transforms.forEach { (translation, rotationDegrees, scaleMult) ->
                    withTransform({
                        translate(left = translation.x, top = translation.y)
                        rotate(degrees = rotationDegrees, pivot = Offset.Zero)
                    }) {
                        drawPath(
                            path = ornatePath,
                            color = lineColor,
                            style = style
                        )
                    }
                }
            }
            .padding(all = 16.dp)
    ) {
        content()
    }
}

@Composable
fun Modifier.bracketBackground(
    color: Color = MaterialTheme.colorScheme.primary,
    curveSize: Dp = 20.dp,
    inflectionOffset: Dp = 8.dp
) = this.drawWithCache {

    val path = Path()
    val width = size.width
    val height = size.height

    val curvePx = curveSize.toPx()
    val inflectionPx = inflectionOffset.toPx()

    path.reset()

    path.moveTo(curvePx, 0f)

    path.cubicTo(
        x1 = 0f, y1 = 0f,
        x2 = 0f, y2 = curvePx / 2f,
        x3 = 0f, y3 = curvePx
    )

    val midY = height / 2f
    path.lineTo(0f, midY - curvePx)

    path.cubicTo(
        x1 = 0f, y1 = midY - (curvePx / 2f),
        x2 = inflectionPx, y2 = midY - (curvePx / 4f),
        x3 = inflectionPx, y3 = midY // The center 'point'
    )

    path.cubicTo(
        x1 = inflectionPx, y1 = midY + (curvePx / 4f),
        x2 = 0f, y2 = midY + (curvePx / 2f),
        x3 = 0f, y3 = midY + curvePx
    )

    path.lineTo(0f, height - curvePx)

    path.cubicTo(
        x1 = 0f, y1 = height - (curvePx / 2f),
        x2 = 0f, y2 = height,
        x3 = curvePx, y3 = height
    )

    path.lineTo(width - curvePx, height)

    path.cubicTo(
        x1 = width, y1 = height,
        x2 = width, y2 = height - (curvePx / 2f),
        x3 = width, y3 = height - curvePx
    )

    path.lineTo(width, midY + curvePx)

    path.cubicTo(
        x1 = width, y1 = midY + (curvePx / 2f),
        x2 = width - inflectionPx, y2 = midY + (curvePx / 4f),
        x3 = width - inflectionPx, y3 = midY
    )

    path.cubicTo(
        x1 = width - inflectionPx, y1 = midY - (curvePx / 4f),
        x2 = width, y2 = midY - (curvePx / 2f),
        x3 = width, y3 = midY - curvePx
    )

    path.lineTo(width, curvePx)

    path.cubicTo(
        x1 = width, y1 = curvePx / 2f,
        x2 = width, y2 = 0f,
        x3 = width - curvePx, y3 = 0f
    )

    path.close()

    onDrawBehind {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1F)
        )
    }
}

@Composable
fun Modifier.sideBrackets(
    color: Color = MaterialTheme.colorScheme.onBackground,
    strokeWidth: Dp = 1.dp,
    bracketWidth: Dp = 8.dp,
    inflectionOffset: Dp = 8.dp
) = this.drawWithCache {
    val width = size.width
    val height = size.height
    val midY = height / 2f

    val bracketPx = bracketWidth.toPx()
    val strokePx = strokeWidth.toPx()
    val inflectionPx = inflectionOffset.toPx()

    // --- LEFT BRACKET { ---
    val leftPath = Path().apply {
        // Top cap curve (starts inset, curves to the left edge)
        moveTo(bracketPx, 0f)
        cubicTo(
            x1 = bracketPx * 0.4f, y1 = 0f,
            x2 = 0f, y2 = bracketPx * 0.3f,
            x3 = 0f, y3 = bracketPx
        )

        // Straight line down to mid-upper curve
        lineTo(0f, midY - bracketPx)

        // Center inflection point pointing outwards to the left ({)
        cubicTo(
            x1 = 0f, y1 = midY - (bracketPx * 0.5f),
            x2 = -inflectionPx, y2 = midY - (bracketPx * 0.25f),
            x3 = -inflectionPx, y3 = midY
        )
        cubicTo(
            x1 = -inflectionPx, y1 = midY + (bracketPx * 0.25f),
            x2 = 0f, y2 = midY + (bracketPx * 0.5f),
            x3 = 0f, y3 = midY + bracketPx
        )

        // Straight line down to bottom curve
        lineTo(0f, height - bracketPx)

        // Bottom cap curve (curves right to finish the bracket)
        cubicTo(
            x1 = 0f, y1 = height - (bracketPx * 0.3f),
            x2 = bracketPx * 0.4f, y2 = height,
            x3 = bracketPx, y3 = height
        )
    }

    // --- RIGHT BRACKET } ---
    val rightPath = Path().apply {
        // Top cap curve (starts inset, curves to the right edge)
        moveTo(width - bracketPx, 0f)
        cubicTo(
            x1 = width - (bracketPx * 0.4f), y1 = 0f,
            x2 = width, y2 = bracketPx * 0.3f,
            x3 = width, y3 = bracketPx
        )

        // Straight line down to mid-upper curve
        lineTo(width, midY - bracketPx)

        // Center inflection point pointing outwards to the right (})
        cubicTo(
            x1 = width, y1 = midY - (bracketPx * 0.5f),
            x2 = width + inflectionPx, y2 = midY - (bracketPx * 0.25f),
            x3 = width + inflectionPx, y3 = midY
        )
        cubicTo(
            x1 = width + inflectionPx, y1 = midY + (bracketPx * 0.25f),
            x2 = width, y2 = midY + (bracketPx * 0.5f),
            x3 = width, y3 = midY + bracketPx
        )

        // Straight line down to bottom curve
        lineTo(width, height - bracketPx)

        // Bottom cap curve
        cubicTo(
            x1 = width, y1 = height - (bracketPx * 0.3f),
            x2 = width - (bracketPx * 0.4f), y2 = height,
            x3 = width - bracketPx, y3 = height
        )
    }

    val strokeStyle = Stroke(
        width = strokePx,
        cap = StrokeCap.Round
    )

    onDrawBehind {
        // Draw open stroke paths without filling the space between them
        drawPath(path = leftPath, color = color, style = strokeStyle)
        drawPath(path = rightPath, color = color, style = strokeStyle)
    }
}

@Composable
fun BackgroundDefault(
    modifier: Modifier = Modifier,
    innerPadding: PaddingValues,
    content: @Composable () -> Unit
) {

    Column(
        modifier = modifier
            .padding(innerPadding)
            .fillMaxSize()
    ) {

        Box(
            modifier = modifier
                .weight(1f)
                .padding(LocalDimens.current.paddingMedium)
        ) {

            BackgroundOrnate() {
                content()
            }
        }
    }
}