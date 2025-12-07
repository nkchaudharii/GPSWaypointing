package com.nit.gpswaypointing

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Constants for styling - GPS/Map themed colors
private val Wayptbgclr = Color(0xFF1E3A5F)
private val Wayptbrclr = Color(0xFF4CAF50)
private val WayptBrWidth = 2.dp
private val WayptTextClr = Color.White
private val NorClr = Color(0xFFFFD700)
private val OthDirClr = Color.White

@Composable
fun WaypointDisplay(
    rotation: Float = 0f,
    label: String = "Waypoint Display",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(Wayptbgclr)
            .border(WayptBrWidth, Wayptbrclr),
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer(rotationZ = rotation),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "N",
                color = NorClr,
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 16.dp)
            )

            Text(
                text = "S",
                color = OthDirClr,
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-16).dp)
            )

            Text(
                text = "E",
                color = OthDirClr,
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-16).dp)
            )

            Text(
                text = "W",
                color = OthDirClr,
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = 16.dp)
            )
        }

        Text(
            text = label,
            textAlign = TextAlign.Center,
            color = WayptTextClr
        )
    }
}