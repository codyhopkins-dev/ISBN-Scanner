package com.hopkins.isbnscanner.ui.scan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ScannerFrame(
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val frameWidth = size.width * 0.80f
        val frameHeight = size.height * 0.35f

        val left = (size.width - frameWidth) / 2f
        val top = (size.height - frameHeight) / 2f
        val right = left + frameWidth
        val bottom = top + frameHeight

        val strokeWidth = 4.dp.toPx()
        val cornerLength = 28.dp.toPx()
        val cornerRadius = 12.dp.toPx()

        drawRoundRect(
            color = Color.Gray.copy(alpha = 0.3f),
            topLeft = Offset(left, top),
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(cornerRadius)
        )

        val path = Path().apply {
            // Top-left corner
            moveTo(left, top + cornerLength)
            lineTo(left, top + cornerRadius)
            quadraticBezierTo(
                left, top,
                left + cornerRadius, top
            )
            lineTo(left + cornerLength, top)

            // Top-right corner
            moveTo(right - cornerLength, top)
            lineTo(right - cornerRadius, top)
            quadraticBezierTo(
                right, top,
                right, top + cornerRadius
            )
            lineTo(right, top + cornerLength)

            // Bottom-left corner
            moveTo(left, bottom - cornerLength)
            lineTo(left, bottom - cornerRadius)
            quadraticBezierTo(
                left, bottom,
                left + cornerRadius, bottom
            )
            lineTo(left + cornerLength, bottom)

            // Bottom-right corner
            moveTo(right - cornerLength, bottom)
            lineTo(right - cornerRadius, bottom)
            quadraticBezierTo(
                right, bottom,
                right, bottom - cornerRadius
            )
            lineTo(right, bottom - cornerLength)
        }

        drawPath(
            path = path,
            color = Color.Black,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ScannerFramePreview() {
    ScannerFrame(
        modifier = Modifier
            .fillMaxWidth()
            .size(400.dp)
    )
}