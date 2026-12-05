package com.sysadmindoc.ruledeck.core.connection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The shell output these read is quoted from the Mate XT (EMUI 14.2, 2026-12-03). */
class ConnectionBridgeParsingTest {

    @Test
    fun savedNetworksAreListedOnceEachWithTheirWholeName() {
        val text = """
            Network Id      SSID                         Security type
            0            kmwfhk6                          wpa2-psk
            0            kmwfhk6                          wpa3-sae^
            2            Hilton Honors                    open
            2            Hilton Honors                    owe^
            3            白い熊                              wpa2-psk
            3            白い熊                              wpa3-sae^
            7            OC NOVO PLAZA                    open
        """.trimIndent()
        assertEquals(
            listOf(
                SavedNetwork(0, "kmwfhk6"),
                SavedNetwork(2, "Hilton Honors"),
                SavedNetwork(3, "白い熊"),
                SavedNetwork(7, "OC NOVO PLAZA"),
            ),
            ConnectionBridge.parseNetworks(text),
        )
    }

    @Test
    fun noSavedNetworksIsAnEmptyList() {
        assertEquals(emptyList<SavedNetwork>(), ConnectionBridge.parseNetworks("No networks\n"))
    }

    @Test
    fun theConnectedNetworkIsReadFromTheStatus() {
        val text = """
            Wifi is enabled
            Wifi scanning is always available
            ==== Primary ClientModeManager instance ====
            Wifi is connected to "arkady-wifi-free"
            WifiInfo: SSID: "arkady-wifi-free", Security type: 0, Supplicant state: COMPLETED, RSSI: -66, Frequency: 5660MHz, Net ID: 6, Metered hint: false
        """.trimIndent()
        assertEquals(WifiNow("arkady-wifi-free", 6, 5660), ConnectionBridge.parseStatus(text))
    }

    @Test
    fun aPhoneThatIsNotConnectedHasNoNetwork() {
        assertNull(ConnectionBridge.parseStatus("Wifi is enabled\nWifi scanning is always available\nWifi is not connected\n"))
        assertNull(ConnectionBridge.parseStatus("Wifi is disabled\n"))
    }

    @Test
    fun pairedDevicesKeepTabsOutOfTheirNames() {
        assertEquals(
            listOf(
                PairedDevice("AA:BB:CC:DD:EE:01", "HUAWEI WATCH D2", true),
                PairedDevice("AA:BB:CC:DD:EE:02", "車", false),
            ),
            ConnectionBridge.parseDevices("AA:BB:CC:DD:EE:01\t1\tHUAWEI WATCH D2\nAA:BB:CC:DD:EE:02\t0\t車"),
        )
        assertEquals(emptyList<PairedDevice>(), ConnectionBridge.parseDevices(""))
        assertNull(ConnectionBridge.parseDevices("!SecurityException: no"))
    }

    @Test
    fun accessPointsCarryTheirBandAndHowTheyAreSecured() {
        val text = "-51\t2412\t[WPA-PSK-CCMP][WPA2-PSK-CCMP][RSN-PSK-CCMP][ESS]\t02:00:00:00:00:a1\tGuest House Net\n" +
            "-68\t5745\t[WPA2-PSK-CCMP][RSN-PSK+SAE-CCMP][PMFC][ESS]\t02:00:00:00:00:a2\tGuest House Net\n" +
            "-88\t2437\t[ESS]\t02:00:00:00:00:b1\tfree\twifi\n" +
            "garbage"
        val points = ConnectionBridge.parseScan(text)
        assertEquals(3, points.size)
        assertEquals(WifiBand.GHZ_2_4, points[0].band)
        assertEquals(WifiBand.GHZ_5, points[1].band)
        assertEquals(WifiSecurity.WPA2, points[0].security)
        assertEquals(WifiSecurity.WPA2, points[1].security)
        assertEquals("free\twifi", points[2].ssid)
        assertEquals(WifiSecurity.OPEN, points[2].security)
    }

    @Test
    fun theKindOfSecurityIsReadFromTheCapabilities() {
        assertEquals(WifiSecurity.WPA3, ConnectionBridge.securityOf("[RSN-SAE-CCMP][ESS]"))
        assertEquals(WifiSecurity.OWE, ConnectionBridge.securityOf("[RSN-OWE-CCMP][ESS]"))
        assertEquals(WifiSecurity.OPEN, ConnectionBridge.securityOf("[RSN-OWE_TRANSITION-CCMP][ESS]"))
        assertEquals(WifiSecurity.OTHER, ConnectionBridge.securityOf("[WPA2-EAP/SHA1-CCMP][ESS]"))
        assertEquals(WifiSecurity.OTHER, ConnectionBridge.securityOf("[WEP][ESS]"))
        assertEquals(WifiBand.GHZ_6, WifiBand.of(5955))
        assertEquals(WifiBand.UNKNOWN, WifiBand.of(0))
    }

    @Test
    fun aNameIsOneWordForTheShellWhateverItHolds() {
        assertEquals("'Guest House Net'", ConnectionBridge.quote("Guest House Net"))
        assertEquals("'it'\\''s; rm -rf /'", ConnectionBridge.quote("it's; rm -rf /"))
    }
}
