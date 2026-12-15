package com.renu.cloud

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val projectUrl = "https://fpawfrehnjdeftqsbwyc.supabase.co"
    private val publishableKey = "sb_publishable_9tuxyCk8m-Tf9sZe9lxD8w_PiNjbaEH"
    private val executor = Executors.newSingleThreadExecutor()
    private val prefs by lazy { getSharedPreferences("renu_session", MODE_PRIVATE) }
    private val bg = Color.rgb(8, 14, 29)
    private val panel = Color.rgb(18, 29, 51)
    private val blue = Color.rgb(65, 151, 255)
    private val muted = Color.rgb(166, 184, 211)
    private lateinit var root: LinearLayout
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var message: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        if (prefs.getString("access_token", null) != null) showDashboard() else showAuth()
    }

    private fun base(): ScrollView {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(30))
            setBackgroundColor(bg)
        }
        return ScrollView(this).apply { addView(root) }
    }

    private fun heading() {
        root.addView(label("RENU CLOUD", 29f, Color.WHITE, true), lp(-1, dp(48)))
        root.addView(label("YOUR ANDROID, IN THE CLOUD", 11f, blue, true), lp(-1, dp(28)))
    }

    private fun showAuth() {
        val scroll = base()
        heading()
        val card = card()
        card.addView(label("Masuk ke akun", 22f, Color.WHITE, true), lp(-1, dp(48)))
        card.addView(label("Buat akun atau masuk untuk melihat dashboard RENU CLOUD.", 13f, muted, false), lp(-1, dp(48)))
        emailInput = EditText(this).apply {
            hint = "Email"
            setSingleLine(true)
            inputType = 33
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            setPadding(dp(12), 0, dp(12), 0)
        }
        passwordInput = EditText(this).apply {
            hint = "Password"
            setSingleLine(true)
            inputType = 129
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            setPadding(dp(12), 0, dp(12), 0)
        }
        card.addView(emailInput, lp(-1, dp(54)).apply { bottomMargin = dp(12) })
        card.addView(passwordInput, lp(-1, dp(54)).apply { bottomMargin = dp(16) })
        card.addView(actionButton("MASUK") { authenticate(false) }, lp(-1, dp(52)).apply { bottomMargin = dp(10) })
        card.addView(actionButton("BUAT AKUN") { authenticate(true) }, lp(-1, dp(52)))
        message = label("", 12f, muted, false)
        card.addView(message, lp(-1, dp(70)))
        root.addView(card, lp(-1, -2).apply { topMargin = dp(24) })
        root.addView(label("Gunakan email dan password milikmu sendiri. Jangan bagikan password kepada siapa pun.", 12f, muted, false), lp(-1, -2).apply { topMargin = dp(18) })
        setContentView(scroll)
    }

    private fun authenticate(signUp: Boolean) {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()
        if (!email.contains("@") || password.length < 6) {
            message.text = "Masukkan email yang valid dan password minimal 6 karakter."
            return
        }
        message.text = "Menghubungkan ke RENU CLOUD..."
        executor.execute {
            try {
                val endpoint = if (signUp) "/auth/v1/signup" else "/auth/v1/token?grant_type=password"
                val response = request("POST", endpoint, JSONObject().put("email", email).put("password", password))
                val token = response.optString("access_token")
                if (token.isNotBlank()) {
                    prefs.edit()
                        .putString("access_token", token)
                        .putString("refresh_token", response.optString("refresh_token"))
                        .putString("user_email", email)
                        .apply()
                    runOnUiThread { showDashboard() }
                } else {
                    val note = if (signUp) "Akun dibuat. Jika verifikasi email aktif, cek kotak masuk lalu kembali untuk masuk." else response.optString("msg", response.optString("message", "Login belum berhasil."))
                    runOnUiThread { message.text = note }
                }
            } catch (e: Exception) {
                runOnUiThread { message.text = "Koneksi gagal: ${e.message ?: "periksa internet"}" }
            }
        }
    }

    private fun showDashboard() {
        val scroll = base()
        heading()
        val email = prefs.getString("user_email", "Pengguna RENU CLOUD") ?: "Pengguna RENU CLOUD"
        val account = card()
        account.addView(label("DASHBOARD PENGGUNA", 12f, muted, true), lp(-1, dp(30)))
        account.addView(label(email, 17f, Color.WHITE, true), lp(-1, dp(38)))
        account.addView(label("Akun berhasil terhubung ke Supabase.", 13f, Color.rgb(120, 220, 160), false), lp(-1, dp(30)))
        root.addView(account, lp(-1, -2).apply { topMargin = dp(22) })

        val deviceCard = card()
        deviceCard.addView(label("CLOUD PHONE", 12f, muted, true), lp(-1, dp(30)))
        deviceCard.addView(label("Belum ada perangkat virtual", 20f, Color.WHITE, true), lp(-1, dp(42)))
        deviceCard.addView(label("Pilihan Android 12, 13, dan 14 sudah disiapkan di database. Server Android virtual belum terhubung, jadi perangkat belum bisa dinyalakan atau dikendalikan.", 13f, muted, false), lp(-1, -2))
        root.addView(deviceCard, lp(-1, -2).apply { topMargin = dp(16) })

        val listCard = card()
        listCard.addView(label("PERANGKAT SAYA", 16f, Color.WHITE, true), lp(-1, dp(38)))
        val listText = label("Memuat data perangkat...", 13f, muted, false)
        listCard.addView(listText, lp(-1, -2))
        root.addView(listCard, lp(-1, -2).apply { topMargin = dp(16) })
        root.addView(actionButton("KELUAR") {
            prefs.edit().clear().apply()
            showAuth()
        }, lp(-1, dp(52)).apply { topMargin = dp(20) })
        setContentView(scroll)
        loadDevices(listText)
    }

    private fun loadDevices(target: TextView) {
        val token = prefs.getString("access_token", null) ?: return
        executor.execute {
            try {
                val conn = URL("$projectUrl/rest/v1/renu_cloud_devices?select=device_name,android_version,status&order=created_at.desc").openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.setRequestProperty("apikey", publishableKey)
                conn.setRequestProperty("Authorization", "Bearer $token")
                conn.setRequestProperty("Accept", "application/json")
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                if (code !in 200..299) throw Exception(body)
                val rows = JSONArray(body)
                val text = if (rows.length() == 0) {
                    "Belum ada perangkat terdaftar. Pembuatan perangkat baru menunggu server Android virtual."
                } else {
                    buildString {
                        for (i in 0 until rows.length()) {
                            val item = rows.getJSONObject(i)
                            append("• ${item.optString("device_name")} — Android ${item.optString("android_version")} — ${item.optString("status")}\n")
                        }
                    }
                }
                runOnUiThread { target.text = text }
                conn.disconnect()
            } catch (e: Exception) {
                runOnUiThread { target.text = "Belum dapat memuat perangkat. Coba buka ulang dashboard." }
            }
        }
    }

    private fun request(method: String, path: String, body: JSONObject): JSONObject {
        val conn = URL(projectUrl + path).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 15000
        conn.readTimeout = 15000
        conn.doOutput = true
        conn.setRequestProperty("apikey", publishableKey)
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", "application/json")
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = stream.bufferedReader().use { it.readText() }
        conn.disconnect()
        if (code !in 200..299) throw Exception(text)
        return if (text.isBlank()) JSONObject() else JSONObject(text)
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        setBackgroundColor(panel)
    }

    private fun actionButton(text: String, click: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(blue)
        setOnClickListener { click() }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun lp(w: Int, h: Int) = LinearLayout.LayoutParams(w, h)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}
