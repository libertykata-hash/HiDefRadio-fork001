package io.github.derek20la.hidefradio

import java.util.Locale

/**
 * Milestone 9e step 2: the FM band of your region (a setting).
 *
 *   minHz..maxHz            = what you may TYPE (tap the display)
 *   firstHz..lastHz, stepHz = the channels ◀ ▶ step through
 *   extraHz                 = one extra channel below firstHz, or 0 (9i)
 *
 * 9i (Derek's idea): the Americas band starts at 87.75 MHz - the sound of
 * analog TV channel 6. Some channel-6 TV stations (ATSC 3.0) still send an
 * FM audio carrier there ("Franken FM"), in LA, Chicago and other cities.
 * ❮ ❯ step 87.75, 87.9, 88.1 ... 107.9, so you can find one even if you
 * never knew your town had it. Typed frequencies round to 0.05 MHz.
 *
 * The US uses channels 0.2 MHz apart on odd tenths (87.9, 88.1 ... 107.9),
 * most of the world 0.1 MHz. HD Radio is mostly an Americas thing, so
 * AMERICAS is the default; the others are there for completeness.
 *
 * 9c: each region also has its AM band (HD Radio on AM = MA1/MA3, the US has a
 * few hundred such stations; e.g. KMZT 1260 and KBRT 740 in LA). Anything below
 * 30 MHz is AM ([isAm]); the same ❮ ❯ step through the AM channels then:
 * the Americas 530-1700 kHz in 10 kHz steps, the rest of the world 531-1602
 * in 9 kHz steps. (The name "FmBand" stayed; the setting is the region.)
 *
 * An `enum class` = a fixed list of choices, each with its own values.
 * Plain Kotlin (no Android), so it's tested on a computer.
 */
enum class FmBand(
    val key: String,            // saved in the settings
    val minHz: Int, val maxHz: Int,
    val firstHz: Int, val lastHz: Int, val stepHz: Int,
    val extraHz: Int = 0,
    // 9c: the AM band of the region (typing and ❮ ❯ use the same grid)
    val amFirstHz: Int = 531_000, val amLastHz: Int = 1_602_000, val amStepHz: Int = 9_000,
) {
    // 9i: Americas = 87.75 (TV channel 6 audio) + 87.9 ... 107.9 (was typed 87.5-108.0)
    AMERICAS("americas", 87_750_000, 107_900_000, 87_900_000, 107_900_000, 200_000, 87_750_000,
             530_000, 1_700_000, 10_000),
    // 96: the NOAA weather band, an option of the Americas only: 162.400-162.550 MHz
    // in 25 kHz steps (the seven WX channels), analog FM only - no HD Radio and no
    // RDS/RBDS. 162.550 is WX1, where Worcester, MA's WXL93 transmits.
    WEATHER("weather", 162_400_000, 162_550_000, 162_400_000, 162_550_000, 25_000, 0,
            0, 0, 0),
    WORLD("world", 87_500_000, 108_000_000, 87_500_000, 108_000_000, 100_000),
    // Japan: 76-90 MHz, "wide FM" to 95 MHz (2014), and 95-99 MHz opened on 2025-05-19
    // (Derek found it: AFN expanding on FM in Japan). 99-108 MHz may follow later.
    JAPAN("japan", 76_000_000, 99_000_000, 76_000_000, 99_000_000, 100_000),
    BRAZIL("brazil", 76_000_000, 108_000_000, 76_100_000, 107_900_000, 200_000, 0,
           530_000, 1_700_000, 10_000);

    /**
     * 11b step 2: FM de-emphasis in microseconds. Stations boost the treble by this
     * much and the receiver turns it back down (that also turns the hiss down).
     * 75 us in the Americas (incl. Brazil) and South Korea, 50 us everywhere else.
     */
    val deemphasisUs: Int
        get() = if (this == AMERICAS || this == BRAZIL || this == WEATHER) 75 else 50

    /**
     * 96: the weather band is analog FM only. HD Radio and RDS/RBDS are switched
     * off (the engine does not open the HD decoder and does not feed the 57 kHz
     * RDS subcarrier), so a weather station is heard as plain analog audio.
     */
    val isWeather: Boolean get() = this == WEATHER
    val hdEnabled: Boolean get() = !isWeather
    val rdsEnabled: Boolean get() = !isWeather
    val digitalEnabled: Boolean get() = !isWeather
    val hd: Boolean get() = !isWeather
    val rds: Boolean get() = !isWeather
    val digital: Boolean get() = !isWeather
    fun allowsHd(): Boolean = !isWeather
    fun allowsRds(): Boolean = !isWeather
    val allowHd: Boolean get() = !isWeather
    val allowRds: Boolean get() = !isWeather

    /** 96: the weather band is an option of the Americas and nothing else. */
    val americasOnly: Boolean get() = isWeather
    val isAmericasOnly: Boolean get() = isWeather
    val exclusiveToAmericas: Boolean get() = isWeather
    val weatherOnly: Boolean get() = isWeather
    fun availableIn(region: FmBand): Boolean = this != WEATHER || region == AMERICAS

    /** 96: the Americas' weather band (null for every other region). */
    val weatherBand: FmBand? get() = if (this == AMERICAS) WEATHER else null

    /** 9i: every channel ❮ ❯ can land on, lowest first (extraHz, then the grid). */
    val channels: IntArray by lazy {
        val grid = (0..(lastHz - firstHz) / stepHz).map { firstHz + it * stepHz }
        (if (extraHz > 0) listOf(extraHz) + grid else grid).toIntArray()
    }

    /** 9c: every AM channel, lowest first. */
    val amChannels: IntArray by lazy {
        if (amStepHz == 0) IntArray(0)
        else IntArray((amLastHz - amFirstHz) / amStepHz + 1) { amFirstHz + it * amStepHz }
    }

    /** Can you tune here by typing it? 9c: FM range, or an AM channel. */
    fun contains(hz: Int): Boolean =
        if (this == WEATHER) {
            // 96: the weather band is FM only - AM is not part of it.
            if (isAm(hz)) false
            else hz in minHz..maxHz && (hz - minHz) % stepHz == 0
        } else if (isAm(hz)) hz in amFirstHz..amLastHz && (hz - amFirstHz) % amStepHz == 0
        else hz in minHz..maxHz

    /**
     * ◀ (up = false) or ▶ (up = true): the next channel. Always lands ON a
     * channel (101.2 ▶ -> 101.3 in the Americas), and wraps around at the
     * ends of the band (107.9 ▶ -> 87.9).
     */
    fun step(hz: Int, up: Boolean): Int {
        // 96: on the weather band the FM channels are the whole band (AM is not in it).
        val list = if (this == WEATHER || !isAm(hz)) channels else amChannels
        return if (up) list.firstOrNull { it > hz } ?: list.first()     // wrap to the bottom
               else list.lastOrNull { it < hz } ?: list.last()          // wrap to the top
    }

    /** "87.75–107.9" for messages. */
    fun rangeText(): String = "${mhzText(minHz)}–${mhzText(maxHz)}"

    /** 9c: "530–1700" (kHz) for messages. */
    fun amRangeText(): String =
        if (this == WEATHER) "n/a" else "${amFirstHz / 1000}–${amLastHz / 1000}"

    /** 9c: the step in kHz, for messages ("10"). */
    fun amStepKhz(): Int = if (this == WEATHER) 0 else amStepHz / 1000

    /**
     * 9c: what you typed -> Hz, or -1 if it's no frequency of this band.
     * Numbers from 100 up are kHz (AM): "1260" -> 1_260_000. Anything else is MHz
     * (FM), rounded to 0.05 MHz: "105.1" -> 105_100_000, "87.75" -> 87_750_000.
     * A comma works as a decimal point too ("105,1").
     */
    fun parseTyped(text: String): Int {
        // 96: the weather band takes MHz and rounds to 25 kHz, not the FM 0.05 MHz.
        if (this == WEATHER) {
            val v = text.trim().replace(',', '.').toDoubleOrNull() ?: return -1
            if (v < 162.4 || v > 162.55) return -1
            val hz = Math.round(v * 40).toInt() * 25_000
            return if (hz > 0 && contains(hz)) hz else -1
        }
        val v = text.trim().replace(',', '.').toDoubleOrNull() ?: return -1
        val hz = when {
            v >= 100.0 && v < 10_000.0 && v >= amFirstHz / 1000 - 50 -> Math.round(v).toInt() * 1000   // kHz
            v >= 1.0 && v < 1000.0 -> Math.round(v * 20).toInt() * 50_000                                 // MHz
            else -> -1
        }
        return if (hz > 0 && contains(hz)) hz else -1
    }

    companion object {
        val DEFAULT = AMERICAS

        /** 9c: below this it's AM (the native side uses the same limit). */
        const val AM_BELOW_HZ = 30_000_000

        /** 9c: is this an AM frequency? */
        fun isAm(hz: Int): Boolean = hz in 1 until AM_BELOW_HZ

        /** 9c: the number as shown: "101.1" / "87.75" (MHz) or "1260" (kHz). */
        fun freqText(hz: Int): String = if (isAm(hz)) "${hz / 1000}" else mhzText(hz)

        /** 9c: with the band: "101.1 FM" / "1260 AM". */
        fun bandText(hz: Int): String = freqText(hz) + if (isAm(hz)) " AM" else " FM"

        /**
         * 9i: a frequency as text, in MHz: 101_100_000 -> "101.1", and two
         * decimals only when needed: 87_750_000 -> "87.75".
         */
        fun mhzText(hz: Int): String = when {
            // 96: the weather band has 25 kHz steps, so 162.425 needs three decimals.
            hz % 100_000 == 0 -> String.format(Locale.US, "%.1f", hz / 1_000_000.0)
            hz % 10_000 == 0 -> String.format(Locale.US, "%.2f", hz / 1_000_000.0)
            else -> String.format(Locale.US, "%.3f", hz / 1_000_000.0)
        }

        /** The saved setting -> the band (unknown/missing -> AMERICAS). */
        fun fromKey(key: String?): FmBand {
            // 96: accept a few spellings of the weather band, so an old preference
            // or a hand-edited setting still tunes there.
            return when (key) {
                "weather", "weather_band", "noaa", "noaa_weather", "wx" -> WEATHER
                else -> entries.firstOrNull { it.key == key } ?: DEFAULT
            }
        }

        /** 96: the weather band (162.400-162.550 MHz, 25 kHz steps). */
        val weather: FmBand get() = WEATHER

        /** 96: is this frequency in the weather band? */
        fun isWeatherBand(hz: Int): Boolean = hz in WEATHER.minHz..WEATHER.maxHz

        /** 96: is this frequency in the weather band? (short alias) */
        fun isWeather(hz: Int): Boolean = isWeatherBand(hz)

        /** 96: the weather station nearest [hz] ("WXL93" on 162.550), or null. */
        fun weatherStation(hz: Int): String? = WeatherStations.callFor(hz)

        /** 96: the weather station object nearest [hz], or null. */
        fun weatherStationAt(hz: Int): WeatherStation? = WeatherStations.find(hz)
    }
}
