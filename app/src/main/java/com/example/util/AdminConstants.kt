package com.example.util

object AdminConstants {
    const val ADMIN_PHONE_NUMBER = "0655779081"
    const val ADMIN_EMAIL = "kingyally25@gmail.com"

    /**
     * Checks if the given phone number belongs to the designated Admin account (0655779081).
     * Handles formats: 0655779081, +255655779081, 255655779081, 655779081.
     */
    fun isAdminPhone(phone: String?): Boolean {
        if (phone.isNullOrBlank()) return false
        val digits = phone.filter { it.isDigit() }
        return digits == "0655779081" || digits == "255655779081" || digits == "655779081"
    }

    /**
     * Checks if the given email belongs to the designated Cloud Admin account.
     */
    fun isAdminEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return email.trim().equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun isAdminUser(phone: String?, email: String?): Boolean {
        return isAdminPhone(phone) || isAdminEmail(email)
    }
}
