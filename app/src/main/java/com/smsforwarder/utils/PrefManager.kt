package com.smsforwarder.utils

import android.content.Context
import android.content.SharedPreferences
import com.smsforwarder.smtp.SmtpConfig

object PrefManager {
    private const val PREFS_NAME = "sms_forwarder_prefs"

    // Keys
    private const val KEY_CONFIG_COMPLETE = "config_complete"
    private const val KEY_SMS_PERMISSION_GRANTED = "sms_permission_granted"
    private const val KEY_SENDER_EMAIL = "sender_email"
    private const val KEY_SENDER_PASSWORD = "sender_password"
    private const val KEY_SMTP_HOST = "smtp_host"
    private const val KEY_SMTP_PORT = "smtp_port"
    private const val KEY_RECIPIENT_EMAILS = "recipient_emails"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun setConfigComplete(context: Context, complete: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_CONFIG_COMPLETE, complete).apply()
        android.util.Log.d("PrefManager", "配置完成状态已设置: $complete")
    }

    fun setSmsPermissionGranted(context: Context, granted: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SMS_PERMISSION_GRANTED, granted).apply()
        android.util.Log.d("PrefManager", "短信权限状态已设置: $granted")
    }

    fun isSmsPermissionGranted(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_SMS_PERMISSION_GRANTED, false)
    }

    fun setSmtpConfig(context: Context, email: String, password: String, host: String, port: Int) {
        getPrefs(context).edit().apply {
            putString(KEY_SENDER_EMAIL, email)
            putString(KEY_SENDER_PASSWORD, password)
            putString(KEY_SMTP_HOST, host)
            putInt(KEY_SMTP_PORT, port)
            apply()
        }
        android.util.Log.d("PrefManager", "SMTP配置已保存: $email, $host:$port")
    }

    fun getSmtpConfig(context: Context): SmtpConfig? {
        val prefs = getPrefs(context)
        val email = prefs.getString(KEY_SENDER_EMAIL, null) ?: return null
        val password = prefs.getString(KEY_SENDER_PASSWORD, null) ?: return null
        val host = prefs.getString(KEY_SMTP_HOST, null) ?: return null
        val port = prefs.getInt(KEY_SMTP_PORT, 0)
        return SmtpConfig(email, password, host, port).also {
            android.util.Log.d("PrefManager", "读取SMTP配置: $email, $host:$port")
        }
    }

    fun setRecipientEmails(context: Context, emails: List<String>) {
        getPrefs(context).edit().putString(KEY_RECIPIENT_EMAILS, emails.joinToString(",")).apply()
        android.util.Log.d("PrefManager", "收件人配置已保存: $emails")
    }

    fun getRecipientEmails(context: Context): List<String> {
        val emailsStr = getPrefs(context).getString(KEY_RECIPIENT_EMAILS, "") ?: ""
        return emailsStr.split(",").filter { it.isNotBlank() }
    }

    fun isConfigComplete(context: Context): Boolean {
        val complete = getPrefs(context).getBoolean(KEY_CONFIG_COMPLETE, false)
        val permission = isSmsPermissionGranted(context)
        val smtp = getSmtpConfig(context) != null
        val recipients = getRecipientEmails(context).isNotEmpty()

        android.util.Log.d("PrefManager", "配置状态检查: complete=$complete, permission=$permission, smtp=$smtp, recipients=$recipients")
        return complete && permission && smtp && recipients
    }
}