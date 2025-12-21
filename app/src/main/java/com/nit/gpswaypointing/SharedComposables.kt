package com.nit.gpswaypointing

import android.location.Location
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private val Wayptbgclr = Color(0xFF1E3A5F)
private val Wayptbrclr = Color(0xFF4CAF50)
private val WayptBrWidth = 3.dp
private val WayptTextClr = Color.White
private val NorClr = Color(0xFFFFD700)
private val OthDirClr = Color.White

// Updated unique button colors
private val SelectWaypointBtnColor = Color(0xFF7C4DFF) // Deep Purple
private val SavePositionBtnColor = Color(0xFFFF6F00) // Deep Orange
private val StartTrackingBtnColor = Color(0xFF00BFA5) // Teal Accent
private val StopTrackingBtnColor = Color(0xFFFF1744) // Red Accent
private val ClearBtnColor = Color(0xFFD32F2F) // Red 700

private fun getWaypointColor(index: Int): Color {
    val colors = listOf(
        Color(0xFFFF6B6B),
        Color(0xFF4ECDC4),
        Color(0xFFFFE66D),
        Color(0xFF95E1D3),
        Color(0xFFF38181),
        Color(0xFFAA96DA),
        Color(0xFFFCACA0),
        Color(0xFF6BCB77)
    )
    return colors[index % colors.size]
}

@Composable
fun WaypointDisplay(
    rotation: Float = 0f,
    isTracking: Boolean = false,
    currLoc: Location? = null,
    waypoints: List<Waypoint> = emptyList(),
    selectedWaypoint: Waypoint? = null,
    bearingToWaypoint: Float? = null,
    distanceToWaypoint: Float? = null,
    nearbyWaypoints: List<WaypointDisplayInfo> = emptyList(),
    showPermDeniedDialog: Boolean = false,
    showClearConfirmDialog: Boolean = false,
    onTrackToggle: () -> Unit = {},
    onSaveWaypoint: () -> Unit = {},
    onSelectWaypoint: (Waypoint?) -> Unit = {},
    onClearWaypoints: () -> Unit = {},
    onConfirmClear: () -> Unit = {},
    onDismissPermDialog: () -> Unit = {},
    onDismissClearDialog: () -> Unit = {},
    modifier: Modifier = Modifier,
    label: String = "Waypoint Display"
) {
    var showWaypointList by remember { mutableStateOf(false) }
    // TASK 17: Pinch-to-zoom scale (500m to 2000m)
    var compassScale by remember { mutableFloatStateOf(500f) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Wayptbgclr)
                .statusBarsPadding()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GPS WayPointing",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            // TASK 17: Display current scale
            Text(
                text = "${compassScale.toInt()}m",
                color = Color(0xFF00BCD4),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 8.dp)
            )

            if (waypoints.isNotEmpty()) {
                Text(
                    text = "${waypoints.size}",
                    color = NorClr,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .aspectRatio(1f)
                .background(Wayptbgclr)
                .border(WayptBrWidth, Wayptbrclr)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    // TASK 17: Add pinch-to-zoom gesture
                    .pointerInput(nearbyWaypoints, rotation, compassScale) {
                        detectTransformGestures { _, _, zoom, _ ->
                            compassScale = (compassScale * zoom).coerceIn(500f, 2000f)
                        }
                    }
                    .pointerInput(nearbyWaypoints, rotation, compassScale) {
                        detectTapGestures { offset ->
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val maxRadius = minOf(size.width, size.height) / 2f

                            nearbyWaypoints.forEach { waypointInfo ->
                                // TASK 17: Use dynamic scale instead of fixed 500m
                                if (waypointInfo.distance <= compassScale) {
                                    val radiusFraction = waypointInfo.distance / compassScale
                                    val radius = maxRadius * radiusFraction

                                    val angleRad = Math.toRadians(
                                        (waypointInfo.bearing - rotation).toDouble()
                                    )

                                    val x = centerX + (radius * sin(angleRad)).toFloat()
                                    val y = centerY - (radius * cos(angleRad)).toFloat()

                                    val dx = offset.x - x
                                    val dy = offset.y - y
                                    val distance = sqrt(dx.pow(2) + dy.pow(2))

                                    val isSelected = waypointInfo.waypoint == selectedWaypoint
                                    val tapRadius = if (isSelected) 20f else 16f

                                    if (distance <= tapRadius) {
                                        onSelectWaypoint(waypointInfo.waypoint)
                                        return@detectTapGestures
                                    }
                                }
                            }
                        }
                    }
            ) {
                val centerX = size.width / 2
                val centerY = size.height / 2
                val maxRadius = minOf(size.width, size.height) / 2

                nearbyWaypoints.forEachIndexed { index, waypointInfo ->
                    // TASK 17: Only show waypoints within current scale
                    if (waypointInfo.distance <= compassScale) {
                        val radiusFraction = waypointInfo.distance / compassScale
                        val radius = maxRadius * radiusFraction

                        val angleRad = Math.toRadians((waypointInfo.bearing - rotation).toDouble())

                        val x = centerX + (radius * sin(angleRad)).toFloat()
                        val y = centerY - (radius * cos(angleRad)).toFloat()

                        val isSelected = waypointInfo.waypoint == selectedWaypoint

                        if (isSelected) {
                            drawCircle(
                                color = Color.White,
                                radius = 20f,
                                center = Offset(x, y),
                                style = Stroke(width = 3f)
                            )

                            drawCircle(
                                color = Color.White.copy(alpha = 0.3f),
                                radius = 26f,
                                center = Offset(x, y),
                                style = Stroke(width = 2f)
                            )

                            drawCircle(
                                color = getWaypointColor(index),
                                radius = 16f,
                                center = Offset(x, y)
                            )
                        } else {
                            drawCircle(
                                color = getWaypointColor(index),
                                radius = 12f,
                                center = Offset(x, y)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer(rotationZ = rotation),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "N",
                    color = NorClr,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 24.dp)
                )

                Text(
                    text = "S",
                    color = OthDirClr,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-24).dp)
                )

                Text(
                    text = "E",
                    color = OthDirClr,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-24).dp)
                )

                Text(
                    text = "W",
                    color = OthDirClr,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 24.dp)
                )
            }

            if (selectedWaypoint != null && bearingToWaypoint != null) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .rotate(bearingToWaypoint - rotation)
                ) {
                    Text(
                        text = "📍",
                        fontSize = 40.sp,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                if (selectedWaypoint != null) {
                    Text(
                        text = selectedWaypoint.name,
                        color = NorClr,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    distanceToWaypoint?.let { dist ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (dist < 1000) {
                                "%.0f m".format(dist)
                            } else {
                                "%.2f km".format(dist / 1000)
                            },
                            color = WayptTextClr,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { onSelectWaypoint(null) }) {
                        Text("Clear Selection", color = Color(0xFFFF9800))
                    }
                } else {
                    Text(
                        text = label,
                        textAlign = TextAlign.Center,
                        color = WayptTextClr,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (isTracking) {
                        Spacer(modifier = Modifier.height(12.dp))

                        currLoc?.let { loc ->
                            Text(
                                text = "GPS Location",
                                color = NorClr,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lat: %.6f°".format(loc.latitude),
                                color = WayptTextClr,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Lon: %.6f°".format(loc.longitude),
                                color = WayptTextClr,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Alt: %.1f m".format(loc.altitude),
                                color = WayptTextClr,
                                fontSize = 12.sp
                            )

                            if (waypoints.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Saved: ${waypoints.size} waypoint${if (waypoints.size != 1) "s" else ""}",
                                    color = NorClr,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } ?: run {
                            Text(
                                text = "Acquiring GPS...",
                                color = NorClr,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (waypoints.isNotEmpty()) {
            Button(
                onClick = { showWaypointList = !showWaypointList },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SelectWaypointBtnColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
            ) {
                Text(
                    text = if (showWaypointList) "HIDE WAYPOINTS" else "SELECT WAYPOINT",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (isTracking && currLoc != null) {
            Button(
                onClick = onSaveWaypoint,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SavePositionBtnColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = "📍 SAVE CURRENT POSITION",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = onTrackToggle,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTracking) StopTrackingBtnColor else StartTrackingBtnColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp)
        ) {
            Text(
                text = if (isTracking) "STOP TRACKING" else "START TRACKING",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (isTracking) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "● Tracking active - Updates every 5s",
                color = StartTrackingBtnColor,
                fontSize = 12.sp
            )
        }

        if (waypoints.isNotEmpty() && !isTracking) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = onClearWaypoints,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Clear All Waypoints",
                    color = ClearBtnColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showWaypointList) {
        WaypointListSheet(
            waypoints = waypoints,
            selectedWaypoint = selectedWaypoint,
            onSelectWaypoint = { waypoint ->
                onSelectWaypoint(waypoint)
                showWaypointList = false
            },
            onDismiss = { showWaypointList = false }
        )
    }

    if (showPermDeniedDialog) {
        PermissionDeniedDialog(onDismiss = onDismissPermDialog)
    }

    if (showClearConfirmDialog) {
        ClearConfirmDialog(
            onConfirm = onConfirmClear,
            onDismiss = onDismissClearDialog
        )
    }
}

@Composable
fun WaypointListSheet(
    waypoints: List<Waypoint>,
    selectedWaypoint: Waypoint?,
    onSelectWaypoint: (Waypoint) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable { onDismiss() }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) { },
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Waypoint",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = SelectWaypointBtnColor)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.height(300.dp)
                ) {
                    items(waypoints.reversed()) { waypoint ->
                        WaypointListItem(
                            waypoint = waypoint,
                            isSelected = waypoint == selectedWaypoint,
                            onClick = { onSelectWaypoint(waypoint) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WaypointListItem(
    waypoint: Waypoint,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SelectWaypointBtnColor.copy(alpha = 0.2f) else Color(0xFFF5F5F5)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isSelected) "📍" else "📌",
                fontSize = 24.sp,
                modifier = Modifier.padding(end = 12.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = waypoint.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dateFormat.format(Date(waypoint.time_stamp)),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Alt: %.1f m".format(waypoint.altitude),
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            if (isSelected) {
                Text(
                    text = "✓",
                    fontSize = 20.sp,
                    color = SelectWaypointBtnColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PermissionDeniedDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Location Permission Required",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "This app needs location permission to track your GPS position and save waypoints. " +
                        "Please grant location permission in your device settings to use tracking features."
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = StartTrackingBtnColor)
            }
        }
    )
}

@Composable
fun ClearConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Clear All Waypoints?",
                fontWeight = FontWeight.Bold,
                color = ClearBtnColor
            )
        },
        text = {
            Text(
                text = "This will permanently delete all saved waypoints. This action cannot be undone."
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ClearBtnColor
                )
            ) {
                Text("DELETE ALL", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = SelectWaypointBtnColor)
            }
        }
    )
}