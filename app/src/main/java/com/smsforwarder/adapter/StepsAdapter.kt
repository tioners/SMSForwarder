// 文件: app/src/main/java/com/smsforwarder/adapter/StepsAdapter.kt
package com.smsforwarder.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.smsforwarder.fragment.Step1Fragment
import com.smsforwarder.fragment.Step2Fragment
import com.smsforwarder.fragment.Step3Fragment

class StepsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3
    
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> Step1Fragment()
            1 -> Step2Fragment()
            2 -> Step3Fragment()
            else -> throw IllegalArgumentException("Invalid position")
        }
    }
}