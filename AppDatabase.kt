package ir.tala18.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(context, "tala18.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE gold_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "price INTEGER NOT NULL, " +
                "note TEXT NOT NULL DEFAULT '', " +
                "created_at INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun dao() = GoldDao(writableDatabase)
}
