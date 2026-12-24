package com.autiroutine.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object Helpers {
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH = 256

    fun todayKey(): String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun prettyDate(): String =
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))

    fun formattedTime(epoch: Long): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date(epoch))

    fun weekDates(): List<LocalDate> {
        val today = LocalDate.now()
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        return (0..6).map { monday.plusDays(it.toLong()) }
    }

    fun monthGrid(yearMonth: YearMonth): List<LocalDate?> {
        val first = yearMonth.atDay(1)
        val offset = first.dayOfWeek.value - 1
        val days = (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
        return List(offset) { null } + days
    }

    fun hashPassword(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), salt.toByteArray(Charsets.UTF_8), ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return Base64.getEncoder().encodeToString(factory.generateSecret(spec).encoded)
    }

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun isValidEmail(email: String): Boolean =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email.trim())

    fun validatePassword(password: String): String? = when {
        password.length < 6 -> "Password must be at least 6 characters."
        else -> null
    }

    /** Copies a picked image into app-private storage so it survives app restarts. */
    fun persistImage(context: Context, uri: Uri, prefix: String): String? = runCatching {
        val dir = File(context.filesDir, "pictures").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        file.absolutePath
    }.getOrNull()
}
