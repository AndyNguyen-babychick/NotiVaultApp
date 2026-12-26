cd ~/Desktop/"Github project"/notification.report/NotiVaultApp

mkdir -p app/src/main/res/drawable
mkdir -p app/src/main/res/layout
mkdir -p app/src/main/java/com/andy/notivault

# 1. App Icon & các icon nền tròn
cat << 'EOF' > app/src/main/res/drawable/ic_launcher_custom.xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#2196F3"
        android:pathData="M54,4a50,50 0 1,0 0,100a50,50 0 1,0 0,-100z" />
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M54,28c-14.36,0 -26,11.64 -26,26c0,6.12 2.12,11.74 5.66,16.18L30,78l9.14,-3.14C43.54,77.96 48.62,80 54,80c14.36,0 26,-11.64 26,-26S68.36,28 54,28z" />
    <path
        android:fillColor="#2196F3"
        android:pathData="M54,38c-6.63,0 -12,5.37 -12,12v9l-4,4v2h32v-2l-4,-4v-9c0,-6.63 -5.37,-12 -12,-12zM54,70c2.21,0 4,-1.79 4,-4h-8c0,2.21 1.79,4 4,4z" />
</vector>
EOF

cat << 'EOF' > app/src/main/res/drawable/bg_circle_blue.xml
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#2196F3" />
</shape>
EOF

cat << 'EOF' > app/src/main/res/drawable/bg_circle_green.xml
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#66BB6A" />
</shape>
EOF

cat << 'EOF' > app/src/main/res/drawable/ic_history_small.xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M13,3c-4.97,0 -9,4.03 -9,9H1l3.89,3.89 0.07,0.14L9,12H6c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zm-1,5v5l4.28,2.54 0.72,-1.21 -3.5,-2.08V8H12z"/>
</vector>
EOF

# 2. AndroidManifest.xml (gắn icon mới + quyền chạy ngầm + PermissionActivity)
cat << 'EOF' > app/src/main/AndroidManifest.xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />

    <application
        android:allowBackup="true"
        android:icon="@drawable/ic_launcher_custom"
        android:roundIcon="@drawable/ic_launcher_custom"
        android:label="NotiVault History"
        android:theme="@style/Theme.MaterialComponents.DayNight.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".PermissionActivity"
            android:exported="false" />

        <service
            android:name=".NotiListenerService"
            android:label="NotiVault Listener"
            android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE"
            android:exported="true">
            <intent-filter>
                <action android:name="android.service.notification.NotificationListenerService" />
            </intent-filter>
        </service>

        <service
            android:name=".KeepAliveService"
            android:foregroundServiceType="specialUse"
            android:exported="false" />

        <receiver android:name=".DailySnapshotReceiver" android:exported="false" />
    </application>
</manifest>
EOF

# 3. Layouts mới
cat << 'EOF' > app/src/main/res/layout/item_notification.xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:gravity="center_vertical"
    android:paddingHorizontal="14dp"
    android:paddingVertical="12dp"
    android:background="#FFFFFF">

    <ImageView
        android:id="@+id/ivAppIcon"
        android:layout_width="46dp"
        android:layout_height="46dp"
        android:scaleType="fitCenter"
        android:src="@drawable/ic_launcher_custom" />

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:orientation="vertical"
        android:layout_marginHorizontal="14dp">

        <TextView
            android:id="@+id/tvAppName"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="App Name"
            android:textColor="#212121"
            android:textSize="17sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/tvTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Tiêu đề"
            android:textColor="#555555"
            android:textSize="14sp"
            android:layout_marginTop="1dp" />

        <TextView
            android:id="@+id/tvText"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Nội dung thông báo"
            android:textColor="#666666"
            android:textSize="14sp"
            android:layout_marginTop="1dp" />

        <TextView
            android:id="@+id/tvExactTime"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="Dec 26, 2026 16:07:39"
            android:textColor="#888888"
            android:textSize="12sp"
            android:layout_marginTop="3dp" />

        <TextView
            android:id="@+id/tvRelativeTime"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="19 minutes ago"
            android:textColor="#2196F3"
            android:textSize="12sp"
            android:textStyle="bold" />
    </LinearLayout>

    <ImageButton
        android:id="@+id/btnInfo"
        android:layout_width="32dp"
        android:layout_height="32dp"
        android:background="?attr/selectableItemBackgroundBorderless"
        android:src="@android:drawable/ic_dialog_info"
        android:tint="#111111"
        android:contentDescription="Info" />
</LinearLayout>
EOF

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
            android:text="Notification Histor..."
            android:textColor="#FFFFFF"
            android:textSize="20sp"
            android:textStyle="bold" />

        <ImageButton
            android:id="@+id/btnHelp"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:src="@android:drawable/ic_menu_help"
            android:tint="#FFFFFF"
            android:contentDescription="Help" />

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
    </LinearLayout>

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:paddingHorizontal="24dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:gravity="center_horizontal">

            <ImageView
                android:layout_width="64dp"
                android:layout_height="64dp"
                android:src="@android:drawable/ic_menu_manage"
                android:tint="#FFFFFF"
                android:layout_marginTop="12dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="What to do if the app does not work"
                android:textColor="#FFFFFF"
                android:textSize="20sp"
                android:textStyle="bold"
                android:gravity="center"
                android:layout_marginTop="18dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="On some devices you may need to enable additional permissions or disable certain restrictions:"
                android:textColor="#E3F2FD"
                android:textSize="15sp"
                android:gravity="center"
                android:layout_marginTop="10dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="- Autostart (Enabled)\n- Run in background (Enabled)\n- Battery Saver (No restrictions)\n- Adaptive Battery (Off)\n- Battery Optimization (Off)"
                android:textColor="#FFFFFF"
                android:textSize="16sp"
                android:gravity="center"
                android:lineSpacingExtra="4dp"
                android:layout_marginTop="20dp" />

            <Button
                android:id="@+id/btnOpenNotiAccess"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Bật quyền đọc thông báo (Notification Access)"
                android:backgroundTint="#FFFFFF"
                android:textColor="#2196F3"
                android:layout_marginTop="24dp" />

            <Button
                android:id="@+id/btnOpenBattery"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Tắt tối ưu pin (Battery Optimization)"
                android:backgroundTint="#1976D2"
                android:textColor="#FFFFFF"
                android:layout_marginTop="8dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Other issues"
                android:textColor="#FFFFFF"
                android:textSize="17sp"
                android:textStyle="bold"
                android:gravity="center"
                android:layout_marginTop="24dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Some apps (Speed Booster, Cache Cleaner, RAM Cleaner, Antivirus, Battery Saver...) may kill running services to free up resources. Whitelist this app if you are using one of these apps."
                android:textColor="#E3F2FD"
                android:textSize="14sp"
                android:gravity="center"
                android:layout_marginTop="8dp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Enable all permissions and disable any restrictions"
                android:textColor="#FFFFFF"
                android:textStyle="bold"
                android:textSize="14sp"
                android:gravity="center"
                android:layout_marginTop="12dp"
                android:layout_marginBottom="20dp" />
        </LinearLayout>
    </ScrollView>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="64dp"
        android:background="#FFFFFF"
        android:gravity="center_vertical"
        android:paddingHorizontal="16dp"
        android:orientation="horizontal">

        <ImageView
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:src="@drawable/ic_launcher_custom" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical"
            android:layout_marginStart="12dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Notification History Log"
                android:textColor="#212121"
                android:textSize="15sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="CHECK"
                android:textColor="#757575"
                android:textSize="13sp" />
        </LinearLayout>
    </LinearLayout>
</LinearLayout>
EOF

# 4. Kotlin code mới (PermissionActivity, NotificationAdapter, MainActivity)
cat << 'EOF' > app/src/main/java/com/andy/notivault/PermissionActivity.kt
package com.andy.notivault

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class PermissionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnOpenNotiAccess).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<Button>(R.id.btnOpenBattery).setOnClickListener {
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }
    }
}
EOF

cat << 'EOF' > app/src/main/java/com/andy/notivault/NotificationAdapter.kt
package com.andy.notivault

import android.app.AlertDialog
import android.content.Context
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class NotificationAdapter(
    private val context: Context,
    private var items: List<NotiItem>
) : BaseAdapter() {

    private val exactFmt = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.US)

    fun updateData(newItems: List<NotiItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): NotiItem = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_notification, parent, false)

        val item = items[position]
        val ivIcon = view.findViewById<ImageView>(R.id.ivAppIcon)
        val tvAppName = view.findViewById<TextView>(R.id.tvAppName)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvText = view.findViewById<TextView>(R.id.tvText)
        val tvExactTime = view.findViewById<TextView>(R.id.tvExactTime)
        val tvRelativeTime = view.findViewById<TextView>(R.id.tvRelativeTime)
        val btnInfo = view.findViewById<ImageButton>(R.id.btnInfo)

        try {
            val icon = context.packageManager.getApplicationIcon(item.packageName)
            ivIcon.setImageDrawable(icon)
        } catch (_: Exception) {
            ivIcon.setImageResource(R.drawable.ic_launcher_custom)
        }

        tvAppName.text = item.appName
        tvTitle.text = item.title
        tvTitle.visibility = if (item.title.isBlank()) View.GONE else View.VISIBLE
        tvText.text = item.text
        tvText.visibility = if (item.text.isBlank()) View.GONE else View.VISIBLE

        tvExactTime.text = exactFmt.format(Date(item.timestamp))
        tvRelativeTime.text = DateUtils.getRelativeTimeSpanString(
            item.timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        )

        btnInfo.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle(item.appName)
                .setMessage("Package: ${item.packageName}\nThời gian: ${exactFmt.format(Date(item.timestamp))}\n\nTiêu đề: ${item.title}\n\nNội dung:\n${item.text}")
                .setPositiveButton("Đóng", null)
                .show()
        }

        return view
    }
}
EOF

cat << 'EOF' > app/src/main/java/com/andy/notivault/MainActivity.kt
package com.andy.notivault

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var allItems: List<NotiItem> = emptyList()
    private var filteredItems: List<NotiItem> = emptyList()
    private var selectedApp: String = "Tất cả App"
    private var selectedDate: String = "Tất cả ngày"

    private lateinit var etSearch: EditText
    private lateinit var listView: ListView
    private lateinit var adapter: NotificationAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        DailySnapshotReceiver.scheduleDaily(this)
        ContextCompat.startForegroundService(this, Intent(this, KeepAliveService::class.java))

        etSearch = findViewById(R.id.etSearch)
        listView = findViewById(R.id.lvNotifications)
        adapter = NotificationAdapter(this, emptyList())
        listView.adapter = adapter

        val openPerm = {
            startActivity(Intent(this, PermissionActivity::class.java))
        }
        findViewById<ImageButton>(R.id.btnHelp).setOnClickListener { openPerm() }
        findViewById<ImageButton>(R.id.btnPermissions).setOnClickListener { openPerm() }

        findViewById<ImageButton>(R.id.btnRefresh).setOnClickListener {
            reloadData()
            Toast.makeText(this, "Đã làm mới danh sách", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageButton>(R.id.btnMenu).setOnClickListener { v ->
            val popup = PopupMenu(this, v)
            popup.menu.add("Xuất Excel (CSV)")
            popup.menu.add("Lọc theo App")
            popup.menu.add("Lọc theo Ngày")
            popup.menu.add("Cấp quyền & Chạy ngầm")
            popup.setOnMenuItemClickListener { item ->
                when (item.title.toString()) {
                    "Xuất Excel (CSV)" -> exportExcel()
                    "Lọc theo App" -> showAppFilterDialog()
                    "Lọc theo Ngày" -> showDateFilterDialog()
                    "Cấp quyền & Chạy ngầm" -> openPerm()
                }
                true
            }
            popup.show()
        }

        findViewById<ImageButton>(R.id.btnClearSearch).setOnClickListener {
            etSearch.setText("")
            selectedApp = "Tất cả App"
            selectedDate = "Tất cả ngày"
            applyFilters()
        }

        findViewById<ImageButton>(R.id.btnSearchBlue).setOnClickListener { applyFilters() }
        findViewById<ImageButton>(R.id.btnFilterGreen).setOnClickListener { showAppFilterDialog() }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun onResume() {
        super.onResume()
        reloadData()
    }

    private fun reloadData() {
        allItems = StorageManager.loadAllNotifications(this)
        applyFilters()
    }

    private fun applyFilters() {
        val keyword = etSearch.text.toString().trim().lowercase()
        filteredItems = allItems.filter { item ->
            val matchApp = selectedApp == "Tất cả App" || item.appName == selectedApp
            val matchDate = selectedDate == "Tất cả ngày" || item.dateStr == selectedDate
            val matchKey = keyword.isEmpty() ||
                    item.title.lowercase().contains(keyword) ||
                    item.text.lowercase().contains(keyword) ||
                    item.appName.lowercase().contains(keyword)
            matchApp && matchDate && matchKey
        }
        adapter.updateData(filteredItems)
    }

    private fun showAppFilterDialog() {
        val apps = (listOf("Tất cả App") + allItems.map { it.appName }.distinct().sorted()).toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Lọc theo ứng dụng")
            .setItems(apps) { _, which ->
                selectedApp = apps[which]
                applyFilters()
            }
            .show()
    }

    private fun showDateFilterDialog() {
        val dates = (listOf("Tất cả ngày") + allItems.map { it.dateStr }.distinct().sortedDescending()).toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Lọc theo ngày (Tối đa 30 ngày)")
            .setItems(dates) { _, which ->
                selectedDate = dates[which]
                applyFilters()
            }
            .show()
    }

    private fun exportExcel() {
        try {
            val file = StorageManager.exportToExcelCsv(this, filteredItems)
            Toast.makeText(this, "Đã xuất: Downloads/NotiVault/${file.name}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi xuất file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
EOF

git add .
git commit -m "apply new blue UI, custom app icon, app logos and permission screen"
git push