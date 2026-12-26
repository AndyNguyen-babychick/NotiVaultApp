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
