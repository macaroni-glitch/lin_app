package com.lin.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lin.app.databinding.ActivityMainBinding

/**
 * 主界面
 * 参考 PROJECT_DESIGN.md 第 3.2 节
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 显示当前登录用户（可从 SharedPreferences 或 Intent 获取）
        val phone = intent.getStringExtra("phone") ?: "用户"
        binding.tvWelcomeUser.text = getString(R.string.welcome_user_format, phone)

        binding.btnStartScan.setOnClickListener {
            // 跳转到 RFID 扫描界面
            startActivity(Intent(this, RfidScanActivity::class.java))
        }
    }
}
