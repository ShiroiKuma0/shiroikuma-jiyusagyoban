package com.sysadmindoc.ruledeck.standby;

/**
 * What 常時表示, the always-on clock layer, needs from a Shizuku-spawned privileged process (uid 2000 /
 * shell) — two things an app may not do itself:
 *
 *  - switch only the PANEL off and on while the phone stays awake behind it
 *    (`SurfaceControl.setDisplayPowerMode`), which is what "dark" means in the layer's dark modes;
 *  - switch EMUI's fingerprint unlock (`secure fp_keyguard_enable`) and make EMUI read it, which it
 *    does only when the lock screen changes state: sleep, write, wake — some 30 ms, invisible.
 *
 * The process stays bound while the layer is enabled, so a switch costs a binder call and never a
 * new process. It watches the app: when the app dies, the panel is lit and the fingerprint switched
 * on again — a phone must never be left dark or without its fingerprint.
 *
 * Bound with Shizuku.bindUserService, like IWallpaperBridge. Every method carries an explicit id,
 * because AIDL demands all or none and the Shizuku server reserves the one for destroy().
 */
interface IStandbyBridge {
    /** Destroy id reserved by the Shizuku server (called on unbind-with-remove). */
    void destroy() = 16777114;
    /** The app's own binder: when it dies, [restore] runs by itself. */
    void watch(IBinder client) = 1;
    /** Panel on (true) or off (false), the phone staying awake. Returns "" on success, else the reason. */
    String panel(boolean on) = 2;
    /**
     * Fingerprint unlock on or off. With `blink` the phone is put to sleep, the setting written and
     * the phone woken at once, so that EMUI reads it now; without, the setting is only written
     * (enough when the phone is asleep and about to be woken anyway). Returns "" on success.
     */
    String reader(boolean on, int blinkMs, boolean writeFirst) = 3;
    /** Panel lit, fingerprint on: the state a phone is left in. Returns "" on success. */
    String restore() = 4;
    /**
     * Whether the lock screen is listening for a finger right now: "yes", "no", or what went wrong.
     * Read from the fingerprint service's own state — the one sign of an arming that took.
     */
    String listening() = 5;
}
