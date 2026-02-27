package com.lin.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

/**
 * 调用 lin_project/auth_api.py 的验证码与登录接口。
 * 若 [API_BASE] 为空，则由 LoginActivity 走本地模拟逻辑。
 */
object AuthApi {

    /** 后端 API 根地址。为空则不请求网络，使用本地模拟。
     * 启用后端时改为：模拟器用 http://10.0.2.2:5000 ，真机用 http://<电脑IP>:5000
     */
    const val API_BASE = "http://10.0.2.2:5000"

    fun isApiEnabled(): Boolean = API_BASE.isNotBlank()

    fun sendCode(phone: String): ApiResult {
        if (API_BASE.isBlank()) return ApiResult(false, "未配置后端")
        return post("$API_BASE/api/send_code", """{"phone":"$phone"}""")
    }

    fun login(phone: String, code: String): ApiResult {
        if (API_BASE.isBlank()) return ApiResult(false, "未配置后端")
        return post("$API_BASE/api/login", """{"phone":"$phone","code":"$code"}""")
    }

    private fun post(urlString: String, body: String): ApiResult {
        return try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.doOutput = true
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { it.write(body) }
            val code = conn.responseCode
            val response = if (code in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { it.readText() }
            } else {
                BufferedReader(InputStreamReader(conn.errorStream, StandardCharsets.UTF_8)).use { it.readText() }
            }
            val json = JSONObject(response)
            val ok = json.optBoolean("ok", false)
            val msg = json.optString("msg", if (ok) "成功" else "请求失败")
            ApiResult(ok, msg)
        } catch (e: Exception) {
            ApiResult(false, "网络错误: ${e.message}")
        }
    }

    data class ApiResult(val ok: Boolean, val msg: String)
}
