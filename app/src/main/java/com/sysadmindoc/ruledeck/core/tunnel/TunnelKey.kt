package com.sysadmindoc.ruledeck.core.tunnel

import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * The key this phone logs in to the PC with, for the reverse tunnel only.
 *
 * An ed25519 key made on the phone: its private half is 32 random bytes (the seed) that never leave
 * the app's private storage, and the public half is handed out as the usual one-line
 * `ssh-ed25519 AAAA… comment` for the PC's `authorized_keys`.
 *
 * The ssh library generates such a key but cannot write one, so the seed is kept here and turned
 * into OpenSSH's own private-key text each time the library needs it ([openSshPrivate]).
 */
internal object TunnelKey {
    private const val TYPE = "ssh-ed25519"

    fun newSeed(): ByteArray = ByteArray(32).also { SecureRandom().nextBytes(it) }

    fun publicOf(seed: ByteArray): ByteArray = Ed25519PrivateKeyParameters(seed, 0).generatePublicKey().encoded

    /** The line for `authorized_keys`. */
    fun publicLine(public: ByteArray, comment: String): String =
        "$TYPE ${Base64.getEncoder().encodeToString(blob(public))} $comment".trim()

    /** As `ssh-keygen -lf` prints it: `SHA256:…`. */
    fun fingerprint(public: ByteArray): String =
        "SHA256:" + Base64.getEncoder().withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-256").digest(blob(public)))

    /** An unencrypted `-----BEGIN OPENSSH PRIVATE KEY-----` text of the key. */
    fun openSshPrivate(seed: ByteArray, comment: String): ByteArray {
        val public = publicOf(seed)
        val secret = Wire().apply {
            // Two equal numbers; a reader checks them to know the section decrypted (here: is plain).
            int(0x53_4B_54_4E); int(0x53_4B_54_4E)
            string(TYPE.toByteArray()); string(public); string(seed + public); string(comment.toByteArray())
            var pad = 1
            while (size() % 8 != 0) byte(pad++)
        }.bytes()
        val all = Wire().apply {
            raw("openssh-key-v1".toByteArray()); byte(0)
            string("none".toByteArray()); string("none".toByteArray()); string(ByteArray(0))
            int(1); string(blob(public)); string(secret)
        }.bytes()
        val body = Base64.getMimeEncoder(70, "\n".toByteArray()).encodeToString(all)
        return "-----BEGIN OPENSSH PRIVATE KEY-----\n$body\n-----END OPENSSH PRIVATE KEY-----\n".toByteArray()
    }

    private fun blob(public: ByteArray): ByteArray = Wire().apply { string(TYPE.toByteArray()); string(public) }.bytes()

    /** ssh's wire format: big-endian 32-bit numbers, and byte strings with their length in front. */
    private class Wire {
        private val out = ByteArrayOutputStream()
        fun size() = out.size()
        fun bytes(): ByteArray = out.toByteArray()
        fun byte(v: Int) = out.write(v)
        fun raw(v: ByteArray) = out.write(v)
        fun int(v: Int) { out.write(v ushr 24); out.write(v ushr 16); out.write(v ushr 8); out.write(v) }
        fun string(v: ByteArray) { int(v.size); out.write(v) }
    }
}
