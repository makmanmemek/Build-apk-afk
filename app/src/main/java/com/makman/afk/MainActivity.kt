package com.makman.afk

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 14, 29)
    private val panel = Color.rgb(18, 29, 51)
    private val blue = Color.rgb(65, 151, 255)
    private val muted = Color.rgb(166, 184, 211)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(30))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { addView(content) }

        content.addView(label("RENU CLOUD", 29f, Color.WHITE, true), lp(-1, dp(46)))
        content.addView(label("YOUR ANDROID, IN THE CLOUD", 11f, blue, true), lp(-1, dp(28)))

        val hero = card()
        hero.addView(label("CLOUD PHONE", 12f, muted, true), lp(-1, dp(28)))
        hero.addView(label("Perangkat virtual kamu", 21f, Color.WHITE, true), lp(-1, dp(42)))
        val status = label("●  BELUM TERHUBUNG", 12f, Color.rgb(255, 197, 91), true)
        hero.addView(status, lp(-1, dp(34)))
        hero.addView(label("Server Android virtual belum dikonfigurasi. Hubungkan layanan cloud terlebih dahulu untuk mulai menggunakan perangkat virtual.", 14f, muted, false).apply {
            gravity = Gravity.START
        }, lp(-1, dp(82)))
        val connect = Button(this).apply {
            text = "PENGATURAN KONEKSI"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener {
                Toast.makeText(this@MainActivity, "Server cloud belum disiapkan. Aplikasi belum dapat menjalankan Android virtual.", Toast.LENGTH_LONG).show()
            }
        }
        hero.addView(connect, lp(-1, dp(52)))
        content.addView(hero, lp(-1, -2).apply { topMargin = dp(22) })

        content.addView(label("FITUR RENU CLOUD", 17f, Color.WHITE, true), lp(-1, dp(52)).apply { topMargin = dp(18) })
        content.addView(feature("▣", "Remote Android", "Akses perangkat Android virtual dari HP kamu."))
        content.addView(feature("◷", "Manajemen sesi", "Lihat status dan durasi sesi cloud."))
        content.addView(feature("⇄", "Koneksi jarak jauh", "Streaming layar dan kontrol manual saat server tersedia."))

        content.addView(label("INFORMASI", 15f, Color.WHITE, true), lp(-1, dp(42)).apply { topMargin = dp(18) })
        content.addView(label("Ini adalah versi awal antarmuka RENU CLOUD. Fitur cloud phone sungguhan memerlukan server Android virtual, akun layanan, dan koneksi streaming. Belum ada perangkat cloud yang berjalan pada versi ini.", 12f, muted, false).apply {
            gravity = Gravity.START
        }, lp(-1, -2))
        setContentView(scroll)
    }

    private fun feature(symbol: String, title: String, desc: String): LinearLayout {
        val box = card()
        box.orientation = LinearLayout.HORIZONTAL
        box.gravity = Gravity.CENTER_VERTICAL
        val icon = label(symbol, 25f, blue, true)
        box.addView(icon, LinearLayout.LayoutParams(dp(48), dp(54)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(label(title, 15f, Color.WHITE, true), lp(-1, dp(27)))
        texts.addView(label(desc, 12f, muted, false).apply { gravity = Gravity.START }, lp(-1, -2))
        box.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        return box
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        setBackgroundColor(panel)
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
}
