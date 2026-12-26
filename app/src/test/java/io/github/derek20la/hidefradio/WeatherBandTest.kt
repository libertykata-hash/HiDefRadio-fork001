package io.github.derek20la.hidefradio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedReader
import java.io.StringReader

class WeatherBandTest {
    @Test
    fun weatherBandValues() {
        val w = FmBand.WEATHER
        assertEquals(162_400_000, w.minHz)
        assertEquals(162_550_000, w.maxHz)
        assertEquals(25_000, w.stepHz)
        assertEquals(7, w.channels.size)
        assertEquals(162_400_000, w.channels[0])
        assertEquals(162_550_000, w.channels.last())
        assertFalse(w.hdEnabled)
        assertFalse(w.rdsEnabled)
        assertFalse(w.digitalEnabled)
        assertFalse(w.allowsHd())
        assertFalse(w.allowsRds())
        assertTrue(w.isWeather)
        assertTrue(w.americasOnly)
        assertTrue(w.exclusiveToAmericas)
        assertTrue(w.availableIn(FmBand.AMERICAS))
        assertFalse(FmBand.WEATHER.availableIn(FmBand.WORLD))
        assertEquals(FmBand.WEATHER, FmBand.fromKey("weather"))
        assertEquals(FmBand.WEATHER, FmBand.fromKey("noaa_weather"))
    }

    @Test
    fun weatherTuning() {
        val w = FmBand.WEATHER
        assertEquals(162_550_000, w.parseTyped("162.55"))
        assertEquals(162_525_000, w.parseTyped("162.525"))
        assertEquals(162_400_000, w.parseTyped("162,4"))
        assertEquals(162_425_000, w.parseTyped("162.425"))
        assertEquals(162_550_000, w.step(162_525_000, true))
        assertEquals(162_400_000, w.step(162_550_000, true))
        assertEquals(162_550_000, w.step(162_400_000, false))
        assertTrue(w.contains(162_550_000))
        assertFalse(w.contains(162_510_000))
        assertEquals(-1, w.parseTyped("162.56"))
        assertEquals(-1, w.parseTyped("101.1"))
        assertEquals("162.4–162.55", w.rangeText())
        assertEquals("162.4", FmBand.mhzText(162_400_000))
        assertEquals("162.425", FmBand.mhzText(162_425_000))
        assertEquals("162.55", FmBand.mhzText(162_550_000))
        assertEquals("101.1", FmBand.mhzText(101_100_000))
        assertEquals("87.75", FmBand.mhzText(87_750_000))
        for (hz in w.channels) {
            assertTrue(w.contains(hz), "contains $hz")
            assertEquals(hz, w.parseTyped(FmBand.mhzText(hz)), "round trip ${FmBand.mhzText(hz)}")
        }
        assertEquals(75, w.deemphasisUs)
    }

    @Test
    fun weatherStationNearest() {
        assertEquals("WXL93", WeatherStations.callFor(162_550_000))
        assertEquals("WXL93", WeatherStations.callFor(162_525_000))
        assertEquals("WXL93", WeatherStations.callFor(162_400_000))
        assertNull(WeatherStations.nearestOnChannel(162_400_000))
        assertEquals("Worcester, MA", WeatherStations.find(162_550_000)!!.place)
        assertEquals("WXL93", FmBand.weatherStation(162_550_000))
        assertEquals("WXL93", FmBand.weatherStationAt(162_550_000)!!.call)
    }

    @Test
    fun weatherStationFileParses() {
        val text = "# comment\n@16255\nWXL93|FM|A||Worcester|MA|US|42.2626|-71.8018|1|100\n"
        val stations = WeatherStations.parse(BufferedReader(StringReader(text)), 16255)
        assertEquals(1, stations.size)
        assertEquals("WXL93", stations[0].call)
        assertEquals(162_550_000, stations[0].freqHz)
        assertEquals("Worcester", stations[0].city)
    }
}