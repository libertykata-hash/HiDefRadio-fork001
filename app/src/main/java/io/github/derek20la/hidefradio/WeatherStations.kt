package io.github.derek20la.hidefradio

import android.content.Context
import java.io.BufferedReader
import kotlin.math.abs

/**
 * 96: a NOAA Weather Radio transmitter.
 *
 * The weather band (162.400-162.550 MHz, 25 kHz steps) carries the seven NOAA
 * channels. Several transmitters share a channel, so the app picks the station
 * whose frequency is nearest the one tuned to; the built-in list is small and
 * offline (the full NWR network is thousands of transmitters, but the one the
 * user asked for - WXL93, Worcester MA, on 162.550 - is here). The same entries
 * live in assets/stations/weather.txt in the fm.txt format, so an app update can
 * add stations without a code change.
 */
data class WeatherStation(
    val freqHz: Int,
    val call: String,
    val city: String,
    val state: String,
    val country: String = "US",
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val kw: Double = 1.0,
) {
    /** Same as [freqHz], for callers that say "frequency". */
    val frequencyHz: Int get() = freqHz

    /** "Worcester, MA". */
    val place: String
        get() = listOf(city, state, Stations.countryName(country)).filter { it.isNotBlank() }.joinToString(", ")

    /** "WXL93" -> "WXL93" (weather calls can have digits, so they are kept). */
    val baseCall: String get() = call.substringBefore('-').trim().uppercase()

    /** "1 kW". */
    val power: String get() = Stations.powerText(kw)
}

object WeatherStations {
    const val MIN_HZ = 162_400_000
    const val MAX_HZ = 162_550_000
    const val STEP_HZ = 25_000
    private const val ASSET = "stations/weather.txt"

    /** The built-in stations (used when the asset can't be read). */
    private val builtIn = listOf(
        WeatherStation(
            freqHz = 162_550_000, call = "WXL93", city = "Worcester", state = "MA",
            country = "US", lat = 42.2626, lon = -71.8018, kw = 1.0,
        ),
    )

    // The asset is read once; it is part of the APK and doesn't change while the app runs.
    private val cacheLock = Any()
    private var assetCache: List<WeatherStation>? = null

    /** Every known weather station. */
    val stations: List<WeatherStation> get() = builtIn
    val all: List<WeatherStation> get() = builtIn

    /** Is this frequency in the weather band? */
    fun isWeatherBand(hz: Int): Boolean = hz in MIN_HZ..MAX_HZ

    /**
     * The station on the channel nearest [freqHz]. The built-in list is small, so
     * with one station it is the answer for the whole band; pass [maxOffsetHz]
     * (or use [nearestOnChannel]) to require the tuned frequency to be close.
     */
    fun nearest(freqHz: Int, maxOffsetHz: Int = Int.MAX_VALUE): WeatherStation? {
        if (!isWeatherBand(freqHz)) return null
        return builtIn.minByOrNull { abs(it.freqHz - freqHz) }
            ?.takeIf { abs(it.freqHz - freqHz) <= maxOffsetHz }
    }

    /** Strict: only a station within one 25 kHz channel of [freqHz]. */
    fun nearestOnChannel(freqHz: Int): WeatherStation? = nearest(freqHz, STEP_HZ)

    // Same lookups, but reading the app's weather.txt (so an app update can add a
    // station without a code change). The pure versions above use the built-in list.
    fun nearest(context: Context, freqHz: Int, maxOffsetHz: Int = Int.MAX_VALUE): WeatherStation? {
        if (!isWeatherBand(freqHz)) return null
        return load(context).minByOrNull { abs(it.freqHz - freqHz) }
            ?.takeIf { abs(it.freqHz - freqHz) <= maxOffsetHz }
    }

    fun nearestOnChannel(context: Context, freqHz: Int): WeatherStation? =
        nearest(context, freqHz, STEP_HZ)

    /** The station exactly on [freqHz] in the asset, or null. */
    fun stationAt(context: Context, freqHz: Int): WeatherStation? =
        load(context).firstOrNull { it.freqHz == freqHz }

    /** Exact match first, then the nearest one in the asset. */
    fun find(context: Context, freqHz: Int): WeatherStation? =
        stationAt(context, freqHz) ?: nearest(context, freqHz)

    fun callFor(context: Context, freqHz: Int): String? = find(context, freqHz)?.call
    fun nameFor(context: Context, freqHz: Int): String? =
        find(context, freqHz)?.let { "${it.call} · ${it.place}" }
    fun calls(context: Context): String = load(context).joinToString(" ") { it.call }

    /** The station exactly on [freqHz], or null. */
    fun stationAt(freqHz: Int): WeatherStation? = builtIn.firstOrNull { it.freqHz == freqHz }

    /** Exact match first, then the nearest one within a channel. */
    fun find(freqHz: Int): WeatherStation? = stationAt(freqHz) ?: nearest(freqHz)

    // Aliases, so callers can say what they mean.
    fun nearestStation(freqHz: Int): WeatherStation? = nearest(freqHz)
    fun weatherStation(freqHz: Int): WeatherStation? = nearest(freqHz)
    fun station(freqHz: Int): WeatherStation? = stationAt(freqHz) ?: nearest(freqHz)
    fun nearestCall(freqHz: Int): String? = find(freqHz)?.call
    fun callFor(freqHz: Int): String? = find(freqHz)?.call
    fun nameFor(freqHz: Int): String? = find(freqHz)?.let { "${it.call} · ${it.place}" }
    fun calls(): String = builtIn.joinToString(" ") { it.call }

    /** The same station as the app's FCC [Station] (for the signal-details row). */
    fun toStation(ws: WeatherStation): Station = Station(
        freqHz = ws.freqHz,
        call = ws.call,
        service = "FM",
        fccClass = "A",
        hd = false,
        city = ws.city,
        state = ws.state,
        country = ws.country,
        lat = ws.lat,
        lon = ws.lon,
        kw = ws.kw,
        nightKw = -1.0,
        haatM = 0,
        directional = "",
    )

    fun toStations(): List<Station> = builtIn.map { toStation(it) }

    /** The asset list, or the built-in one if the asset can't be read. Cached after the first read. */
    fun load(context: Context): List<WeatherStation> {
        synchronized(cacheLock) {
            assetCache?.let { return it }
            val fromAsset = try {
                context.assets.open(ASSET).bufferedReader().use { reader -> parse(reader, Int.MAX_VALUE) }
            } catch (e: Exception) {
                emptyList()
            }
            val result = if (fromAsset.isEmpty()) builtIn else fromAsset
            assetCache = result
            return result
        }
    }

    /** Read the group @[wantedKey] (10 kHz units, like fm.txt) out of the weather file. */
    fun parse(reader: BufferedReader, wantedKey: Int): List<WeatherStation> {
        val out = ArrayList<WeatherStation>()
        var inGroup = false
        while (true) {
            val line = reader.readLine() ?: break
            if (line.isEmpty() || line[0] == '#') continue
            if (line[0] == '@') {
                val k = line.substring(1).trim().toIntOrNull() ?: continue
                if (k > wantedKey) break
                inGroup = k == wantedKey
            } else if (inGroup) {
                station(line, wantedKey)?.let { out.add(it) }
            }
        }
        return out
    }

    /** Every station in the file (used by [load]). */
    fun parseAll(reader: BufferedReader): List<WeatherStation> = parse(reader, Int.MAX_VALUE)

    /** One line of the weather file -> a [WeatherStation] (null if damaged). */
    fun station(line: String, key: Int): WeatherStation? {
        val p = line.split('|')
        return try {
            if (p.size < 9) return null
            WeatherStation(
                freqHz = key * 10_000,
                call = p[0].trim().uppercase(),
                city = p[4].trim(),
                state = p[5].trim(),
                country = p[6].trim().ifEmpty { "US" },
                lat = p[7].toDouble(),
                lon = p[8].toDouble(),
                kw = p.getOrNull(9)?.toDoubleOrNull() ?: 1.0,
            )
        } catch (e: Exception) {
            null
        }
    }
}