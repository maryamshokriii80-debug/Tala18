package ir.tala18.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [GoldRecord::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goldDao(): GoldDao
}
