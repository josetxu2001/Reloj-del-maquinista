package com.maquinista.relojflotante

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val overlayPermissionRequestCode = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 72, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Reloj del Maquinista (Flotante)"
            textSize = 22f
        }

        val desc = TextView(this).apply {
            text = "Activa el permiso para mostrar sobre otras aplicaciones y abre o cierra el reloj flotante."
            textSize = 15f
            setPadding(0, 24, 0, 36)
        }

        val btnStart = Button(this).apply {
            text = "Iniciar reloj flotante"
            setOnClickListener {
                if (canDrawOverlays()) {
                    startFloatingService()
                } else {
                    requestOverlayPermission()
                }
            }
        }

        val btnStop = Button(this).apply {
            text = "Detener reloj flotante"
            setOnClickListener {
                stopService(Intent(this@MainActivity, FloatingClockService::class.java))
            }
        }

        root.addView(title)
        root.addView(desc)
        root.addView(btnStart)
        root.addView(btnStop)
        setContentView(root)

        if (canDrawOverlays()) {
            startFloatingService()
        } else {
            requestOverlayPermission()
        }
    }

    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, overlayPermissionRequestCode)
        }
    }

    private fun startFloatingService() {
        val intent = Intent(this, FloatingClockService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == overlayPermissionRequestCode && canDrawOverlays()) {
            startFloatingService()
        }
    }
}
