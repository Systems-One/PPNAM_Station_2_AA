package com.mitas.ppnam.station2aa.domain.model

import org.junit.Assert.*
import org.junit.Test

class AppSettingsTest {

    // There is deliberately no deviceId test here any more: the device id left AppSettings when
    // the fleet MQTT base standard retired configured identities — it is now derived from
    // hardware by data.identity.DeviceIdentity, never configured.

    @Test
    fun `default mqtt host is the Mitas site broker`() {
        assertEquals("10.50.50.1", AppSettings().mqttHost)
    }

    @Test
    fun `default mqtt port is 1883`() {
        assertEquals(1883, AppSettings().mqttPort)
    }

    @Test
    fun `default is plain mqtt without websocket or tls`() {
        val s = AppSettings()
        assertFalse(s.mqttUseWebSocket)
        assertFalse(s.mqttUseTls)
    }

    @Test
    fun `the default broker credential is the Mitas site account`() {
        val s = AppSettings()

        assertEquals("Mitas", s.mqttUsername)
        assertEquals("Mit@s007", s.mqttPassword)
        assertTrue(s.hasBrokerCredential)
    }

    @Test
    fun `a handheld reports provisioned only when both parts are present`() {
        assertFalse(AppSettings(mqttUsername = "station2-hh-01", mqttPassword = "").hasBrokerCredential)
        assertFalse(AppSettings(mqttUsername = "", mqttPassword = "secret").hasBrokerCredential)
        assertFalse(AppSettings(mqttUsername = "  ", mqttPassword = "secret").hasBrokerCredential)
        assertTrue(AppSettings(mqttUsername = "station2-hh-01", mqttPassword = "secret").hasBrokerCredential)
    }

    @Test
    fun `the default workflow timeout is the base standard's 10 seconds`() {
        assertEquals(10_000L, AppSettings().requestTimeoutMs)
    }

    @Test
    fun `auto sign-out defaults to S1's 15 minutes`() {
        assertEquals(15, AppSettings().autoLogoutMinutes)
    }

    @Test
    fun `parsePort accepts 1 to 65535 and nothing else`() {
        assertEquals(9001, AppSettings.parsePort(" 9001 "))
        assertEquals(1, AppSettings.parsePort("1"))
        assertEquals(65535, AppSettings.parsePort("65535"))
        assertNull(AppSettings.parsePort("0"))
        assertNull(AppSettings.parsePort("65536"))
        assertNull(AppSettings.parsePort("90019"))
        assertNull(AppSettings.parsePort(""))
        assertNull(AppSettings.parsePort("90a"))
    }
}
