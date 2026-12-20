package com.example.data

import android.app.AlarmManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import com.example.model.DeviceStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeviceStatusController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private var torchCameraId: String? = null
    private var torchOn = false

    init {
        torchCameraId = findFlashCameraId()
    }

    fun snapshot(currentBrightness: Float): DeviceStatus {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 100) ?: 100
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val pct = if (scale > 0) (level * 100 / scale).coerceIn(0, 100) else 100

        val isWifi = isWifiConnected()
        val isAirplane = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)

        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        val musicVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15

        val nextAlarm = runCatching {
            val info = alarmManager?.nextAlarmClock
            if (info != null) {
                SimpleDateFormat("EEE HH:mm", Locale.getDefault()).format(Date(info.triggerTime))
            } else {
                null
            }
        }.getOrNull()

        return DeviceStatus(
            batteryPercent = pct,
            isCharging = isCharging,
            isWifiEnabled = isWifi,
            isBluetoothOn = false,
            isAirplaneOn = isAirplane,
            ringerMode = ringerMode,
            nextAlarmText = nextAlarm,
            isTorchOn = torchOn,
            torchAvailable = torchCameraId != null,
            musicVolume = musicVol,
            maxMusicVolume = maxVol.coerceAtLeast(1),
            screenBrightness = currentBrightness,
            isDefaultLauncher = isDefaultHomeApp(),
        )
    }

    fun toggleFlashlight(): Boolean {
        val id = torchCameraId ?: return false
        return runCatching {
            val next = !torchOn
            cameraManager?.setTorchMode(id, next)
            torchOn = next
            true
        }.getOrDefault(false)
    }

    fun setMusicVolume(volume: Int) {
        runCatching {
            val max = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: return
            audioManager.setStreamVolume(
                AudioManager.STREAM_MUSIC,
                volume.coerceIn(0, max),
                0,
            )
        }
    }

    fun openDefaultHomePicker() {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = context.getSystemService(RoleManager::class.java)
                if (roleManager != null &&
                    roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                    !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                ) {
                    val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    return
                }
            }
            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openSystemAction(action: String) {
        runCatching {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    fun isDefaultHomeApp(): Boolean {
        return runCatching {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val resolveInfo = context.packageManager.resolveActivity(homeIntent, 0)
            resolveInfo?.activityInfo?.packageName == context.packageName
        }.getOrDefault(false)
    }

    private fun isWifiConnected(): Boolean {
        val cm = connectivityManager ?: return false
        return runCatching {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        }.getOrDefault(false)
    }

    private fun findFlashCameraId(): String? {
        val cm = cameraManager ?: return null
        return runCatching {
            cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
        }.getOrNull()
    }
}
