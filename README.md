# 📱 SMSForwarder（短信转发器）

一个Android应用程序，用于自动将接收到的短信转发到指定邮箱。

## ✨ 功能特性

- 📨 **实时短信监控**: 监听所有接收到的短信
- 📧 **邮件转发**: 通过SMTP协议将短信转发到指定邮箱
- 🎯 **三步配置向导**: 简单易用的设置界面
- 🔄 **前台服务**: 确保应用在后台持续运行
- 🔒 **权限管理**: 完整的运行时权限处理
- 📋 **通知显示**: 服务状态通知

## 🛠️ 技术栈

- **开发语言**: Kotlin
- **构建工具**: Gradle with Kotlin DSL
- **最低Android版本**: API 26 (Android 8.0)
- **目标Android版本**: API 35
- **UI框架**: Android原生 + Material Design

## 📦 依赖库

- AndroidX Core & AppCompat
- Material Design Components
- ViewPager2 (配置向导)
- JavaMail (SMTP邮件发送)
- Kotlin协程

## 🔐 所需权限

```xml
<uses-permission android:name="android.permission.RECEIVE_SMS" />
<uses-permission android:name="android.permission.READ_SMS" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
```

## 🏗️ 项目结构

```
app/src/main/java/com/smsforwarder/
├── MainActivity.kt              # 主活动和配置向导
├── SmsReceiver.kt               # 短信接收广播接收器
├── SmsForwarderService.kt       # 短信转发服务
├── adapter/
│   └── StepsAdapter.kt           # 配置向导适配器
├── fragment/
│   ├── Step1Fragment.kt          # 步骤1: 邮箱配置
│   ├── Step2Fragment.kt          # 步骤2: 权限申请
│   └── Step3Fragment.kt          # 步骤3: 完成设置
├── smtp/
│   ├── SmtpConfig.kt             # SMTP配置数据类
│   └── SmtpSender.kt             # SMTP邮件发送器
└── utils/
    ├── PermissionUtils.kt        # 权限管理工具
    └── PrefManager.kt            # 配置数据管理
```

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/your-username/SMSForwarder.git
cd SMSForwarder
```

### 2. 构建项目

```bash
# 使用Gradle构建
./gradlew build

# 或者直接使用Android Studio打开项目
```

### 3. 安装运行

```bash
# 安装到连接的设备
./gradlew installDebug
```

## 📋 使用说明

1. **首次启动**: 应用会显示三步配置向导
2. **配置邮箱**: 输入SMTP服务器信息和目标邮箱
3. **授权权限**: 授予短信接收和网络权限
4. **完成设置**: 服务将自动开始运行

## ⚙️ 配置要求

### SMTP服务器配置
- 邮箱地址
- 邮箱密码/授权码
- SMTP服务器地址 (如: smtp.gmail.com)
- SMTP服务器端口 (如: 587)

### 支持的邮箱服务商
- Gmail
- Outlook/Hotmail
- QQ邮箱
- 163邮箱
- 其他支持SMTP的邮箱服务

## 🔧 开发说明

### 核心功能流程

1. **短信接收**: `SmsReceiver` 接收系统短信广播
2. **服务启动**: 启动 `SmsForwarderService` 前台服务
3. **邮件发送**: 使用JavaMail API发送邮件
4. **通知更新**: 显示服务状态和转发结果

### 关键代码示例

```kotlin
// 短信接收处理
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            messages?.forEach { smsMessage ->
                val sender = smsMessage.displayOriginatingAddress
                val body = smsMessage.messageBody
                // 转发短信
                forwardSms(context, sender, body)
            }
        }
    }
}
```

## 📄 许可证

此项目采用 MIT 许可证 - 详情请查看 [LICENSE](LICENSE) 文件

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📞 联系方式

如有问题或建议，请通过以下方式联系：
- 提交 GitHub Issue
- 发送邮件至: [your-email]

---

⭐ 如果这个项目对你有帮助，请给个Star支持一下！