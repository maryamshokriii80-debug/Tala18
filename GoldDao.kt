package ir.tala18.app

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

class GoldDao(private val db: SQLiteDatabase) {
    fun insert(price: Long, note: String) {
        val values = ContentValues().apply {
            put("price", price)
            put("note", note)
            put("created_at", System.currentTimeMillis())
        }
        db.insertOrThrow("gold_records", null, values)
    }

    fun all(): List<GoldRecord> {
        val result = mutableListOf<GoldRecord>()
        db.query("gold_records", null, null, null, null, null, "created_at DESC").use { c ->
            while (c.moveToNext()) {
                result += GoldRecord(
                    c.getLong(c.getColumnIndexOrThrow("id")),
                    c.getLong(c.getColumnIndexOrThrow("price")),
                    c.getString(c.getColumnIndexOrThrow("note")) ?: "",
                    c.getLong(c.getColumnIndexOrThrow("created_at"))
                )
            }
        }
        return result
    }

    fun delete(id: Long) {
        db.delete("gold_records", "id=?", arrayOf(id.toString()))
    }
}
