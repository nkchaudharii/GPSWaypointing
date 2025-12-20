package com.nit.gpswaypointing

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.nit.gpswaypointing.ui.theme.GPSwayPointingTheme
import java.io.File
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class Waypoint(
    val lati: Double,
    val longi: Double,
    val altitude: Double,
    val time_stamp: Long,
    val name: String
)

data class WaypointDisplayInfo(
    val waypoint: Waypoint,
    val distance: Float,
    val bearing: Float
)

class MainActivity : ComponentActivity() {
    private val azimuth_State = mutableFloatStateOf(0f)
    private val isTrack_State = mutableStateOf(false)
    private val currLocState = mutableStateOf<Location?>(null)
    private val waypoints_State = mutableStateListOf<Waypoint>()
    private val selectedWaypoint_State = mutableStateOf<Waypoint?>(null)
    private val showPermDenied_Dialog = mutableStateOf(false)
    private val showClearConfirm_Dialog = mutableStateOf(false)

    private lateinit var sen_Manager: SensorManager
    private var rota_Sensor: Sensor? = null
    private lateinit var loc_Manager: LocationManager
    private lateinit var waypointsFile: File

    private val loc_PermReq = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                showPermDenied_Dialog.value = false
            }
            else -> {
                showPermDenied_Dialog.value = true
            }
        }
    }

    private val sen_Listener = object : SensorEventListener {
        private val rota_Matrix = FloatArray(9)
        private val ori = FloatArray(3)

        override fun onSensorChanged(event: SensorEvent?) {
            event?.let {
                SensorManager.getRotationMatrixFromVector(rota_Matrix, it.values)
                SensorManager.getOrientation(rota_Matrix, ori)
                azimuth_State.floatValue = Math.toDegrees(ori[0].toDouble()).toFloat()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    // TASK 18: Updated location listener to check auto-select
    private val loc_Listener = LocationListener { location ->
        currLocState.value = location
        checkAutoSelectPreviousWaypoint()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sen_Manager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rota_Sensor = sen_Manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        loc_Manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        waypointsFile = File(filesDir, "waypoints.txt")
        loadWaypoints()

        setContent {
            GPSwayPointingTheme {
                WaypointDisplay(
                    rotation = azimuth_State.floatValue,
                    isTracking = isTrack_State.value,
                    currLoc = currLocState.value,
                    waypoints = waypoints_State,
                    selectedWaypoint = selectedWaypoint_State.value,
                    bearingToWaypoint = calcBearToWaypoint(),
                    distanceToWaypoint = calcDistToWaypoint(),
                    nearbyWaypoints = getNearbyWaypoints(),
                    showPermDeniedDialog = showPermDenied_Dialog.value,
                    showClearConfirmDialog = showClearConfirm_Dialog.value,
                    onTrackToggle = { toggleTrack() },
                    onSaveWaypoint = { saveWaypoint() },
                    onSelectWaypoint = { waypoint -> selectedWaypoint_State.value = waypoint },
                    onClearWaypoints = { showClearConfirm_Dialog.value = true },
                    onConfirmClear = { clearAllWaypoints() },
                    onDismissPermDialog = { showPermDenied_Dialog.value = false },
                    onDismissClearDialog = { showClearConfirm_Dialog.value = false },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        reqLoc_Perms()
    }

    // TASK 18: New function to auto-select previous waypoint within 10m
    private fun checkAutoSelectPreviousWaypoint() {
        val currLoc = currLocState.value ?: return
        val selectedWp = selectedWaypoint_State.value ?: return

        // Calculate distance to currently selected waypoint
        val results = FloatArray(1)
        Location.distanceBetween(
            currLoc.latitude,
            currLoc.longitude,
            selectedWp.lati,
            selectedWp.longi,
            results
        )
        val distanceToSelected = results[0]

        // If within 10 meters of current waypoint, select the previous one
        if (distanceToSelected <= 10f) {
            val currentIndex = waypoints_State.indexOf(selectedWp)
            if (currentIndex > 0) {
                // Select the previous waypoint in the list
                selectedWaypoint_State.value = waypoints_State[currentIndex - 1]
            } else {
                // If at first waypoint, deselect
                selectedWaypoint_State.value = null
            }
        }
    }

    private fun calcBearToWaypoint(): Float? {
        val currLoc = currLocState.value ?: return null
        val selectedWp = selectedWaypoint_State.value ?: return null

        val lat1 = Math.toRadians(currLoc.latitude)
        val lat2 = Math.toRadians(selectedWp.lati)
        val lon1 = Math.toRadians(currLoc.longitude)
        val lon2 = Math.toRadians(selectedWp.longi)

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)

        var bearing = Math.toDegrees(atan2(y, x))
        bearing = (bearing + 360) % 360

        return bearing.toFloat()
    }

    private fun calcDistToWaypoint(): Float? {
        val currLoc = currLocState.value ?: return null
        val selectedWp = selectedWaypoint_State.value ?: return null

        val results = FloatArray(1)
        Location.distanceBetween(
            currLoc.latitude,
            currLoc.longitude,
            selectedWp.lati,
            selectedWp.longi,
            results
        )
        return results[0]
    }

    private fun getNearbyWaypoints(): List<WaypointDisplayInfo> {
        val currLoc = currLocState.value ?: return emptyList()

        return waypoints_State.mapNotNull { waypoint ->
            val results = FloatArray(1)
            Location.distanceBetween(
                currLoc.latitude,
                currLoc.longitude,
                waypoint.lati,
                waypoint.longi,
                results
            )
            val distance = results[0]

            if (distance <= 500f) {
                val lat1 = Math.toRadians(currLoc.latitude)
                val lat2 = Math.toRadians(waypoint.lati)
                val lon1 = Math.toRadians(currLoc.longitude)
                val lon2 = Math.toRadians(waypoint.longi)

                val dLon = lon2 - lon1
                val y = sin(dLon) * cos(lat2)
                val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)

                var bearing = Math.toDegrees(atan2(y, x))
                bearing = (bearing + 360) % 360

                WaypointDisplayInfo(waypoint, distance, bearing.toFloat())
            } else {
                null
            }
        }
    }

    private fun loadWaypoints() {
        try {
            if (waypointsFile.exists()) {
                waypointsFile.readLines().forEach { line ->
                    if (line.isNotBlank()) {
                        val parts = line.split("|")
                        if (parts.size == 5) {
                            val waypoint = Waypoint(
                                lati = parts[0].toDouble(),
                                longi = parts[1].toDouble(),
                                altitude = parts[2].toDouble(),
                                time_stamp = parts[3].toLong(),
                                name = parts[4]
                            )
                            waypoints_State.add(waypoint)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveWaypointsToFile() {
        try {
            waypointsFile.writeText(
                waypoints_State.joinToString("\n") { waypoint ->
                    "${waypoint.lati}|${waypoint.longi}|${waypoint.altitude}|${waypoint.time_stamp}|${waypoint.name}"
                }
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun clearAllWaypoints() {
        waypoints_State.clear()
        selectedWaypoint_State.value = null
        saveWaypointsToFile()
        showClearConfirm_Dialog.value = false
    }

    private fun reqLoc_Perms() {
        loc_PermReq.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun toggleTrack() {
        if (isTrack_State.value) {
            stopTrack()
        } else {
            startTrack()
        }
    }

    private fun startTrack() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            loc_Manager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                5000L,
                0f,
                loc_Listener
            )
            isTrack_State.value = true
        } else {
            showPermDenied_Dialog.value = true
        }
    }

    private fun stopTrack() {
        loc_Manager.removeUpdates(loc_Listener)
        isTrack_State.value = false
    }

    private fun saveWaypoint() {
        currLocState.value?.let { location ->
            val waypoint = Waypoint(
                lati = location.latitude,
                longi = location.longitude,
                altitude = location.altitude,
                time_stamp = System.currentTimeMillis(),
                name = "Waypoint ${waypoints_State.size + 1}"
            )
            waypoints_State.add(waypoint)
            saveWaypointsToFile()
        }
    }

    override fun onResume() {
        super.onResume()
        rota_Sensor?.let { sensor ->
            sen_Manager.registerListener(sen_Listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sen_Manager.unregisterListener(sen_Listener)
        if (isTrack_State.value) {
            stopTrack()
        }
    }

    override fun onStop() {
        super.onStop()
        saveWaypointsToFile()
    }
}