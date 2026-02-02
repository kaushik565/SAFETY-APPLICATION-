package com.example.safetyreport

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object CredentialsManager {
    private const val PREFS_NAME = "app_credentials"
    private const val SAVED_EMAILS_KEY = "saved_emails"
    private const val SAVED_PASSWORD_PREFIX = "password_"
    private const val LAST_EMAIL_KEY = "last_email"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            try {
                // Use EncryptedSharedPreferences for secure storage
                val masterKey = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                prefs = EncryptedSharedPreferences.create(
                    context,
                    PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
            } catch (e: Exception) {
                // Fallback to regular SharedPreferences if encryption fails
                prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            }
        }
    }

    /**
     * Save email and password for the account
     */
    fun saveCredentials(email: String, password: String) {
        if (prefs == null) return

        prefs?.apply {
            // Save the email in the list of saved emails
            val savedEmails = getSavedEmails().toMutableSet()
            savedEmails.add(email)
            edit().putStringSet(SAVED_EMAILS_KEY, savedEmails).apply()

            // Save password for this email
            edit().putString(SAVED_PASSWORD_PREFIX + email, password).apply()

            // Remember last logged-in email
            edit().putString(LAST_EMAIL_KEY, email).apply()
        }
    }

    /**
     * Get all saved email addresses
     */
    fun getSavedEmails(): Set<String> {
        if (prefs == null) return emptySet()
        return prefs?.getStringSet(SAVED_EMAILS_KEY, emptySet()) ?: emptySet()
    }

    /**
     * Get saved password for an email
     */
    fun getSavedPassword(email: String): String? {
        if (prefs == null) return null
        return prefs?.getString(SAVED_PASSWORD_PREFIX + email, null)
    }

    /**
     * Get the last logged-in email
     */
    fun getLastEmail(): String? {
        if (prefs == null) return null
        return prefs?.getString(LAST_EMAIL_KEY, null)
    }

    /**
     * Delete saved credentials for an email
     */
    fun deleteCredentials(email: String) {
        if (prefs == null) return

        prefs?.apply {
            // Remove from saved emails list
            val savedEmails = getSavedEmails().toMutableSet()
            savedEmails.remove(email)
            edit().putStringSet(SAVED_EMAILS_KEY, savedEmails).apply()

            // Remove password
            edit().remove(SAVED_PASSWORD_PREFIX + email).apply()

            // Clear last email if it matches
            if (getLastEmail() == email) {
                edit().remove(LAST_EMAIL_KEY).apply()
            }
        }
    }

    /**
     * Clear all saved credentials (logout from all accounts)
     */
    fun clearAllCredentials() {
        if (prefs == null) return
        prefs?.edit()?.clear()?.apply()
    }
}
