package com.mitas.ppnam.station2aa.domain.model

/**
 * Device configuration.
 *
 * ### There is no deviceId here
 *
 * The scanner's device id used to be an editable Settings value (`handheld_1` by default) —
 * exactly the manually assigned identity the fleet MQTT base standard retires. It is now derived
 * from hardware once and persisted by
 * [com.mitas.ppnam.station2aa.data.identity.DeviceIdentity], never configured.
 *
 * ### Default broker: the Mitas site broker
 *
 * A freshly installed handheld connects to the site broker — `mqtt://10.50.50.1:1883`, plain TCP
 * (no WebSocket, no TLS) — as `Mitas`, without being configured by hand. Every field stays
 * editable in Settings, and a value saved there wins over these defaults. Be aware of what the
 * default credential trades away: it is an APK constant shipped to every device, readable by
 * anyone who unpacks the APK, so it is only as safe as the broker ACL behind it.
 *
 * The password is never persisted here. [com.mitas.ppnam.station2aa.data.security.SecureCredentialStore]
 * holds it encrypted under an Android Keystore key; this field carries it in memory only, between
 * being read out of that store and being handed to the MQTT client.
 */
data class AppSettings(
    val mqttHost: String = "10.50.50.1",
    val mqttPort: Int = 1883,
    val mqttUseWebSocket: Boolean = false,
    val mqttUseTls: Boolean = false,
    val mqttUsername: String = "Mitas",
    val mqttPassword: String = "Mit@s007",
    val requestTimeoutMs: Long = 10_000L,
    /** Inactivity auto sign-out in whole minutes, 0 = never (S1's rule, applied fleet-wide). */
    val autoLogoutMinutes: Int = AutoLogout.DEFAULT_MINUTES,
) {
    /** True once this handheld has been provisioned with its own broker credential. */
    val hasBrokerCredential: Boolean
        get() = mqttUsername.isNotBlank() && mqttPassword.isNotBlank()

    companion object {
        /** Parses a port field, or null when it is not a valid TCP port (1–65535). From S1 `BrokerSettings`. */
        fun parsePort(text: String): Int? =
            text.trim().toIntOrNull()?.takeIf { it in 1..65535 }
    }
}
