package com.makman.afk

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var startedAt = 0L
    private var accumulated = 0L
    private lateinit var timer: TextView
    private lateinit var status: TextView
    private lateinit var startButton: Button
    private val tick = object : Runnable {
        override fun run() { if (running) { timer.text = formatTime(accumulated + SystemClock.elapsedRealtime() - startedAt); handler.postDelayed(this, 500) } }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.setBackgroundColor(Color.rgb(8,13,25))
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER_HORIZONTAL; setPadding(dp(24),dp(38),dp(24),dp(24)) }
        root.addView(text("MAKMAN AFK",29f,Color.WHITE,true),params(-1,-2))
        val subtitle=text("ROBLOX SESSION MONITOR",12f,Color.rgb(83,216,251),true); subtitle.letterSpacing=.14f; root.addView(subtitle,params(-1,dp(34)))
        val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(18),dp(28),dp(18),dp(28)); setBackgroundColor(Color.rgb(17,27,46)) }
        panel.addView(text("DURASI PEMANTAUAN",12f,Color.LTGRAY,true),params(-1,dp(30)))
        timer=text("00:00:00",42f,Color.rgb(83,216,251),true); panel.addView(timer,params(-1,dp(72)))
        status=text("Belum dimulai",14f,Color.WHITE,false); panel.addView(status,params(-1,dp(36)))
        root.addView(panel,params(-1,dp(210)).apply{topMargin=dp(35)})
        startButton=button("MULAI MONITORING"); root.addView(startButton,params(-1,dp(54)).apply{topMargin=dp(28)}); startButton.setOnClickListener{toggle()}
        val reset=button("RESET TIMER"); root.addView(reset,params(-1,dp(50)).apply{topMargin=dp(12)}); reset.setOnClickListener { running=false; handler.removeCallbacks(tick); accumulated=0L; timer.text="00:00:00"; status.text="Timer direset"; startButton.text="MULAI MONITORING" }
        val note=text("Catatan: aplikasi ini hanya menghitung durasi pemantauan. Aplikasi tidak menggerakkan karakter, menekan tombol otomatis, atau mencegah Roblox melakukan AFK kick. Agar sesi Roblox berjalan, biarkan Roblox tetap terbuka dan ikuti aturan game.",13f,Color.rgb(177,190,211),false); note.gravity=Gravity.CENTER; note.setPadding(dp(4),dp(26),dp(4),0); root.addView(note,params(-1,-2))
        setContentView(root)
    }
    private fun toggle() { if(!running){running=true;startedAt=SystemClock.elapsedRealtime();status.text="Monitoring berjalan";startButton.text="JEDA MONITORING";handler.post(tick)}else{accumulated+=SystemClock.elapsedRealtime()-startedAt;running=false;handler.removeCallbacks(tick);timer.text=formatTime(accumulated);status.text="Monitoring dijeda";startButton.text="LANJUTKAN MONITORING"} }
    override fun onDestroy(){handler.removeCallbacks(tick);super.onDestroy()}
    private fun formatTime(ms:Long):String { val s=ms/1000; return String.format(Locale.US,"%02d:%02d:%02d",s/3600,(s%3600)/60,s%60) }
    private fun text(v:String,size:Float,color:Int,bold:Boolean)=TextView(this).apply{text=v;textSize=size;setTextColor(color);gravity=Gravity.CENTER;if(bold)setTypeface(typeface,Typeface.BOLD)}
    private fun button(v:String)=Button(this).apply{text=v;textSize=13f;setTextColor(Color.WHITE);isAllCaps=false;setBackgroundColor(Color.rgb(25,111,157))}
    private fun params(w:Int,h:Int)=LinearLayout.LayoutParams(w,h)
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}
