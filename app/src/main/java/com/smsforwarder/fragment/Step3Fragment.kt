package com.smsforwarder.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.smsforwarder.MainActivity
import com.smsforwarder.R
import com.smsforwarder.utils.PrefManager

class Step3Fragment : Fragment() {
    
    private val emailList = mutableListOf<String>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_step3, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val etRecipientEmail = view.findViewById<EditText>(R.id.etRecipientEmail)
        val btnAdd = view.findViewById<Button>(R.id.btnAdd)
        val lvRecipients = view.findViewById<ListView>(R.id.lvRecipients)
        val btnComplete = view.findViewById<Button>(R.id.btnComplete)
        
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, emailList)
        lvRecipients.adapter = adapter
        
        btnAdd.setOnClickListener {
            val email = etRecipientEmail.text.toString().trim()
            if (email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                if (!emailList.contains(email)) {
                    emailList.add(email)
                    adapter.notifyDataSetChanged()
                    etRecipientEmail.text.clear()
                } else {
                    Toast.makeText(requireContext(), "该邮箱已添加", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "请输入有效邮箱", Toast.LENGTH_SHORT).show()
            }
        }
        
        lvRecipients.setOnItemClickListener { _, _, position, _ ->
            emailList.removeAt(position)
            adapter.notifyDataSetChanged()
        }
        
        btnComplete.setOnClickListener {
            if (emailList.isNotEmpty()) {
                PrefManager.setRecipientEmails(requireContext(), emailList)
                PrefManager.setConfigComplete(requireContext(), true) // 保存配置完成状态
                (activity as? MainActivity)?.nextStep()
            } else {
                Toast.makeText(requireContext(), "请至少添加一个收件邮箱", Toast.LENGTH_SHORT).show()
            }
        }
    }
}