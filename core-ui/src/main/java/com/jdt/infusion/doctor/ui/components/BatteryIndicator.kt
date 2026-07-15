package com.jdt.infusion.doctor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.ui.theme.ColorCriticalRed
import com.jdt.infusion.doctor.ui.theme.ColorWarningOrange
import com.jdt.infusion.doctor.ui.theme.ColorSuccessGreen

@Composable
fun BatteryIndicator(
    batteryLevel: Int,
    modifier: Modifier = Modifier
) {
    val displayLevel = batteryLevel.coerceIn(0, 100)
    
    val color = when {
        displayLevel == 0 -> ColorCriticalRed
        displayLevel <= 20 -> ColorWarningOrange
        else -> ColorSuccessGreen
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(vertical = 2.dp)
    ) {
        Canvas(
            modifier = Modifier
                .width(24.dp)
                .height(13.dp)
        ) {
            val width = size.width
            val height = size.height
            
            // Draw battery border outline
            val borderStroke = 1.5.dp.toPx()
            val capWidth = 2.dp.toPx()
            
            val bodyWidth = width - capWidth - 2.dp.toPx()
            
            drawRoundRect(
                color = color,
                topLeft = Offset(borderStroke / 2, borderStroke / 2),
                size = Size(bodyWidth - borderStroke, height - borderStroke),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                style = Stroke(width = borderStroke)
            )
            
            // Draw battery level fill
            val fillPadding = 2.dp.toPx()
            val fillWidthMax = bodyWidth - borderStroke - (fillPadding * 2)
            val fillWidth = fillWidthMax * (displayLevel / 100.0)
            
            if (displayLevel > 0) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(borderStroke + fillPadding, borderStroke + fillPadding),
                    size = Size(fillWidth.toFloat(), height - (borderStroke * 2) - (fillPadding * 2)),
                    cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                )
            }
            
            // Draw battery cap
            val capHeight = height * 0.4f
            val capTop = (height - capHeight) / 2
            
            drawRoundRect(
                color = color,
                topLeft = Offset(bodyWidth, capTop),
                size = Size(capWidth, capHeight),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
        }
        
        Spacer(modifier = Modifier.width(4.dp))
        
        Text(
            text = "$displayLevel%",
            style = MaterialTheme.typography.labelMedium,
            color = if (displayLevel <= 20) color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}
