package com.jdt.infusion.doctor.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.ui.theme.ColorOfflineGray

@Composable
fun SignalIndicator(
    signalStrength: Int, // 0 to 4
    modifier: Modifier = Modifier
) {
    val strength = signalStrength.coerceIn(0, 4)
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(vertical = 2.dp)
    ) {
        Canvas(
            modifier = Modifier
                .width(18.dp)
                .height(13.dp)
        ) {
            val totalWidth = size.width
            val totalHeight = size.height
            val barCount = 4
            val spacing = 2.dp.toPx()
            
            val barWidth = (totalWidth - (spacing * (barCount - 1))) / barCount
            
            for (i in 0 until barCount) {
                val isBarActive = i < strength
                val color = if (isBarActive) activeColor else inactiveColor
                
                // Height increases for each bar
                val currentBarHeight = totalHeight * ((i + 1) / barCount.toFloat())
                
                val x = i * (barWidth + spacing)
                val y = totalHeight - currentBarHeight
                
                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, currentBarHeight)
                )
            }
        }
    }
}
