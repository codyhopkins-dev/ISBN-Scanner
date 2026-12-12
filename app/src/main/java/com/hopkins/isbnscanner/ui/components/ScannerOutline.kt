package com.hopkins.isbnscanner.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ScannerOutline(
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        val lineY = canvasHeight * 0.15f
        val lineX = canvasWidth * 0.15f

        drawLine(
            start = Offset(x = lineX, y = lineY),
            end = Offset(x = lineX, y = canvasHeight * 0.25f),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = lineX, y = lineY),
            end = Offset(x = canvasWidth * 0.30f, y = lineY),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = canvasWidth * .85f, y = lineY),
            end = Offset(x = canvasWidth * .85f, y = canvasHeight * 0.25f),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = canvasWidth * .85f, y = lineY),
            end = Offset(x = canvasWidth * 0.70f, y = lineY ),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = lineX, y = canvasHeight * .85f),
            end = Offset(x = lineX, y = canvasHeight * 0.75f),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = lineX, y = canvasHeight * .85f),
            end = Offset(x = canvasWidth * 0.30f, y = canvasHeight * .85f),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = canvasWidth * .85f, y = canvasHeight * .85f),
            end = Offset(x = canvasWidth * .85f, y = canvasHeight * 0.75f),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawLine(
            start = Offset(x = canvasWidth * .85f, y = canvasHeight * .85f),
            end = Offset(x = canvasWidth * 0.70f, y = canvasHeight * .85f),
            color = Color.Black,
            strokeWidth = 25f
        )

        drawRect(
            color = Color.Gray.copy(.3f),
            topLeft = Offset(x = lineX, y = lineY),
            size = size / 1.43f
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ScannerOutlinePreview() {
    ScannerOutline(
        modifier = Modifier.fillMaxWidth()
            .size(400.dp)
    )
}