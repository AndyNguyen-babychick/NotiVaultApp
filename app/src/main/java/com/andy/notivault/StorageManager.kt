package com.andy.notivault

import android.content.Context
import android.os.Environment
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class NotiItem(
    val timestamp: Long,
    val dateStr: String,
    val timeStr: String,
    val appName: String,
    val packageName: String,
    val title: String,
    val text: String
)

object StorageManager {
    private const val DIR_NAME = "daily_logs"
    private const val MAX_DAYS = 30
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    private fun getLogDir(context: Context): File {
        val dir = File(context.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun saveNotification(context: Context, pkg: String, appName: String, title: String, text: String) {
        val now = Date()
        val dateStr = dateFmt.format(now)
        val timeStr = timeFmt.format(now)
        val file = File(getLogDir(context), "$dateStr.json")

        val array = if (file.exists()) {
            try { JSONArray(file.readText()) } catch (e: Exception) { JSONArray() }
        } else {
            JSONArray()
        }

        val obj = JSONObject().apply {
            put("timestamp", now.time)
            put("dateStr", dateStr)
            put("timeStr", timeStr)
            put("appName", appName)
            put("packageName", pkg)
            put("title", title)
            put("text", text)
        }
        array.put(obj)
        file.writeText(array.toString())

        // Tự động dọn dẹp file quá 30 ngày
        enforce30DaysLimit(context)
    }

    fun enforce30DaysLimit(context: Context) {
        val dir = getLogDir(context)
        val files = dir.listFiles { f -> f.name.endsWith(".json") }?.sortedBy { it.name } ?: return
        if (files.size > MAX_DAYS) {
            val toDelete = files.size - MAX_DAYS
            for (i in 0 until toDelete) {
                files[i].delete()
            }
        }
    }

    fun loadAllNotifications(context: Context): List<NotiItem> {
        val list = mutableListOf<NotiItem>()
        val files = getLogDir(context).listFiles { f -> f.name.endsWith(".json") }
            ?.sortedByDescending { it.name } ?: return list

        for (file in files) {
            try {
                val arr = JSONArray(file.readText())
                for (i in arr.length() - 1 downTo 0) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        NotiItem(
                            timestamp = o.getLong("timestamp"),
                            dateStr = o.getString("dateStr"),
                            timeStr = o.getString("timeStr"),
                            appName = o.getString("appName"),
                            packageName = o.getString("packageName"),
                            title = o.optString("title", ""),
                            text = o.optString("text", "")
                        )
                    )
                }
            } catch (_: Exception) {}
        }
        return list
    }

    fun exportToExcelCsv(context: Context, items: List<NotiItem>, fileNamePrefix: String = "ThongBao"): File {
        val exportsDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "NotiVault"
        )
        if (!exportsDir.exists()) exportsDir.mkdirs()

        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        val csvFile = File(exportsDir, "${fileNamePrefix}_$stamp.csv")

        val sb = StringBuilder()
        // BOM UTF-8 để Excel mở tiếng Việt không bị lỗi font
        sb.append("\uFEFF")
        sb.append("Ngày,Giờ,Tên App,Package,Tiêu đề,Nội dung\n")

        for (item in items) {
            val row = listOf(
                item.dateStr,
                item.timeStr,
                item.appName,
                item.packageName,
                item.title,
                item.text
            ).joinToString(",") { "\"${it.replace("\"", "\"\"").replace("\n", " ")}\"" }
            sb.append(row).append("\n")
        }

        csvFile.writeText(sb.toString(), Charsets.UTF_8)
        return csvFile
    }

    fun createDailySnapshotCsv(context: Context) {
        val today = dateFmt.format(Date())
        val todayItems = loadAllNotifications(context).filter { it.dateStr == today }
        if (todayItems.isNotEmpty()) {
            val snapshotDir = File(getLogDir(context), "snapshots")
            if (!snapshotDir.exists()) snapshotDir.mkdirs()
            val file = File(snapshotDir, "ChotNgay_$today.csv")
            val sb = StringBuilder("\uFEFFNgày,Giờ,Tên App,Package,Tiêu đề,Nội dung\n")
            for (item in todayItems) {
                val row = listOf(item.dateStr, item.timeStr, item.appName, item.packageName, item.title, item.text)
                    .joinToString(",") { "\"${it.replace("\"", "\"\"").replace("\n", " ")}\"" }
                sb.append(row).append("\n")
            }
            file.writeText(sb.toString(), Charsets.UTF_8)

            // Giữ tối đa 30 file chốt ngày
            val snaps = snapshotDir.listFiles()?.sortedBy { it.name } ?: return
            if (snaps.size > MAX_DAYS) {
                for (i in 0 until snaps.size - MAX_DAYS) snaps[i].delete()
            }
        }
        enforce30DaysLimit(context)
    }
}
