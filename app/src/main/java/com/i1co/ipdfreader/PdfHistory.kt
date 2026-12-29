package com.i1co.ipdfreader

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PdfEntry(val uri: String, val name: String, val page: Int, val openedAt: Long)

class PdfHistory(context: Context) {
    private val prefs = context.getSharedPreferences("pdf_history", Context.MODE_PRIVATE)
    fun all(): List<PdfEntry> {
        val a = try { JSONArray(prefs.getString("items", "[]")) } catch (_: Exception) { JSONArray() }
        return (0 until a.length()).mapNotNull { i ->
            try { val o = a.getJSONObject(i); PdfEntry(o.getString("uri"), o.getString("name"), o.optInt("page", 0), o.optLong("openedAt")) } catch (_: Exception) { null }
        }.sortedByDescending { it.openedAt }
    }
    fun save(uri: String, name: String, page: Int) {
        val items = (listOf(PdfEntry(uri, name, page.coerceAtLeast(0), System.currentTimeMillis())) + all().filterNot { it.uri == uri }).take(100)
        val a = JSONArray()
        items.forEach { a.put(JSONObject().put("uri", it.uri).put("name", it.name).put("page", it.page).put("openedAt", it.openedAt)) }
        prefs.edit().putString("items", a.toString()).apply()
    }
    fun clear() = prefs.edit().remove("items").apply()
}
