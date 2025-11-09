package com.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            messages?.forEach { smsMessage ->
                val sender = smsMessage.displayOriginatingAddress ?: "未知号码"
                val body = smsMessage.messageBody ?: "无内容"

                Log.d("SmsReceiver", "📨 收到短信: $sender - $body")

                // ✅ 移除过滤，转发所有短信
                // if (isVerificationCodeSms(body)) {  // ← 注释掉这行
                forwardSms(context, sender, body)
                // }  // ← 注释掉这行
            }
        }
    }

    // ✅ 保留此方法，但不再使用
    private fun isVerificationCodeSms(body: String): Boolean {
        val keywords = listOf("验证码", "校验码", "动态码", "动态密码", "verification code")
        return keywords.any { body.contains(it, ignoreCase = true) }
    }

    private fun forwardSms(context: Context, sender: String, body: String) {
        val serviceIntent = Intent(context, SmsForwarderService::class.java).apply {
            action = "ACTION_FORWARD_SMS"
            putExtra("sender", sender)
            putExtra("body", body)
            putExtra("timestamp", System.currentTimeMillis())
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}