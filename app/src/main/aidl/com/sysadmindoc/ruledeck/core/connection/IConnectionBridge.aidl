package com.sysadmindoc.ruledeck.core.connection;

/**
 * What the connection panel cannot do as an app: connect to a saved Wi-Fi network and connect or
 * disconnect a paired Bluetooth device. Run in a Shizuku-spawned process as `shell` (uid 2000), which
 * holds NETWORK_SETTINGS and MODIFY_PHONE_STATE and is not held back by the hidden-API list.
 *
 * Bound with Shizuku.bindUserService, exactly like ITelephonyBridge.
 */
interface IConnectionBridge {
    /** Destroy id reserved by the Shizuku server (called on unbind-with-remove). */
    void destroy() = 16777114;

    /** Connect to the saved network with this id. Returns "" when the call was accepted, else a reason. */
    String wifiConnect(int networkId) = 1;

    /**
     * The access points in range, one per line:
     * `<level in dBm>\t<frequency in MHz>\t<capabilities>\t<BSSID>\t<SSID>`. Empty when they cannot be read.
     */
    String wifiScan() = 2;

    /**
     * The paired devices, one per line: `<address>\t<1 connected | 0 not>\t<name>`. A first character
     * `!` means that they could not be read, and the rest of the line is the reason.
     */
    String bluetoothDevices() = 3;

    /** Connect or disconnect a paired device. Returns "" when a call was accepted, else the reasons. */
    String bluetoothConnect(String address, boolean connect) = 4;

    /** Leave the connected Wi-Fi network. Returns "" when the call was accepted, else a reason. */
    String wifiDisconnect() = 5;

    /**
     * Connect to the saved network with this id through ONE access point (its BSSID) — the way onto the
     * other band of a network that offers both. The saved network stays tied to that access point until
     * wifiRelease. Returns "" when the call was accepted, else a reason.
     */
    String wifiConnectAt(int networkId, String bssid) = 6;

    /** Free the saved network from the access point wifiConnectAt tied it to. Returns "" or a reason. */
    String wifiRelease(int networkId) = 7;

    /**
     * The access point (BSSID) the saved network is tied to, "" when it is free. A first character
     * `!` means that it could not be read, and the rest is the reason.
     */
    String wifiPinned(int networkId) = 8;

    /**
     * The password of the saved network with this id, as `<kind>\t<1 hidden | 0 not>\t<password>`:
     * kind is WPA, SAE or WEP, `nopass` for an open network and `EAP` for one that has no password of
     * its own (both with an empty password). A first character `!` means that it could not be read,
     * and the rest is the reason. Needs READ_WIFI_CREDENTIAL, which the shell user holds.
     */
    String wifiPassword(int networkId) = 9;
}
