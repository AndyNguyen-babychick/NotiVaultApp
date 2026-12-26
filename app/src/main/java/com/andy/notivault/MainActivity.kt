package com.andy.notivault

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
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

    // Tab Apps
    data class InstalledAppRow(val name: String, val pkg: String, val source: String)
    private var allInstalledApps: List<InstalledAppRow> = emptyList()
    private var filteredInstalledApps: List<InstalledAppRow> = emptyList()
    private val selectedRefreshPkgs = mutableSetOf<String>()
    private lateinit var refreshAdapter: BaseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        DailySnapshotReceiver.scheduleDaily(this)
        ContextCompat.startForegroundService(this, Intent(this, KeepAliveService::class.java))

        setupTabs()
        setupHistoryTab()
        setupAppsTab()
    }

    private fun setupTabs() {
        val tabHistory = findViewById<Button>(R.id.tabHistory)
        val tabApps = findViewById<Button>(R.id.tabApps)
        val containerHistory = findViewById<LinearLayout>(R.id.containerHistory)
        val containerApps = findViewById<LinearLayout>(R.id.containerApps)

        tabHistory.setOnClickListener {
            containerHistory.visibility = View.VISIBLE
            containerApps.visibility = View.GONE
            tabHistory.setBackgroundColor(Color.parseColor("#2196F3"))
            tabHistory.setTextColor(Color.WHITE)
            tabApps.setBackgroundColor(Color.parseColor("#1976D2"))
            tabApps.setTextColor(Color.parseColor("#BBDEFB"))
        }

        tabApps.setOnClickListener {
            containerHistory.visibility = View.GONE
            containerApps.visibility = View.VISIBLE
            tabApps.setBackgroundColor(Color.parseColor("#2196F3"))
            tabApps.setTextColor(Color.WHITE)
            tabHistory.setBackgroundColor(Color.parseColor("#1976D2"))
            tabHistory.setTextColor(Color.parseColor("#BBDEFB"))
            if (allInstalledApps.isEmpty()) loadInstalledApps()
        }
    }

    private fun setupHistoryTab() {
        etSearch = findViewById(R.id.etSearch)
        listView = findViewById(R.id.lvNotifications)
        adapter = NotificationAdapter(this, emptyList())
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            if (position in filteredItems.indices) {
                openNotificationSource(filteredItems[position])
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

    private fun setupAppsTab() {
        val swEnable = findViewById<Switch>(R.id.swRefreshEnable)
        val sbInterval = findViewById<SeekBar>(R.id.sbInterval)
        val tvInterval = findViewById<TextView>(R.id.tvIntervalLabel)
        val swDnd = findViewById<Switch>(R.id.swDndEnable)
        val btnStart = findViewById<Button>(R.id.btnDndStart)
        val btnEnd = findViewById<Button>(R.id.btnDndEnd)
        val etSearchApps = findViewById<EditText>(R.id.etSearchApps)
        val lvApps = findViewById<ListView>(R.id.lvRefreshApps)

        selectedRefreshPkgs.clear()
        selectedRefreshPkgs.addAll(AppRefreshPrefs.getSelectedPackages(this))

        swEnable.isChecked = AppRefreshPrefs.isEnabled(this)
        val initMin = AppRefreshPrefs.getIntervalMin(this)
        sbInterval.progress = initMin - 5
        tvInterval.text = "Chu kỳ làm mới: $initMin phút"

        swDnd.isChecked = AppRefreshPrefs.isDndEnabled(this)
        val (sh, sm) = AppRefreshPrefs.getDndStart(this)
        val (eh, em) = AppRefreshPrefs.getDndEnd(this)
        btnStart.text = String.format("Từ: %02d:%02d", sh, sm)
        btnEnd.text = String.format("Đến: %02d:%02d", eh, em)

        sbInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                tvInterval.text = "Chu kỳ làm mới: ${progress + 5} phút"
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        btnStart.setOnClickListener {
            val (h, m) = AppRefreshPrefs.getDndStart(this)
            TimePickerDialog(this, { _, nh, nm ->
                AppRefreshPrefs.setDndStart(this, nh, nm)
                btnStart.text = String.format("Từ: %02d:%02d", nh, nm)
            }, h, m, true).show()
        }

        btnEnd.setOnClickListener {
            val (h, m) = AppRefreshPrefs.getDndEnd(this)
            TimePickerDialog(this, { _, nh, nm ->
                AppRefreshPrefs.setDndEnd(this, nh, nm)
                btnEnd.text = String.format("Đến: %02d:%02d", nh, nm)
            }, h, m, true).show()
        }

        findViewById<Button>(R.id.btnSaveRefresh).setOnClickListener {
            val min = sbInterval.progress + 5
            AppRefreshPrefs.setEnabled(this, swEnable.isChecked)
            AppRefreshPrefs.setIntervalMin(this, min)
            AppRefreshPrefs.setDndEnabled(this, swDnd.isChecked)
            AppRefreshPrefs.setSelectedPackages(this, selectedRefreshPkgs)
            if (swEnable.isChecked) {
                BackgroundRefreshReceiver.scheduleNext(this)
                Toast.makeText(this, "Đã lưu: làm mới ${selectedRefreshPkgs.size} app mỗi $min phút", Toast.LENGTH_LONG).show()
            } else {
                BackgroundRefreshReceiver.cancel(this)
                Toast.makeText(this, "Đã lưu và tạm tắt tự động làm mới", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnRefreshNow).setOnClickListener {
            if (AppRefreshPrefs.isInDndWindow(this)) {
                Toast.makeText(this, "Đang trong giờ Đừng làm phiền (DND)", Toast.LENGTH_SHORT).show()
            } else {
                val n = BackgroundRefreshReceiver.performRefresh(this)
                Toast.makeText(this, "Đã gửi tín hiệu làm mới $n app đã chọn", Toast.LENGTH_SHORT).show()
            }
        }

        refreshAdapter = object : BaseAdapter() {
            override fun getCount(): Int = filteredInstalledApps.size
            override fun getItem(position: Int) = filteredInstalledApps[position]
            override fun getItemId(position: Int): Long = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val view = convertView ?: LayoutInflater.from(this@MainActivity)
                    .inflate(R.layout.item_refresh_app, parent, false)
                val row = filteredInstalledApps[position]
                val iv = view.findViewById<ImageView>(R.id.ivRefreshIcon)
                val tvName = view.findViewById<TextView>(R.id.tvRefreshAppName)
                val tvSrc = view.findViewById<TextView>(R.id.tvRefreshSource)
                val cb = view.findViewById<CheckBox>(R.id.cbRefreshSelect)

                tvName.text = row.name
                tvSrc.text = row.source
                tvSrc.setTextColor(if (row.source == "CH Play") Color.parseColor("#2E7D32") else Color.parseColor("#E65100"))
                cb.isChecked = selectedRefreshPkgs.contains(row.pkg)
                try {
                    iv.setImageDrawable(packageManager.getApplicationIcon(row.pkg))
                } catch (_: Exception) {
                    iv.setImageResource(R.drawable.ic_launcher_custom)
                }
                return view
            }
        }
        lvApps.adapter = refreshAdapter

        val sortAndFilterApps = { query: String ->
            val q = query.trim().lowercase()
            val matched = if (q.isEmpty()) allInstalledApps
            else allInstalledApps.filter { it.name.lowercase().contains(q) || it.source.lowercase().contains(q) }
            // Đẩy các app đã tick chọn lên đầu danh sách
            filteredInstalledApps = matched.sortedWith(
                compareByDescending<InstalledAppRow> { selectedRefreshPkgs.contains(it.pkg) }
                    .thenBy { it.name.lowercase() }
            )
            refreshAdapter.notifyDataSetChanged()
        }

        lvApps.setOnItemClickListener { _, _, position, _ ->
            val pkg = filteredInstalledApps[position].pkg
            if (selectedRefreshPkgs.contains(pkg)) {
                selectedRefreshPkgs.remove(pkg)
            } else {
                selectedRefreshPkgs.add(pkg)
            }
            sortAndFilterApps(etSearchApps.text?.toString() ?: "")
        }

        etSearchApps.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                sortAndFilterApps(s?.toString() ?: "")
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    @Suppress("DEPRECATION")
    private fun loadInstalledApps() {
        val pm = packageManager
        allInstalledApps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }
            .map {
                val installer = try { pm.getInstallerPackageName(it.packageName) } catch (_: Exception) { null }
                val src = if (installer == "com.android.vending") "CH Play" else "APK"
                InstalledAppRow(pm.getApplicationLabel(it).toString(), it.packageName, src)
            }
            .sortedBy { it.name.lowercase() }
        filteredInstalledApps = allInstalledApps.sortedWith(
            compareByDescending<InstalledAppRow> { selectedRefreshPkgs.contains(it.pkg) }
                .thenBy { it.name.lowercase() }
        )
        refreshAdapter.notifyDataSetChanged()
    }

    private fun openNotificationSource(item: NotiItem) {
        val pi = IntentCache.get(item.timestamp, item.packageName)
        if (pi != null) {
            try {
                pi.send()
                return
            } catch (_: Exception) {}
        }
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
