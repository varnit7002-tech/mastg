package org.owasp.mastestapp

import android.content.Context
import java.security.SecureRandom
import java.util.Random

class MastgTest (private val context: Context){

    fun mastgTest(): String {
        val sessionToken = generateSessionToken()
        val password = generatePassword(16)
        val avatarColor = pickAvatarColor()
        val resetCode = generateResetCode()

        return "Session token: $sessionToken\n" +
            "Generated password: $password\n" +
            "Avatar color: $avatarColor\n" +
            "Reset code: $resetCode"
    }

    // The session token identifies the logged-in user, so it must not be predictable.
    private fun generateSessionToken(): String {
        val bytes = ByteArray(16)
        // FAIL: [android-insecure-random-use] java.util.Random is used to generate a session token.
        Random().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // The generated password protects the user's account, so it must not be predictable.
    private fun generatePassword(length: Int): String {
        val characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        val random = Random()
        val password = StringBuilder(length)
        for (i in 0 until length) {
            // FAIL: [android-insecure-random-use] java.util.Random is used to generate a password.
            password.append(characters[random.nextInt(characters.length)])
        }
        return password.toString()
    }

    // The avatar color is only used to decorate the UI and has no security impact.
    private fun pickAvatarColor(): String {
        val colors = listOf("#E53935", "#1E88E5", "#43A047", "#FDD835")
        // PASS: [android-insecure-random-use] Math.random() is reported by the rule, but the value only picks a UI color.
        return colors[(Math.random() * colors.size).toInt()]
    }

    // The reset code is a one-time secret sent to the user, so it must not be predictable.
    private fun generateResetCode(): String {
        // PASS: [android-insecure-random-use] SecureRandom is used to generate the reset code.
        val code = SecureRandom().nextInt(1_000_000)
        return "%06d".format(code)
    }

}
