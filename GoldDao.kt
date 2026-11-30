package ir.tala18.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoldDao {
    @Query("SELECT * FROM gold_records ORDER BY dateIso DESC, time DESC")
    fun observeAll(): Flow<List<GoldRecord>>

    @Query("SELECT * FROM gold_records WHERE dateIso = :date ORDER BY time DESC")
    fun byDate(date: String): Flow<List<GoldRecord>>

    @Query("SELECT * FROM gold_records WHERE id = :id LIMIT 1")
    suspend fun get(id: Long): GoldRecord?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: GoldRecord): Long

    @Update suspend fun update(record: GoldRecord)
    @Delete suspend fun delete(record: GoldRecord)

    @Query("SELECT COUNT(*) FROM gold_records WHERE dateIso=:date AND time=:time AND priceToman=:price")
    suspend fun duplicateCount(date: String, time: String, price: Long): Int
}
