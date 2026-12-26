package com.andy.notivault

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat

class PermissionActivity : AppCompatActivity() {

    private lateinit var tvNoti: TextView
    private lateinit var tvAuto: TextView
    private lateinit var tvBg: TextView
    private lateinit var tvSaver: TextView
    private lateinit var tvOpt: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        tvNoti = findViewById(R.id.tvStatusNoti)
        tvAuto = findViewById(R.id.tvStatusAutostart)
        tvBg = findViewById(R.id.tvStatusBackground)
        tvSaver = findViewById(R.id.tvStatusSaver)
        tvOpt = findViewById(R.id.tvStatusOpt)

        val prefs = getSharedPreferences("perm_prefs", Context.MODE_PRIVATE)

        findViewById<LinearLayout>(R.id.rowNotiAccess).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<LinearLayout>(R.id.rowAutostart).setOnClickListener {
            prefs.edit().putBoolean("autostart_clicked", true).apply()
            try {
                // Mở thẳng trang Autostart trên Xiaomi/Redmi/MIUI
                val intent = Intent().apply {
                    component = ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity"
                    )
                }
                startActivity(intent)
            } catch (_: Exception) {
                openAppDetails()
            }
        }

        findViewById<LinearLayout>(R.id.rowBackground).setOnClickListener {
            openAppDetails()
        }

        findViewById<LinearLayout>(R.id.rowBatterySaver).setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
            } catch (_: Exception) {
                openAppDetails()
            }
        }

        findViewById<LinearLayout>(R.id.rowBatteryOpt).setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            } catch (_: Exception) {
                openAppDetails()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatuses()
    }

    private fun openAppDetails() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    private fun refreshStatuses() {
        val enabledColor = Color.parseColor("#2E7D32")
        val disabledColor = Color.parseColor("#D32F2F")

        // 1. Check Notification Access thật
        val notiEnabled = NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)
        tvNoti.text = if (notiEnabled) "✓ Đã kích hoạt (Enabled)" else "✗ Chưa kích hoạt - Nhấn để bật"
        tvNoti.setTextColor(if (notiEnabled) enabledColor else disabledColor)

        // 2. Check Battery Optimization thật (cùng áp dụng cho Run in background & Battery Saver)
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val ignoringOpt = pm.isIgnoringBatteryOptimizations(packageName)

        tvOpt.text = if (ignoringOpt) "✓ Đã kích hoạt - Không hạn chế (Enabled)" else "✗ Chưa tắt tối ưu pin - Nhấn để mở"
        tvOpt.setTextColor(if (ignoringOpt) enabledColor else disabledColor)

        tvBg.text = if (ignoringOpt) "✓ Đã kích hoạt (Enabled)" else "✗ Chưa bật không hạn chế - Nhấn để mở"
        tvBg.setTextColor(if (ignoringOpt) enabledColor else disabledColor)

        tvSaver.text = if (ignoringOpt) "✓ Đã kích hoạt (No restrictions)" else "✗ Nhấn để chỉnh về Không hạn chế"
        tvSaver.setTextColor(if (ignoringOpt) enabledColor else disabledColor)

        // 3. Autostart (Android không cho đọc trực tiếp trạng thái, tự ghi nhận sau khi người dùng mở cài đặt)
        val prefs = getSharedPreferences("perm_prefs", Context.MODE_PRIVATE)
        val autoDone = prefs.getBoolean("autostart_clicked", false)
        tvAuto.text = if (autoDone) "✓ Đã mở cấu hình (Enabled)" else "✗ Chưa kích hoạt - Nhấn để mở Autostart"
        tvAuto.setTextColor(if (autoDone) enabledColor else disabledColor)
    }
}
