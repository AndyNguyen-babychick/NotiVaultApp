package com.andy.notivault

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var allItems: List<NotiItem> = emptyList()
    private var filteredItems: List<NotiItem> = emptyList()

    private lateinit var spApp: Spinner
    private lateinit var spDate: Spinner
    private lateinit var etSearch: EditText
    private lateinit var tvCount: TextView
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        DailySnapshotReceiver.scheduleDaily(this)
        val serviceIntent = Intent(this, KeepAliveService::class.java)
        androidx.core.content.ContextCompat.startForegroundService(this, serviceIntent)

        spApp = findViewById(R.id.spAppFilter)
        spDate = findViewById(R.id.spDateFilter)
        etSearch = findViewById(R.id.etSearch)
        tvCount = findViewById(R.id.tvCount)
        listView = findViewById(R.id.lvNotifications)

        findViewById<Button>(R.id.btnPermission).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<Button>(R.id.btnExport).setOnClickListener {
            try {
                val file = StorageManager.exportToExcelCsv(this, filteredItems)
                Toast.makeText(this, "Đã xuất: Downloads/NotiVault/${file.name}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Lỗi xuất file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilters()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        val spinnerListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) = applyFilters()
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        spApp.onItemSelectedListener = spinnerListener
        spDate.onItemSelectedListener = spinnerListener
    }

    override fun onResume() {
        super.onResume()
        reloadData()
    }

    private fun reloadData() {
        allItems = StorageManager.loadAllNotifications(this)

        val apps = listOf("Tất cả App") + allItems.map { it.appName }.distinct().sorted()
        spApp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, apps)

        val dates = listOf("Tất cả ngày") + allItems.map { it.dateStr }.distinct().sortedDescending()
        spDate.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, dates)

        applyFilters()
    }

    private fun applyFilters() {
        val keyword = etSearch.text.toString().trim().lowercase()
        val selectedApp = spApp.selectedItem?.toString() ?: "Tất cả App"
        val selectedDate = spDate.selectedItem?.toString() ?: "Tất cả ngày"

        filteredItems = allItems.filter { item ->
            val matchApp = selectedApp == "Tất cả App" || item.appName == selectedApp
            val matchDate = selectedDate == "Tất cả ngày" || item.dateStr == selectedDate
            val matchKey = keyword.isEmpty() ||
                    item.title.lowercase().contains(keyword) ||
                    item.text.lowercase().contains(keyword) ||
                    item.appName.lowercase().contains(keyword)
            matchApp && matchDate && matchKey
        }

        tvCount.text = "Hiển thị: ${filteredItems.size} / ${allItems.size} thông báo (Tối đa 30 ngày)"

        val displayList = filteredItems.map {
            "[${it.dateStr} ${it.timeStr}] ${it.appName}\n${it.title}: ${it.text}"
        }
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayList)
    }
}
