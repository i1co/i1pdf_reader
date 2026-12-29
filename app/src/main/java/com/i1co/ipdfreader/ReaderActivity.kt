package com.i1co.ipdfreader

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.text.TextUtils
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.infomaniak.lib.pdfview.PDFView
import com.infomaniak.lib.pdfview.listener.OnPageChangeListener

class ReaderActivity : AppCompatActivity(), OnPageChangeListener {
    private lateinit var pdf: PDFView
    private lateinit var pageLabel: TextView
    private lateinit var history: PdfHistory
    private var documentUri = ""
    private var documentName = "PDF"
    private var currentPage = 0
    private var pageCount = 0

    private val ink = Color.rgb(25, 37, 50)
    private val toolbarColor = Color.rgb(29, 43, 57)
    private val pageArea = Color.rgb(236, 240, 244)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        history = PdfHistory(this)
        if (!resolveDocumentIntent(intent)) return

        // Android 15+ draws edge-to-edge by default. Keep system bars visible,
        // then inset the app content so the toolbar never overlaps status icons.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ink)
            clipToPadding = false
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(8), 0)
            setBackgroundColor(toolbarColor)
        }

        val backButton = textControl("‹", "Quay lại", 30f).apply {
            setOnClickListener { finish() }
        }
        toolbar.addView(backButton, LinearLayout.LayoutParams(dp(44), dp(54)))

        val title = TextView(this).apply {
            text = documentName
            textSize = 14f
            setTextColor(Color.WHITE)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(8), 0)
            contentDescription = "Tài liệu: $documentName"
        }
        toolbar.addView(title, LinearLayout.LayoutParams(0, dp(54), 1f))

        pageLabel = TextView(this).apply {
            text = "— / —"
            textSize = 12f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(11), dp(8), dp(11), dp(8))
            background = rounded(toolbarColor.lighten(18), dp(8))
            contentDescription = "Chọn trang"
            setOnClickListener { showPageDialog() }
        }
        toolbar.addView(pageLabel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)).apply {
            marginEnd = dp(4)
        })

        val menuButton = textControl("⋮", "Tùy chọn", 25f)
        toolbar.addView(menuButton, LinearLayout.LayoutParams(dp(42), dp(54)))
        menuButton.setOnClickListener { showReaderMenu(menuButton) }
        root.addView(toolbar, LinearLayout.LayoutParams(-1, dp(54)))

        pdf = PDFView(this, null).apply {
            setBackgroundColor(pageArea)
            setMinZoom(1f)
            setMidZoom(1.75f)
            setMaxZoom(4f)
        }
        root.addView(pdf, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(5), dp(10), dp(5))
            setBackgroundColor(toolbarColor)
        }
        val previous = bottomControl("‹  TRANG TRƯỚC") {
            if (pageCount > 0 && currentPage > 0) pdf.jumpTo(currentPage - 1, true)
        }
        val fit = bottomControl("VỪA KHÍT") { pdf.resetZoom() }
        val next = bottomControl("TRANG SAU  ›") {
            if (pageCount > 0 && currentPage < pageCount - 1) pdf.jumpTo(currentPage + 1, true)
        }
        bottomBar.addView(previous, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginEnd = dp(4) })
        bottomBar.addView(fit, LinearLayout.LayoutParams(0, dp(46), 0.82f).apply { marginStart = dp(4); marginEnd = dp(4) })
        bottomBar.addView(next, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginStart = dp(4) })
        root.addView(bottomBar, LinearLayout.LayoutParams(-1, dp(56)))

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, windowInsets ->
            val safe = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            windowInsets
        }
        setContentView(root)
        ViewCompat.requestApplyInsets(root)

        pdf.fromUri(Uri.parse(documentUri))
            .defaultPage(currentPage)
            .enableSwipe(true)
            .swipeHorizontal(false)
            .enableDoubletap(true)
            .enableAnnotationRendering(true)
            .enableTextSelection(true)
            .selectionHandleColor(Color.rgb(91, 151, 218))
            .selectionHighlightColor(Color.argb(88, 91, 151, 218))
            .selectionPopupBackgroundColor(toolbarColor)
            .selectionPopupTextColor(Color.WHITE)
            .selectionPopupText("Sao chép")
            .onSelectionAction { selectedText -> copySelectedText(selectedText) }
            .onPageChange(this)
            .onLoad { count ->
                pageCount = count
                updatePageLabel()
            }
            .onError {
                Toast.makeText(this, "Không thể đọc tệp PDF", Toast.LENGTH_LONG).show()
                finish()
            }
            .load()
    }

    /**
     * Supports both the app's own explicit intent and PDF intents sent by other apps.
     * Incoming content:// documents are copied into private storage so history remains
     * valid even after the sender's temporary URI permission expires.
     */
    private fun resolveDocumentIntent(sourceIntent: Intent): Boolean {
        val ownUri = sourceIntent.getStringExtra("uri")
        if (!ownUri.isNullOrBlank()) {
            documentUri = ownUri
            documentName = sourceIntent.getStringExtra("name") ?: "Tài liệu PDF"
            currentPage = sourceIntent.getIntExtra("page", 0).coerceAtLeast(0)
            return true
        }

        val sourceUri = extractIncomingUri(sourceIntent)
        if (sourceUri == null) {
            Toast.makeText(this, "Không nhận được tệp PDF từ ứng dụng nguồn", Toast.LENGTH_LONG).show()
            finish()
            return false
        }

        documentName = queryDisplayName(sourceUri)
        currentPage = 0
        return try {
            val privateUri = PdfImportStore.copyIntoAppStorage(this, sourceUri)
            documentUri = privateUri.toString()
            history.save(documentUri, documentName, currentPage)
            true
        } catch (error: Exception) {
            Toast.makeText(
                this,
                "Không thể nhập PDF: ${error.localizedMessage ?: "không có quyền đọc tệp"}",
                Toast.LENGTH_LONG
            ).show()
            finish()
            false
        }
    }

    private fun extractIncomingUri(sourceIntent: Intent): Uri? {
        val firstClipUri = sourceIntent.clipData
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.uri

        return when (sourceIntent.action) {
            Intent.ACTION_VIEW -> sourceIntent.data ?: firstClipUri
            Intent.ACTION_SEND -> getSharedUri(sourceIntent) ?: firstClipUri ?: sourceIntent.data
            Intent.ACTION_SEND_MULTIPLE -> getSharedUris(sourceIntent)?.firstOrNull() ?: firstClipUri
            else -> sourceIntent.data ?: firstClipUri
        }
    }

    @Suppress("DEPRECATION")
    private fun getSharedUri(sourceIntent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= 33) {
            sourceIntent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            sourceIntent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
        }
    }

    @Suppress("DEPRECATION")
    private fun getSharedUris(sourceIntent: Intent): ArrayList<Uri>? {
        return if (Build.VERSION.SDK_INT >= 33) {
            sourceIntent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            sourceIntent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
        }
    }

    private fun queryDisplayName(uri: Uri): String {
        var name: String? = null
        try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) name = cursor.getString(0)
            }
        } catch (_: Exception) { }
        return name?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "Tài liệu PDF"
    }

    private fun copySelectedText(selectedText: String) {
        if (selectedText.isEmpty()) {
            Toast.makeText(this, "Không có văn bản để sao chép", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(documentName, selectedText))
        Toast.makeText(this, "Đã sao chép văn bản", Toast.LENGTH_SHORT).show()
    }

    private fun updatePageLabel() {
        if (::pageLabel.isInitialized) {
            val shown = if (pageCount > 0) currentPage + 1 else 0
            pageLabel.text = "$shown / $pageCount"
        }
    }

    private fun showReaderMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, 1, 0, "Đi tới trang")
        menu.menu.add(0, 2, 1, "Thông tin tài liệu")
        menu.menu.add(0, 3, 2, "Chia sẻ PDF")
        menu.menu.add(0, 4, 3, "Đóng tài liệu")
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> showPageDialog()
                2 -> showDocumentInfo()
                3 -> shareDocument()
                4 -> finish()
            }
            true
        }
        menu.show()
    }

    private fun showPageDialog() {
        if (pageCount <= 0) return
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText((currentPage + 1).toString())
            selectAll()
            hint = "Số trang"
            textSize = 18f
        }
        val holder = LinearLayout(this).apply {
            setPadding(dp(24), dp(8), dp(24), 0)
            addView(input, LinearLayout.LayoutParams(-1, dp(52)))
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Đi tới trang")
            .setMessage("Nhập số trang từ 1 đến $pageCount")
            .setView(holder)
            .setNegativeButton("HỦY", null)
            .setPositiveButton("ĐI ĐẾN", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val requested = input.text.toString().toIntOrNull()
                if (requested == null || requested !in 1..pageCount) {
                    input.error = "Nhập số trang từ 1 đến $pageCount"
                } else {
                    pdf.jumpTo(requested - 1, true)
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun showDocumentInfo() {
        val details = buildString {
            append("Tên tệp: $documentName\n")
            append("Số trang: ${if (pageCount > 0) pageCount else "Đang tải"}\n")
            append("Trang hiện tại: ${if (pageCount > 0) currentPage + 1 else "—"}")
        }
        AlertDialog.Builder(this)
            .setTitle("Thông tin tài liệu")
            .setMessage(details)
            .setPositiveButton("ĐÓNG", null)
            .show()
    }

    private fun shareDocument() {
        val uri = Uri.parse(documentUri)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(contentResolver, documentName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(send, "Chia sẻ tài liệu PDF"))
    }

    override fun onPageChanged(page: Int, totalPages: Int) {
        currentPage = page.coerceAtLeast(0)
        pageCount = totalPages
        updatePageLabel()
        history.save(documentUri, documentName, currentPage)
    }

    override fun onPause() {
        if (::history.isInitialized && documentUri.isNotEmpty()) {
            history.save(documentUri, documentName, currentPage)
        }
        super.onPause()
    }

    private fun textControl(label: String, description: String, size: Float): TextView {
        return TextView(this).apply {
            text = label
            textSize = size
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            contentDescription = description
            background = SelectorDrawableCompat.ripple(toolbarColor)
            isClickable = true
            isFocusable = true
        }
    }

    private fun bottomControl(label: String, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 12f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(4), 0, dp(4), 0)
            background = rounded(toolbarColor.lighten(12), dp(9))
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun Int.lighten(amount: Int): Int {
        val r = (Color.red(this) + amount).coerceAtMost(255)
        val g = (Color.green(this) + amount).coerceAtMost(255)
        val b = (Color.blue(this) + amount).coerceAtMost(255)
        return Color.rgb(r, g, b)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
