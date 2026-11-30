package de.still.bedside

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Bundle
import android.text.format.Formatter
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import java.util.Locale
import kotlin.random.Random

class MainActivity : Activity() {
    private var server: StillServer? = null
    private lateinit var status: TextView
    private lateinit var code: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 21, 18)
        window.navigationBarColor = Color.rgb(16, 21, 18)

        val prefs = getSharedPreferences("still", MODE_PRIVATE)
        code = prefs.getString("pair_code", null) ?: (100000 + Random.nextInt(900000)).toString().also {
            prefs.edit().putString("pair_code", it).apply()
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
            setBackgroundColor(Color.rgb(16, 21, 18))
        }
        fun line(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 10, 0, 10)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }

        root.addView(line("STILL", 15f, Color.rgb(182, 200, 174), true))
        root.addView(line("Haupt-Handy verbinden", 25f, Color.WHITE, true))
        root.addView(line("Öffne die angezeigte Adresse auf deinem Galaxy S7. Beide Geräte müssen im selben WLAN sein.", 15f, Color.LTGRAY))
        val address = localAddress()
        root.addView(line(if (address != null) "http://$address:8765" else "WLAN-Verbindung fehlt", 18f, Color.rgb(182, 200, 174), true))
        root.addView(line("KOPPLUNGSCODE", 12f, Color.GRAY, true))
        root.addView(line(code, 42f, Color.WHITE, true))
        status = line("Lokaler Still-Server wird gestartet …", 13f, Color.LTGRAY)
        root.addView(status)
        setContentView(root)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_CALENDAR), 40)
        }
        startServer()
    }

    private fun startServer() {
        try {
            server = StillServer(this, code).also { it.start() }
            status.text = "Bereit · Lokales WLAN · Daten bleiben im Heimnetz"
        } catch (e: Exception) {
            status.text = "Server konnte nicht starten: ${e.message}"
        }
    }

    private fun localAddress(): String? = try {
        val wifi = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
        val ip = wifi.connectionInfo.ipAddress
        if (ip == 0) null else Formatter.formatIpAddress(ip)
    } catch (_: Exception) { null }

    override fun onDestroy() {
        server?.stop()
        super.onDestroy()
    }
}
