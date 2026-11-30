package ir.tala18.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gold_records")
data class GoldRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val time: String,
    val priceToman: Long,
    val source: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
