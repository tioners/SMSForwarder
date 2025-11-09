// 文件: app/src/main/java/com/smsforwarder/smtp/SmtpConfig.kt
package com.smsforwarder.smtp

data class SmtpConfig(
    val email: String,
    val password: String,
    val host: String,
    val port: Int
)