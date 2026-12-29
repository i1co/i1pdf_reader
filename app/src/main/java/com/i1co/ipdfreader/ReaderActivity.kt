package com.i1co.ipdfreader

import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.github.barteksc.pdfviewer.PDFView
import com.github.barteksc.pdfviewer.listener.OnPageChangeListener

class ReaderActivity : AppCompatActivity(), OnPageChangeListener {
    private lateinit var pdf: PDFView
    private lateinit var pageLabel: TextView
    private lateinit var history: PdfHistory
    private var documentUri = ""
    private var documentName = "PDF"
    private var currentPage = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); history = PdfHistory(this)
        documentUri = intent.getStringExtra("uri") ?: run { finish(); return }
        documentName = intent.getStringExtra("name") ?: "PDF"; currentPage = intent.getIntExtra("page", 0)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFFE9EDF2.toInt()) }
        val bar = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(12, 4, 12, 4); setBackgroundColor(0xFF0A3D7A.toInt()) }
        bar.addView(ImageButton(this).apply { setImageResource(android.R.drawable.ic_media_previous); setBackgroundColor(0x00000000); setOnClickListener { finish() } }, LinearLayout.LayoutParams(48, 48))
        bar.addView(TextView(this).apply { text = documentName; textSize = 15f; maxLines = 1; setTextColor(-1) }, LinearLayout.LayoutParams(0, -2, 1f))
        pageLabel = TextView(this).apply { textSize = 13f; setTextColor(-1) }; bar.addView(pageLabel)
        root.addView(bar); pdf = PDFView(this, null); root.addView(pdf, LinearLayout.LayoutParams(-1, 0, 1f)); setContentView(root)
        pdf.fromUri(Uri.parse(documentUri)).defaultPage(currentPage).enableSwipe(true).swipeHorizontal(false).enableDoubletap(true).enableAnnotationRendering(true).onPageChange(this).onLoad { count -> pageLabel.text = "${currentPage + 1} / $count" }.onError { Toast.makeText(this, "Không thể đọc tệp PDF", Toast.LENGTH_LONG).show(); finish() }.load()
    }
    override fun onPageChanged(page: Int, pageCount: Int) { currentPage = page; if (::pageLabel.isInitialized) pageLabel.text = "${page + 1} / $pageCount"; history.save(documentUri, documentName, page) }
    override fun onPause() { if (::history.isInitialized && documentUri.isNotEmpty()) history.save(documentUri, documentName, currentPage); super.onPause() }
}
