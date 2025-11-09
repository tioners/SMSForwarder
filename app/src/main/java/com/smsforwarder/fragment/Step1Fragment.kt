package com.smsforwarder.fragment

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.smsforwarder.MainActivity
import com.smsforwarder.R
import com.smsforwarder.utils.PermissionUtils
import com.smsforwarder.utils.PrefManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Step1Fragment : Fragment() {

    private lateinit var checkSmsPermission: CheckBox
    private lateinit var checkBatteryOptimization: CheckBox
    private lateinit var btnTestSms: Button
    private lateinit var btnNext: Button
    private lateinit var tvSmsTestResult: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step1, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        restoreState()
        setupListeners()
    }

    private fun initViews(view: View) {
        checkSmsPermission = view.findViewById(R.id.checkSmsPermission)
        checkBatteryOptimization = view.findViewById(R.id.checkBatteryOptimization)
        btnTestSms = view.findViewById(R.id.btnTestSms)  // ✅ 新增按钮
        btnNext = view.findViewById(R.id.btnNext)
        tvSmsTestResult = view.findViewById(R.id.tvSmsTestResult)  // ✅ 新增结果显示
    }

    private fun restoreState() {
        checkSmsPermission.isChecked = PrefManager.isSmsPermissionGranted(requireContext())
        checkBatteryOptimization.isChecked = isBatteryOptimizationIgnored()
    }

    private fun setupListeners() {
        checkSmsPermission.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val allGranted = PermissionUtils.checkPermissions(requireActivity())
                if (allGranted) {
                    PrefManager.setSmsPermissionGranted(requireContext(), true)
                    Snackbar.make(requireView(), "✅ 短信权限已授予", Snackbar.LENGTH_SHORT).show()
                } else {
                    checkSmsPermission.isChecked = false
                }
            } else {
                PrefManager.setSmsPermissionGranted(requireContext(), false)
            }
        }

        checkBatteryOptimization.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                PermissionUtils.requestIgnoreBatteryOptimization(requireActivity())
                view?.postDelayed({
                    checkBatteryOptimization.isChecked = isBatteryOptimizationIgnored()
                }, 2000)
            }
        }

        // ✅ 新增：测试读取最新短信
        btnTestSms.setOnClickListener {
            testReadLatestSms()
        }

        btnNext.setOnClickListener {
            if (checkSmsPermission.isChecked && checkBatteryOptimization.isChecked) {
                (activity as? MainActivity)?.nextStep()
            } else {
                Snackbar.make(requireView(), "请完成所有设置", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    // ✅ 新增：读取最新短信并显示
    private fun testReadLatestSms() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Snackbar.make(requireView(), "请先授予短信权限", Snackbar.LENGTH_SHORT).show()
            return
        }

        btnTestSms.isEnabled = false
        btnTestSms.text = "读取中..."
        tvSmsTestResult.text = ""

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val sms = getLatestSms()
                withContext(Dispatchers.Main) {
                    if (sms != null) {
                        tvSmsTestResult.text = "✅ 读取成功:\n发件人: ${sms.first}\n内容: ${sms.second}"
                        Toast.makeText(requireContext(), "短信读取测试成功", Toast.LENGTH_SHORT).show()
                    } else {
                        tvSmsTestResult.text = "❌ 未找到短信"
                        Toast.makeText(requireContext(), "未找到任何短信", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    tvSmsTestResult.text = "❌ 读取失败: ${e.message}"
                    Toast.makeText(requireContext(), "读取失败: ${e.message}", Toast.LENGTH_LONG).show()
                }
            } finally {
                btnTestSms.isEnabled = true
                btnTestSms.text = "测试读取短信"
            }
        }
    }

    private suspend fun getLatestSms(): Pair<String, String>? = withContext(Dispatchers.IO) {
        val uri = Uri.parse("content://sms/inbox")
        val projection = arrayOf("address", "body", "date")

        requireContext().contentResolver.query(uri, projection, null, null, "date DESC")?.use { cursor ->
            if (cursor.moveToFirst()) {
                val addressIdx = cursor.getColumnIndex("address")
                val bodyIdx = cursor.getColumnIndex("body")

                val address = cursor.getString(addressIdx) ?: "未知号码"
                val body = cursor.getString(bodyIdx) ?: "无内容"

                return@withContext Pair(address, body)
            }
        }
        return@withContext null
    }

    private fun isBatteryOptimizationIgnored(): Boolean {
        val pm = requireContext().getSystemService(android.os.PowerManager::class.java)
        return pm.isIgnoringBatteryOptimizations(requireContext().packageName)
    }
}