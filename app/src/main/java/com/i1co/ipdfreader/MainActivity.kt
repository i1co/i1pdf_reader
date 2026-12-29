package com.i1co.ipdfreader

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var history: PdfHistory
    private lateinit var adapter: HistoryAdapter
    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) openPdf(uri, 0) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        history = PdfHistory(this)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(12))
            setBackgroundColor(0xFFF5F7FA.toInt())
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        header.addView(ImageView(this).apply { setImageResource(R.mipmap.ic_launcher); scaleType = ImageView.ScaleType.FIT_CENTER }, LinearLayout.LayoutParams(dp(56), dp(56)))
        val title = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        title.addView(TextView(this).apply { text = "IPDF reader"; textSize = 23f; setTextColor(0xFF172B4D.toInt()); setTypeface(null, 1) })
        title.addView(TextView(this).apply { text = "Trình đọc PDF cá nhân"; textSize = 13f; setTextColor(0xFF68778D.toInt()) })
        header.addView(title); root.addView(header)
        root.addView(Button(this).apply { text = "＋   MỞ TỆP PDF"; isAllCaps = false; setOnClickListener { picker.launch(arrayOf("application/pdf")) } }, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(22); bottomMargin = dp(20) })
        val section = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        section.addView(TextView(this).apply { text = "Đã mở gần đây"; textSize = 18f; setTextColor(0xFF172B4D.toInt()); setTypeface(null, 1) }, LinearLayout.LayoutParams(0, -2, 1f))
        section.addView(TextView(this).apply { text = "XÓA LỊCH SỬ"; textSize = 11f; setTextColor(0xFF0A3D7A.toInt()); setOnClickListener { history.clear(); refresh() } })
        root.addView(section)
        val list = RecyclerView(this).apply { layoutManager = LinearLayoutManager(this@MainActivity) }
        root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
        adapter = HistoryAdapter { e -> openPdf(Uri.parse(e.uri), e.page) }; list.adapter = adapter

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safe = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(dp(20) + safe.left, dp(18) + safe.top, dp(20) + safe.right, dp(12) + safe.bottom)
            insets
        }
        setContentView(root)
        ViewCompat.requestApplyInsets(root)
        refresh()
    }

    private fun refresh() { adapter.submit(history.all()) }

    private fun openPdf(uri: Uri, page: Int) {
        try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
        val name = queryName(uri)
        history.save(uri.toString(), name, page)
        startActivity(Intent(this, ReaderActivity::class.java).putExtra("uri", uri.toString()).putExtra("name", name).putExtra("page", page))
        refresh()
    }

    private fun queryName(uri: Uri): String {
        var name = "Tài liệu PDF"
        try { contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) name = it.getString(0) ?: name } } catch (_: Exception) { }
        return name
    }

    override fun onResume() { super.onResume(); if (::adapter.isInitialized) refresh() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private inner class HistoryAdapter(val click: (PdfEntry) -> Unit) : RecyclerView.Adapter<RowHolder>() {
        private var data: List<PdfEntry> = emptyList()
        fun submit(items: List<PdfEntry>) { data = items; notifyDataSetChanged() }
        override fun getItemCount() = data.size
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RowHolder {
            val card = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(13), dp(15), dp(13))
                background = android.graphics.drawable.GradientDrawable().apply { setColor(-1); cornerRadius = dp(12).toFloat() }
            }
            return RowHolder(card)
        }
        override fun onBindViewHolder(holder: RowHolder, position: Int) {
            val e = data[position]
            val card = holder.itemView as LinearLayout
            card.removeAllViews()
            card.addView(TextView(this@MainActivity).apply {
                text = "▤  ${e.name}"; textSize = 15f; setTextColor(0xFF172B4D.toInt()); setTypeface(null, 1); maxLines = 2
            })
            val date = if (e.openedAt > 0) DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(e.openedAt)) else ""
            card.addView(TextView(this@MainActivity).apply {
                text = if (e.page > 0) "Trang ${e.page + 1}  •  $date" else "Đã mở  •  $date"
                textSize = 12f; setTextColor(0xFF68778D.toInt()); setPadding(0, dp(7), 0, 0)
            })
            card.setOnClickListener { click(e) }
            card.layoutParams = RecyclerView.LayoutParams(-1, -2).apply { bottomMargin = dp(10) }
        }
    }
    private class RowHolder(v: View) : RecyclerView.ViewHolder(v)
}
