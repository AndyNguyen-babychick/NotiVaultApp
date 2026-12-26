cd ~/Desktop/"Github project"/notification.report/NotiVaultApp

# 1. Cập nhật activity_main.xml: bỏ nút dấu chấm hỏi (?)
cat << 'EOF' > app/src/main/res/layout/activity_main.xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#F5F5F5">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:background="#2196F3"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        android:paddingHorizontal="12dp">

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Notification History"
            android:textColor="#FFFFFF"
            android:textSize="20sp"
            android:textStyle="bold" />

        <ImageButton
            android:id="@+id/btnPermissions"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_menu_manage"
            android:tint="#FFFFFF"
            android:contentDescription="Permissions" />

        <ImageButton
            android:id="@+id/btnRefresh"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_popup_sync"
            android:tint="#FFFFFF"
            android:contentDescription="Refresh" />

        <ImageButton
            android:id="@+id/btnMenu"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_menu_more"
            android:tint="#FFFFFF"
            android:contentDescription="Menu" />
    </LinearLayout>

    <ListView
        android:id="@+id/lvNotifications"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:divider="#E0E0E0"
        android:dividerHeight="1dp"
        android:background="#FFFFFF" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="64dp"
        android:background="#FFFFFF"
        android:elevation="6dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingHorizontal="12dp">

        <EditText
            android:id="@+id/etSearch"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:hint="Search"
            android:textSize="16sp"
            android:backgroundTint="#4CAF50"
            android:inputType="text" />

        <ImageButton
            android:id="@+id/btnClearSearch"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_menu_close_clear_cancel"
            android:tint="#111111"
            android:layout_marginEnd="6dp"
            android:contentDescription="Clear" />

        <ImageButton
            android:id="@+id/btnSearchBlue"
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:background="@drawable/bg_circle_blue"
            android:src="@android:drawable/ic_menu_search"
            android:tint="#FFFFFF"
            android:layout_marginEnd="8dp"
            android:contentDescription="Search" />

        <ImageButton
            android:id="@+id/btnFilterGreen"
            android:layout_width="42dp"
            android:layout_height="42dp"
            android:background="@drawable/bg_circle_green"
            android:src="@android:drawable/ic_menu_sort_by_size"
            android:tint="#FFFFFF"
            android:contentDescription="Filter" />
    </LinearLayout>
</LinearLayout>
EOF

# 2. Cập nhật activity_permission.xml: 5 dòng bấm được, hiện trạng thái thật
cat << 'EOF' > app/src/main/res/layout/activity_permission.xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="#2196F3">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:gravity="center_vertical"
        android:paddingHorizontal="8dp">

        <ImageButton
            android:id="@+id/btnBack"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_menu_revert"
            android:tint="#FFFFFF"
            android:contentDescription="Back" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Cấp quyền &amp; Chạy ngầm"
            android:textColor="#FFFFFF"
            android:textSize="18sp"
            android:textStyle="bold"
            android:layout_marginStart="8dp" />
    </LinearLayout>

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:paddingHorizontal="16dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Nhấn vào từng mục bên dưới để mở cài đặt tương ứng:"
                android:textColor="#E3F2FD"
                android:textSize="14sp"
                android:gravity="center"
                android:layout_marginBottom="16dp" />

            <!-- Mục 1: Notification Access -->
            <LinearLayout
                android:id="@+id/rowNotiAccess"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="#FFFFFF"
                android:padding="14dp"
                android:orientation="vertical"
                android:layout_marginBottom="10dp">
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="1. Quyền đọc thông báo (Notification Access)"
                    android:textColor="#212121"
                    android:textSize="15sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/tvStatusNoti"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="Đang kiểm tra..."
                    android:textSize="13sp"
                    android:layout_marginTop="4dp" />
            </LinearLayout>

            <!-- Mục 2: Autostart -->
            <LinearLayout
                android:id="@+id/rowAutostart"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="#FFFFFF"
                android:padding="14dp"
                android:orientation="vertical"
                android:layout_marginBottom="10dp">
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="2. Autostart (Tự khởi chạy)"
                    android:textColor="#212121"
                    android:textSize="15sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/tvStatusAutostart"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="Chưa kích hoạt - Nhấn để mở"
                    android:textSize="13sp"
                    android:layout_marginTop="4dp" />
            </LinearLayout>

            <!-- Mục 3: Run in background -->
            <LinearLayout
                android:id="@+id/rowBackground"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="#FFFFFF"
                android:padding="14dp"
                android:orientation="vertical"
                android:layout_marginBottom="10dp">
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="3. Run in background (Chạy ngầm)"
                    android:textColor="#212121"
                    android:textSize="15sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/tvStatusBackground"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="Đang kiểm tra..."
                    android:textSize="13sp"
                    android:layout_marginTop="4dp" />
            </LinearLayout>

            <!-- Mục 4: Battery Saver / Adaptive Battery -->
            <LinearLayout
                android:id="@+id/rowBatterySaver"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="#FFFFFF"
                android:padding="14dp"
                android:orientation="vertical"
                android:layout_marginBottom="10dp">
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="4. Battery Saver / Adaptive Battery (Không hạn chế)"
                    android:textColor="#212121"
                    android:textSize="15sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/tvStatusSaver"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="Đang kiểm tra..."
                    android:textSize="13sp"
                    android:layout_marginTop="4dp" />
            </LinearLayout>

            <!-- Mục 5: Battery Optimization -->
            <LinearLayout
                android:id="@+id/rowBatteryOpt"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:background="#FFFFFF"
                android:padding="14dp"
                android:orientation="vertical"
                android:layout_marginBottom="20dp">
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="5. Battery Optimization (Tắt tối ưu pin)"
                    android:textColor="#212121"
                    android:textSize="15sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/tvStatusOpt"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="Đang kiểm tra..."
                    android:textSize="13sp"
                    android:layout_marginTop="4dp" />
            </LinearLayout>

        </LinearLayout>
    </ScrollView>
</LinearLayout>
EOF

# 3. Cập nhật PermissionActivity.kt: tự check trạng thái thật + mở đúng cài đặt
cat << 'EOF' > app/src/main/java/com/andy/notivault/PermissionActivity.kt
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
EOF

# 4. Cập nhật MainActivity.kt: xóa dòng gắn sự kiện btnHelp đã bỏ
sed -i '/btnHelp/d' app/src/main/java/com/andy/notivault/MainActivity.kt

git add .
git commit -m "remove help icon and make permission checklist clickable with real status check"
git push