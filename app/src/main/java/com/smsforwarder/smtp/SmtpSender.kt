// 文件: app/src/main/java/com/smsforwarder/smtp/SmtpSender.kt
package com.smsforwarder.smtp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.cert.X509Certificate
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import javax.net.ssl.*

object SmtpSender {
    
    suspend fun sendEmail(
        config: SmtpConfig,
        recipients: List<String>,
        subject: String,
        body: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val props = System.getProperties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", config.host)
                put("mail.smtp.port", config.port.toString())
                put("mail.smtp.ssl.trust", config.host)
                put("mail.smtp.ssl.protocols", "TLSv1.2")
            }
            
            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(config.email, config.password)
                }
            })
            
            // 微软邮箱特殊配置
            if (config.host.contains("outlook") || config.host.contains("office365")) {
                props["mail.smtp.starttls.required"] = "true"
            }
            
            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(config.email))
                setRecipients(Message.RecipientType.TO, recipients.joinToString(","))
                setSubject(subject)
                setText(body)
            }
            
            Transport.send(message)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}