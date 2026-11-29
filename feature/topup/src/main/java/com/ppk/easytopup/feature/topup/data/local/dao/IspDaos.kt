package com.ppk.easytopup.feature.topup.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ppk.easytopup.feature.topup.data.local.entity.IspEntity
import com.ppk.easytopup.feature.topup.data.local.entity.IspPrefixEntity
import com.ppk.easytopup.feature.topup.data.local.entity.IspWithPlans
import com.ppk.easytopup.feature.topup.data.local.entity.TopupPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IspDao {
    @Query("SELECT * FROM isp ORDER BY sort_order")
    fun observeAll(): Flow<List<IspEntity>>

    @Transaction
    @Query("SELECT * FROM isp ORDER BY sort_order ASC, code ASC")
    fun observeWithPlans(): Flow<List<IspWithPlans>>

    @Query("SELECT COUNT(*) FROM isp")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<IspEntity>)

    @Insert
    suspend fun insertAll(items: List<IspEntity>)

    @Query("DELETE FROM isp")
    suspend fun deleteAll()
}

@Dao
interface TopupPlanDao {
    @Query("SELECT * FROM topup_plans WHERE isp_code = :ispCode ORDER BY sort_order")
    fun observeByIsp(ispCode: String): Flow<List<TopupPlanEntity>>

    @Query("SELECT * FROM topup_plans ORDER BY sort_order")
    fun observeAll(): Flow<List<TopupPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TopupPlanEntity>)

    @Insert
    suspend fun insertAll(items: List<TopupPlanEntity>)

    @Query("DELETE FROM topup_plans")
    suspend fun deleteAll()
}

@Dao
interface IspPrefixDao {
    @Query("SELECT * FROM isp_prefixes")
    fun observeAll(): Flow<List<IspPrefixEntity>>

    @Query("SELECT * FROM isp_prefixes ORDER BY prefix ASC")
    suspend fun getAll(): List<IspPrefixEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<IspPrefixEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<IspPrefixEntity>)

    @Query("DELETE FROM isp_prefixes")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<IspPrefixEntity>) {
        deleteAll()
        insertAll(items)
    }
}
