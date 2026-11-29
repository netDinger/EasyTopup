package com.ppk.easytopup.shared.trnx.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ppk.easytopup.shared.trnx.data.local.entity.TrnxHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Every query is scoped by [TrnxHistoryEntity.userId]. Filter semantics mirror
 * `public.list_my_trnx` on the backend (including optional status filter).
 */
@Dao
interface TrnxHistoryDao {
    @Query(
        """
        SELECT * FROM trnx_history
        WHERE user_id = :userId
        ORDER BY created_at DESC
        LIMIT :limit
        """,
    )
    fun observeNewest(userId: String, limit: Int): Flow<List<TrnxHistoryEntity>>

    @Query(
        """
        SELECT * FROM trnx_history
        WHERE user_id = :userId
          AND (:search = '' OR phone_number LIKE '%' || :search || '%' OR id LIKE '%' || :search || '%')
          AND (:filterByIsp = 0 OR isp_code IN (:ispCodes))
          AND (:filterByStatus = 0 OR status IN (:statuses))
          AND created_at >= :fromMillis AND created_at < :toMillis
        ORDER BY created_at DESC, id DESC
        LIMIT :limit
        """,
    )
    fun observeNewestFirst(
        userId: String,
        search: String,
        filterByIsp: Boolean,
        ispCodes: List<String>,
        filterByStatus: Boolean,
        statuses: List<String>,
        fromMillis: Long,
        toMillis: Long,
        limit: Int,
    ): Flow<List<TrnxHistoryEntity>>

    @Query(
        """
        SELECT * FROM trnx_history
        WHERE user_id = :userId
          AND (:search = '' OR phone_number LIKE '%' || :search || '%' OR id LIKE '%' || :search || '%')
          AND (:filterByIsp = 0 OR isp_code IN (:ispCodes))
          AND (:filterByStatus = 0 OR status IN (:statuses))
          AND created_at >= :fromMillis AND created_at < :toMillis
        ORDER BY created_at ASC, id ASC
        LIMIT :limit
        """,
    )
    fun observeOldestFirst(
        userId: String,
        search: String,
        filterByIsp: Boolean,
        ispCodes: List<String>,
        filterByStatus: Boolean,
        statuses: List<String>,
        fromMillis: Long,
        toMillis: Long,
        limit: Int,
    ): Flow<List<TrnxHistoryEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM trnx_history
        WHERE user_id = :userId
          AND (:search = '' OR phone_number LIKE '%' || :search || '%' OR id LIKE '%' || :search || '%')
          AND (:filterByIsp = 0 OR isp_code IN (:ispCodes))
          AND (:filterByStatus = 0 OR status IN (:statuses))
          AND created_at >= :fromMillis AND created_at < :toMillis
        """,
    )
    fun observeCount(
        userId: String,
        search: String,
        filterByIsp: Boolean,
        ispCodes: List<String>,
        filterByStatus: Boolean,
        statuses: List<String>,
        fromMillis: Long,
        toMillis: Long,
    ): Flow<Int>

    @Query(
        """
        SELECT * FROM trnx_history
        WHERE user_id = :userId AND id = :id
        LIMIT 1
        """,
    )
    fun observeById(userId: String, id: String): Flow<TrnxHistoryEntity?>

    @Query(
        """
        SELECT COUNT(*) FROM trnx_history
        WHERE user_id = :userId AND status IN ('PENDING', 'FAILED')
        """,
    )
    suspend fun countNonSuccess(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TrnxHistoryEntity>)

    @Query("DELETE FROM trnx_history")
    suspend fun clearAll()

    @Query("DELETE FROM trnx_history WHERE status = 'FAILED'")
    suspend fun deleteFailed()
}
