package com.cao.dap

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class Weather(val code: Int, val tempC: Double, val isDay: Boolean) {
    /** Mã thời tiết WMO của Open-Meteo, gom lại thành vài loại. */
    val kind: SkyKind
        get() = when (code) {
            0 -> SkyKind.CLEAR
            1, 2 -> SkyKind.PARTLY
            45, 48 -> SkyKind.FOG
            in 51..67, in 80..82 -> SkyKind.RAIN
            in 95..99 -> SkyKind.STORM
            else -> SkyKind.CLOUDY
        }

    val label: String
        get() = when (kind) {
            SkyKind.CLEAR -> "Trời quang"
            SkyKind.PARTLY -> "Ít mây"
            SkyKind.CLOUDY -> "Nhiều mây"
            SkyKind.FOG -> "Sương mù"
            SkyKind.RAIN -> "Có mưa"
            SkyKind.STORM -> "Có dông"
        }
}

/** Thời tiết hiện tại từ Open-Meteo (miễn phí, không cần key), có cache. */
object WeatherRepo {
    private const val FRESH_MS = 20 * 60 * 1000L
    private const val VALID_MS = 3 * 60 * 60 * 1000L
    private const val DEFAULT_LAT = 10.82   // TP.HCM, dùng khi máy không có vị trí
    private const val DEFAULT_LON = 106.63

    fun cached(context: Context): Weather? {
        val p = prefs(context)
        val t = p.getLong("time", 0L)
        if (t == 0L || System.currentTimeMillis() - t > VALID_MS) return null
        return Weather(p.getInt("code", 0), p.getFloat("temp", 0f).toDouble(), p.getBoolean("day", true))
    }

    suspend fun refresh(context: Context): Weather? = withContext(Dispatchers.IO) {
        val p = prefs(context)
        if (System.currentTimeMillis() - p.getLong("time", 0L) < FRESH_MS) return@withContext cached(context)
        try {
            val (lat, lon) = location(context)
            val url = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.3f&longitude=%.3f&current=temperature_2m,weather_code,is_day&timezone=auto",
                lat, lon,
            )
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val cur = JSONObject(body).getJSONObject("current")
            val w = Weather(
                code = cur.getInt("weather_code"),
                tempC = cur.getDouble("temperature_2m"),
                isDay = cur.optInt("is_day", 1) == 1,
            )
            p.edit()
                .putInt("code", w.code)
                .putFloat("temp", w.tempC.toFloat())
                .putBoolean("day", w.isDay)
                .putLong("time", System.currentTimeMillis())
                .apply()
            w
        } catch (e: Exception) {
            cached(context)
        }
    }

    private fun location(context: Context): Pair<Double, Double> {
        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (ok) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                for (provider in listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)) {
                    lm.getLastKnownLocation(provider)?.let { return it.latitude to it.longitude }
                }
            } catch (e: SecurityException) {
            } catch (e: Exception) {
            }
        }
        return DEFAULT_LAT to DEFAULT_LON
    }

    private fun prefs(context: Context) = context.getSharedPreferences("weather", Context.MODE_PRIVATE)
}
