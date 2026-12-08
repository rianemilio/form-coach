package dev.formcoach.app.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

/**
 * Raw camera frames come in sensor orientation. CameraX's own rotation
 * follows the device sensor, which disagrees with the screen when the
 * user has auto-rotate off; computing it from the display keeps the
 * landmarks aligned with the preview in every orientation.
 */
fun frameRotationDegrees(context: Context, frontFacing: Boolean, displayRotationDegrees: Int): Int {
    val sensor = sensorOrientation(context, frontFacing)
    return if (frontFacing) {
        (sensor + displayRotationDegrees) % 360
    } else {
        (sensor - displayRotationDegrees + 360) % 360
    }
}

private fun sensorOrientation(context: Context, frontFacing: Boolean): Int {
    val manager = context.getSystemService(CameraManager::class.java)
    val wanted = if (frontFacing) CameraCharacteristics.LENS_FACING_FRONT else CameraCharacteristics.LENS_FACING_BACK
    val id = manager.cameraIdList.first {
        manager.getCameraCharacteristics(it).get(CameraCharacteristics.LENS_FACING) == wanted
    }
    return manager.getCameraCharacteristics(id).get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
}
