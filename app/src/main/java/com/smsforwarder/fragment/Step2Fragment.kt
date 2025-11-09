package com.smsforwarder.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.smsforwarder.MainActivity
import com.smsforwarder.R
import com.smsforwarder.smtp.SmtpConfig
import com.smsforwarder.smtp.SmtpSender
import com.smsforwarder.utils.PrefManager
import kotlinx.coroutines.*

class Step2Fragment : Fragment() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private val providers = mapOf(
        "网易163邮箱" to Triple("smtp.163.com", 465, true),
        "网易126邮箱" to Triple("smtp.126.com", 465, true),
        "Outlook/Hotmail" to Triple("smtp.office365.com", 587, false),
        "QQ邮箱" to Triple("smtp.qq.com", 465, true),
        "Gmail" to Triple("smtp.gmail.com", 587, false),
        "自定义" to Triple("", 587, false)
    )

    private lateinit var etSenderEmail: EditText
    private lateinit var etSenderPassword: EditText
    private lateinit var spinnerSmtpProvider: Spinner
    private lateinit var layoutManualSmtp: LinearLayout
    private lateinit var etSmtpHost: EditText
    private lateinit var etSmtpPort: EditText
    private lateinit var checkboxSsl: CheckBox
    private lateinit var btnTest: Button
    private lateinit var btnNext: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_step2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupSpinner()
        setupButtons()
        loadSavedConfig()
    }

    private fun initViews(view: View) {
        etSenderEmail = view.findViewById(R.id.etSenderEmail)
        etSenderPassword = view.findViewById(R.id.etSenderPassword)
        spinnerSmtpProvider = view.findViewById(R.id.spinnerSmtpProvider)
        layoutManualSmtp = view.findViewById(R.id.layoutManualSmtp)
        etSmtpHost = view.findViewById(R.id.etSmtpHost)
        etSmtpPort = view.findViewById(R.id.etSmtpPort)
        checkboxSsl = view.findViewById(R.id.checkboxSsl)
        btnTest = view.findViewById(R.id.btnTest)
        btnNext = view.findViewById(R.id.btnNext)
    }

    private fun setupSpinner() {
        spinnerSmtpProvider.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            providers.keys.toList()
        )

        spinnerSmtpProvider.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val provider = parent?.getItemAtPosition(position).toString()
                if (provider == "自定义") {
                    layoutManualSmtp.visibility = View.VISIBLE
                } else {
                    layoutManualSmtp.visibility = View.GONE
                    val (host, port, useSsl) = providers[provider]!!
                    etSmtpHost.setText(host)
                    etSmtpPort.setText(port.toString())
                    checkboxSsl.isChecked = useSsl
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupButtons() {
        btnTest.setOnClickListener { testAndSave() }

        btnNext.setOnClickListener {
            // ✅ 强制保存当前输入，即使未测试
            if (saveCurrentInput()) {
                (activity as? MainActivity)?.nextStep()
            } else {
                Snackbar.make(requireView(), "请填写完整的邮箱信息", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun testAndSave() {
        val email = etSenderEmail.text.toString().trim()
        val password = etSenderPassword.text.toString().trim()
        val host = etSmtpHost.text.toString().trim()
        val portText = etSmtpPort.text.toString().trim()

        if (email.isBlank() || password.isBlank() || host.isBlank() || portText.isBlank()) {
            Snackbar.make(requireView(), "请填写完整信息", Snackbar.LENGTH_SHORT).show()
            return
        }

        val port = portText.toIntOrNull()
        if (port == null) {
            Snackbar.make(requireView(), "请输入有效的端口号", Snackbar.LENGTH_SHORT).show()
            return
        }

        btnTest.isEnabled = false
        btnTest.text = "测试中..."

        scope.launch {
            val testResult = testSmtpConnection(email, password, host, port)

            withContext(Dispatchers.Main) {
                btnTest.isEnabled = true
                btnTest.text = "测试并保存"

                if (testResult.isSuccess) {
                    // 测试成功才保存
                    PrefManager.setSmtpConfig(requireContext(), email, password, host, port)
                    Snackbar.make(requireView(), "✅ SMTP配置成功并保存", Snackbar.LENGTH_SHORT).show()
                } else {
                    Snackbar.make(
                        requireView(),
                        "❌ 测试失败: ${testResult.exceptionOrNull()?.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun saveCurrentInput(): Boolean {
        val email = etSenderEmail.text.toString().trim()
        val password = etSenderPassword.text.toString().trim()
        val host = etSmtpHost.text.toString().trim()
        val portText = etSmtpPort.text.toString().trim()

        if (email.isBlank() || password.isBlank() || host.isBlank() || portText.isBlank()) {
            return false
        }

        val port = portText.toIntOrNull() ?: return false

        // 强制保存，不测试
        PrefManager.setSmtpConfig(requireContext(), email, password, host, port)
        return true
    }

    private fun loadSavedConfig() {
        val config = PrefManager.getSmtpConfig(requireContext())
        if (config != null) {
            etSenderEmail.setText(config.email)
            etSenderPassword.setText(config.password)
            etSmtpHost.setText(config.host)
            etSmtpPort.setText(config.port.toString())
            checkboxSsl.isChecked = config.port == 465
        }
    }

    private suspend fun testSmtpConnection(email: String, password: String, host: String, port: Int): Result<Unit> {
        return withContext(Dispatchers.IO) {
            SmtpSender.sendEmail(
                config = SmtpConfig(email, password, host, port),
                recipients = listOf(email),  // 发给自己测试
                subject = "短信转发器测试邮件",
                body = "这是一封测试邮件，您的SMTP配置正确！"
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}