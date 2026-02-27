package com.lin.app

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lin.app.databinding.ActivityLoginBinding
import java.util.regex.Pattern

/**
 * 登录界面：手机号 + 验证码登录
 * 后续可在此项目上扩展：RFID 识别、与后端/数据库绑定
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var countDownTimer: CountDownTimer? = null

    companion object {
        private const val CODE_LENGTH = 6
        private const val COUNTDOWN_MS = 60_000L
        private const val TICK_MS = 1_000L
        private val PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGetCode.setOnClickListener { requestCode() }
        binding.btnLogin.setOnClickListener { doLogin() }
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }

    private fun requestCode() {
        val phone = binding.etPhone.text?.toString()?.trim() ?: ""
        if (phone.isEmpty()) {
            Toast.makeText(this, getString(R.string.phone_empty), Toast.LENGTH_SHORT).show()
            return
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            Toast.makeText(this, getString(R.string.phone_invalid), Toast.LENGTH_SHORT).show()
            return
        }

        if (AuthApi.isApiEnabled()) {
            binding.btnGetCode.isEnabled = false
            Thread {
                val result = AuthApi.sendCode(phone)
                runOnUiThread {
                    binding.btnGetCode.isEnabled = true
                    Toast.makeText(this, result.msg, Toast.LENGTH_SHORT).show()
                    if (result.ok) startGetCodeCountDown()
                }
            }.start()
        } else {
            Toast.makeText(this, getString(R.string.code_sent), Toast.LENGTH_SHORT).show()
            startGetCodeCountDown()
        }
    }

    private fun startGetCodeCountDown() {
        binding.btnGetCode.isEnabled = false
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(COUNTDOWN_MS, TICK_MS) {
            override fun onTick(millisUntilFinished: Long) {
                binding.btnGetCode.text = "${millisUntilFinished / 1000}s"
            }
            override fun onFinish() {
                binding.btnGetCode.isEnabled = true
                binding.btnGetCode.text = getString(R.string.get_code)
            }
        }.start()
    }

    private fun doLogin() {
        val phone = binding.etPhone.text?.toString()?.trim() ?: ""
        val code = binding.etCode.text?.toString()?.trim() ?: ""

        if (phone.isEmpty()) {
            Toast.makeText(this, getString(R.string.phone_empty), Toast.LENGTH_SHORT).show()
            return
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            Toast.makeText(this, getString(R.string.phone_invalid), Toast.LENGTH_SHORT).show()
            return
        }
        if (code.isEmpty()) {
            Toast.makeText(this, getString(R.string.code_empty), Toast.LENGTH_SHORT).show()
            return
        }

        if (AuthApi.isApiEnabled()) {
            binding.btnLogin.isEnabled = false
            Thread {
                val result = AuthApi.login(phone, code)
                runOnUiThread {
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(this, result.msg, Toast.LENGTH_SHORT).show()
                    if (result.ok) {
                        // 跳转到主界面
                        val intent = Intent(this, MainActivity::class.java).apply {
                            putExtra("phone", phone)
                        }
                        startActivity(intent)
                        finish() // 关闭登录界面
                    }
                }
            }.start()
        } else {
            if (code.length == CODE_LENGTH) {
                Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show()
                // 跳转到主界面
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("phone", phone)
                }
                startActivity(intent)
                finish() // 关闭登录界面
            } else {
                Toast.makeText(this, getString(R.string.login_fail), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
