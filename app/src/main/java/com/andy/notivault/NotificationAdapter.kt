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
