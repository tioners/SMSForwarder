// 文件: app/src/main/java/com/smsforwarder/MainActivity.kt
package com.smsforwarder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.smsforwarder.adapter.StepsAdapter
import com.smsforwarder.utils.PrefManager  // ✅ 关键：添加这行导入

class MainActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)

        viewPager.adapter = StepsAdapter(this)
        viewPager.isUserInputEnabled = false

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = "步骤 ${position + 1}"
        }.attach()

        // ✅ 现在可以正确访问 PrefManager
        if (PrefManager.isConfigComplete(this)) {
            android.util.Log.d("MainActivity", "配置已完成，直接启动服务")
            startSmsService()
        } else {
            android.util.Log.d("MainActivity", "配置未完成，显示向导")
        }
    }

    fun nextStep() {
        if (viewPager.currentItem < 2) {
            viewPager.currentItem += 1
        } else {
            android.util.Log.d("MainActivity", "向导完成，启动服务")
            PrefManager.setConfigComplete(this, true)  // ✅ 确保标记完成
            startSmsService()
            finish()
        }
    }

    private fun startSmsService() {
        val intent = Intent(this, SmsForwarderService::class.java)
        startForegroundService(intent)
    }
}