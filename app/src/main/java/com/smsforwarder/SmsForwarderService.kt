package com.smsforwarder

import android.app.*
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.provider.Telephony
import android.util.Log
import androidx.core.app.NotificationCompat
import com.smsforwarder.smtp.SmtpConfig
import com.smsforwarder.smtp.SmtpSender
import com.smsforwarder.utils.PrefManager
import kotlinx.coroutines.*

class SmsForwarderService : Service() {

    private lateinit var smsReceiver: SmsReceiver
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        Log.d("SmsForwarderService", "【服务创建】初始化...")

        smsReceiver = SmsReceiver()
        registerSmsReceiver()
        startForegroundService()

        Log.d("SmsForwarderService", "✅ 服务已启动，正在监听短信...")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("SmsForwarderService", "onStartCommand: ${intent?.action}")

        if (intent?.action == "ACTION_FORWARD_SMS") {
            val sender = intent.getStringExtra("sender") ?: ""
            val body = intent.getStringExtra("body") ?: ""
            val timestamp = intent.getLongExtra("timestamp", 0)
            Log.d("SmsForwarderService", "【收到转发请求】来自: $sender")
            forwardSms(sender, body, timestamp)
        }

        return START_STICKY
    }

    private fun registerSmsReceiver() {
        val filter = IntentFilter(Telephony.Sms.Intents.SMS_RECEIVED_ACTION).apply {
            priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        }
        registerReceiver(smsReceiver, filter)
        Log.d("SmsForwarderService", "【广播接收器】已注册")
    }

    private fun forwardSms(sender: String, body: String, timestamp: Long) {
        val config = PrefManager.getSmtpConfig(this)
        val recipients = PrefManager.getRecipientEmails(this)

        if (config == null || recipients.isEmpty()) {
            Log.e("SmsForwarderService", "❌ 配置缺失: config=${config}, recipients=$recipients")
            return
        }

        Log.d("SmsForwarderService", "【开始转发】收件人: $recipients")

        serviceScope.launch(Dispatchers.IO) {
            val result = SmtpSender.sendEmail(
                config = config,
                recipients = recipients,
                subject = "【验证码】$sender",
                body = """
                    发件人: $sender
                    内容: $body
                    时间: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.CHINA).format(timestamp)}
                    
                    来自: 短信转发器
                """.trimIndent()
            )

            result.onSuccess {
                Log.d("SmsForwarderService", "✅ 邮件发送成功")
            }.onFailure { error ->
                Log.e("SmsForwarderService", "❌ 邮件发送失败: ${error.message}", error)
            }
        }
    }

    private fun startForegroundService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "sms_forwarder_channel",
                "短信转发服务",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "实时监控短信并转发验证码"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, "sms_forwarder_channel")
            .setContentTitle("短信转发器运行中")
            .setContentText("正在监控验证码短信...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(smsReceiver)
        serviceScope.cancel()
        Log.d("SmsForwarderService", "【服务销毁】")
    }
}