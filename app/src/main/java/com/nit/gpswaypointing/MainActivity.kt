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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.nit.gpswaypointing.ui.theme.GPSwayPointingTheme

class MainActivity : ComponentActivity() {
    private val azimuth_State = mutableFloatStateOf(0f)
    private val isTrack_State = mutableStateOf(false)
    private val currLocState = mutableStateOf<Location?>(null)

    private lateinit var sen_Manager: SensorManager
    private var rota_Sensor: Sensor? = null
    private lateinit var loc_Manager: LocationManager

    private val loc_PermReq = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                // Permission granted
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

    private val loc_Listener = LocationListener { location ->
        currLocState.value = location
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sen_Manager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rota_Sensor = sen_Manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        loc_Manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        setContent {
            GPSwayPointingTheme {
                WaypointDisplay(
                    rotation = azimuth_State.floatValue,
                    isTracking = isTrack_State.value,
                    currLoc = currLocState.value,
                    onTrackToggle = { toggleTrack() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        reqLoc_Perms()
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
        }
    }

    private fun stopTrack() {
        loc_Manager.removeUpdates(loc_Listener)
        isTrack_State.value = false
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
}