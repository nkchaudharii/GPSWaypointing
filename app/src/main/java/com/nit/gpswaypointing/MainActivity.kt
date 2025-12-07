package com.nit.gpswaypointing

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import com.nit.gpswaypointing.ui.theme.GPSwayPointingTheme

class MainActivity : ComponentActivity() {
    private val azimuth_State = mutableFloatStateOf(0f)
    private lateinit var sen_Manager: SensorManager
    private var rota_Sensor: Sensor? = null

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sen_Manager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        rota_Sensor = sen_Manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        setContent {
            GPSwayPointingTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WaypointDisplay(
                        rotation = azimuth_State.floatValue,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        rota_Sensor?.let {
            sen_Manager.registerListener(sen_Listener, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sen_Manager.unregisterListener(sen_Listener)
    }
}