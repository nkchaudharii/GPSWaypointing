package com.nit.gpswaypointing

import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Constants for styling - GPS/Map themed colors
private val Wayptbgclr = Color(0xFF1E3A5F)
private val Wayptbrclr = Color(0xFF4CAF50)
private val WayptBrWidth = 3.dp
private val WayptTextClr = Color.White
private val NorClr = Color(0xFFFFD700)
private val OthDirClr = Color.White

@Composable
fun WaypointDisplay(
    rotation: Float = 0f,
    isTracking: Boolean = false,
    currLoc: Location? = null,
    waypoints: List<Waypoint> = emptyList(),
    showPermDeniedDialog: Boolean = false,
    showClearConfirmDialog: Boolean = false,  // NEW
    onTrackToggle: () -> Unit = {},
    onSaveWaypoint: () -> Unit = {},
    onClearWaypoints: () -> Unit = {},  // NEW
    onConfirmClear: () -> Unit = {},  // NEW
    onDismissPermDialog: () -> Unit = {},
    onDismissClearDialog: () -> Unit = {},  // NEW
    label: String = "Waypoint Display",
    modifier: Modifier = Modifier
) {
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
                fontWeight = FontWeight.Bold
            )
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

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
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

        Spacer(modifier = Modifier.height(24.dp))

        if (isTracking && currLoc != null) {
            Button(
                onClick = onSaveWaypoint,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800)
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
                containerColor = if (isTracking) Color(0xFFE53935) else Wayptbrclr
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
                color = Color(0xFF4CAF50),
                fontSize = 12.sp
            )
        }

        // NEW: Clear Waypoints Button
        if (waypoints.isNotEmpty() && !isTracking) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = onClearWaypoints,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Clear All Waypoints",
                    color = Color(0xFFE53935),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Permission Denied Dialog
    if (showPermDeniedDialog) {
        PermissionDeniedDialog(onDismiss = onDismissPermDialog)
    }

    // NEW: Clear Confirmation Dialog
    if (showClearConfirmDialog) {
        ClearConfirmDialog(
            onConfirm = onConfirmClear,
            onDismiss = onDismissClearDialog
        )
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
                Text("OK", color = Wayptbrclr)
            }
        }
    )
}

// NEW: Clear Confirmation Dialog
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
                color = Color(0xFFE53935)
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
                    contentColor = Color(0xFFE53935)
                )
            ) {
                Text("DELETE ALL", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = Wayptbrclr)
            }
        }
    )
}