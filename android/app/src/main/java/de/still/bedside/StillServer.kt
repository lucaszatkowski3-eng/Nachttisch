package de.still.bedside

import android.app.AlarmManager
import android.content.Context
import android.content.SharedPreferences
import android.provider.CalendarContract
import fi.iki.elonen.NanoHTTPD
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class StillServer(private val context: Context, private val pairCode: String) : NanoHTTPD("0.0.0.0", 8765) {
    private val prefs: SharedPreferences = context.getSharedPreferences("still", Context.MODE_PRIVATE)

    override fun serve(session: IHTTPSession): Response {
        return try {
            when {
                session.uri == "/" || session.uri == "/index.html" -> asset("www/index.html", "text/html; charset=utf-8")
                session.uri == "/manifest.webmanifest" -> asset("www/manifest.webmanifest", "application/manifest+json")
                session.uri == "/icon.svg" -> asset("www/icon.svg", "image/svg+xml")
                session.uri == "/sw.js" -> asset("www/sw.js", "application/javascript")
                session.uri == "/api/pair" && session.method == Method.POST -> pair(session)
                session.uri == "/api/status" && session.method == Method.GET -> status(session)
                else -> newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not found")
            }
        } catch (e: Exception) {
            newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "application/json", JSONObject().put("error", e.message ?: "Serverfehler").toString())
        }
    }

    private fun pair(session: IHTTPSession): Response {
        val body = HashMap<String, String>()
        session.parseBody(body)
        val json = JSONObject(body["postData"] ?: "{}")
        if (json.optString("code") != pairCode) return jsonError(Response.Status.UNAUTHORIZED, "Falscher Kopplungscode")
        val token = UUID.randomUUID().toString() + UUID.randomUUID().toString()
        prefs.edit().putString("display_token", token).putBoolean("display_paired", true).apply()
        return newFixedLengthResponse(Response.Status.OK, "application/json", JSONObject().put("token", token).toString())
    }

    private fun status(session: IHTTPSession): Response {
        val token = session.headers["x-still-token"]
        val expected = prefs.getString("display_token", null)
        if (expected.isNullOrBlank() || token != expected) return jsonError(Response.Status.UNAUTHORIZED, "Nicht gekoppelt")
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val next = alarm.nextAlarmClock
        val result = JSONObject()
            .put("paired", true)
            .put("lastUpdated", System.currentTimeMillis())
            .put("nextAlarm", next?.triggerTime ?: JSONObject.NULL)
            .put("nextAlarmLabel", "Nächster Systemwecker")
            .put("calendarPermission", context.checkSelfPermission(android.Manifest.permission.READ_CALENDAR) == android.content.pm.PackageManager.PERMISSION_GRANTED)
            .put("events", calendarEvents())
        return newFixedLengthResponse(Response.Status.OK, "application/json", result.toString())
    }

    private fun calendarEvents(): JSONArray {
        val events = JSONArray()
        if (context.checkSelfPermission(android.Manifest.permission.READ_CALENDAR) != android.content.pm.PackageManager.PERMISSION_GRANTED) return events
        val now = System.currentTimeMillis()
        val end = now + 24L * 60L * 60L * 1000L
        val projection = arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART, CalendarContract.Events.EVENT_LOCATION)
        val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ? AND ${CalendarContract.Events.DELETED}=0"
        context.contentResolver.query(CalendarContract.Events.CONTENT_URI, projection, selection, arrayOf(now.toString(), end.toString()), CalendarContract.Events.DTSTART + " ASC")?.use { cursor ->
            val titleCol = cursor.getColumnIndex(CalendarContract.Events.TITLE)
            val startCol = cursor.getColumnIndex(CalendarContract.Events.DTSTART)
            val locationCol = cursor.getColumnIndex(CalendarContract.Events.EVENT_LOCATION)
            while (cursor.moveToNext() && events.length() < 12) {
                events.put(JSONObject()
                    .put("title", if (titleCol >= 0) cursor.getString(titleCol) ?: "Termin" else "Termin")
                    .put("start", if (startCol >= 0) cursor.getLong(startCol) else 0L)
                    .put("location", if (locationCol >= 0) cursor.getString(locationCol) ?: "" else ""))
            }
        }
        return events
    }

    private fun asset(path: String, mime: String): Response {
        val stream = context.assets.open(path)
        val bytes = stream.readBytes()
        stream.close()
        return newFixedLengthResponse(Response.Status.OK, mime, bytes.inputStream(), bytes.size.toLong())
    }

    private fun jsonError(status: Response.IStatus, message: String) =
        newFixedLengthResponse(status, "application/json", JSONObject().put("error", message).toString())
}
