package com.andy.notivault

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

        // Nhấn vào lịch sử thông báo -> mở đúng tin nhắn đó hoặc mở ứng dụng gốc
        listView.setOnItemClickListener { _, _, position, _ ->
            if (position in filteredItems.indices) {
                val item = filteredItems[position]
                openNotificationSource(item)
            }
        }

        val openPerm = {
            startActivity(Intent(this, PermissionActivity::class.java))
        }
        findViewById<ImageButton>(R.id.btnPermissions).setOnClickListener { openPerm() }

        findViewById<ImageButton>(R.id.btnRefresh).setOnClickListener {
            reloadData()
            Toast.makeText(this, "Đã làm mới danh sách", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageButton>(R.id.btnMenu).setOnClickListener { v ->
            val popup = PopupMenu(this, v)
            popup.menu.add("Xuất Excel (CSV)")
            popup.menu.add("Chọn App theo dõi (Tiết kiệm pin)")
            popup.menu.add("Lọc theo App")
            popup.menu.add("Lọc theo Ngày")
            popup.menu.add("Cấp quyền & Chạy ngầm")
            popup.setOnMenuItemClickListener { item ->
                when (item.title.toString()) {
                    "Xuất Excel (CSV)" -> exportExcel()
                    "Chọn App theo dõi (Tiết kiệm pin)" -> showWhitelistDialog()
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

    private fun openNotificationSource(item: NotiItem) {
        // Ưu tiên 1: Mở thẳng đoạn chat qua PendingIntent đã lưu trong phiên
        val pi = IntentCache.get(item.timestamp, item.packageName)
        if (pi != null) {
            try {
                pi.send()
                return
            } catch (_: Exception) {}
        }
        // Ưu tiên 2: Mở ứng dụng gốc
        val launchIntent = packageManager.getLaunchIntentForPackage(item.packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "Không thể mở ứng dụng ${item.appName}", Toast.LENGTH_SHORT).show()
        }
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
        val distinctPairs = allItems
            .distinctBy { it.appName }
            .sortedBy { it.appName.lowercase() }
            .map { it.appName to it.packageName }

        val entries = listOf("Tất cả App" to "") + distinctPairs

        val dialogAdapter = object : BaseAdapter() {
            override fun getCount(): Int = entries.size
            override fun getItem(position: Int) = entries[position]
            override fun getItemId(position: Int): Long = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val view = convertView ?: LayoutInflater.from(this@MainActivity)
                    .inflate(R.layout.item_app_filter, parent, false)
                val (name, pkg) = entries[position]
                val iv = view.findViewById<ImageView>(R.id.ivFilterIcon)
                val tv = view.findViewById<TextView>(R.id.tvFilterName)
                tv.text = name
                if (pkg.isEmpty()) {
                    iv.setImageResource(R.drawable.ic_launcher_custom)
                } else {
                    try {
                        iv.setImageDrawable(packageManager.getApplicationIcon(pkg))
                    } catch (_: Exception) {
                        iv.setImageResource(R.drawable.ic_launcher_custom)
                    }
                }
                return view
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Lọc theo ứng dụng")
            .setAdapter(dialogAdapter) { _, which ->
                selectedApp = entries[which].first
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

    private fun showWhitelistDialog() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val names = apps.map { pm.getApplicationLabel(it).toString() }.toTypedArray()
        val pkgs = apps.map { it.packageName }
        val selected = AppFilterPrefs.getSelectedPackages(this).toMutableSet()
        val checked = pkgs.map { selected.contains(it) }.toBooleanArray()

        AlertDialog.Builder(this)
            .setTitle("Chỉ theo dõi các App đã chọn")
            .setMultiChoiceItems(names, checked) { _, which, isChecked ->
                if (isChecked) selected.add(pkgs[which]) else selected.remove(pkgs[which])
            }
            .setPositiveButton("Bật lọc & Lưu") { _, _ ->
                AppFilterPrefs.setSelectedPackages(this, selected)
                AppFilterPrefs.setWhitelistEnabled(this, selected.isNotEmpty())
                val msg = if (selected.isEmpty()) "Đã tắt lọc (theo dõi tất cả)"
                else "Chỉ theo dõi ${selected.size} app đã chọn"
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }
            .setNeutralButton("Theo dõi tất cả") { _, _ ->
                AppFilterPrefs.setWhitelistEnabled(this, false)
                Toast.makeText(this, "Đã chuyển sang theo dõi tất cả app", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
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
