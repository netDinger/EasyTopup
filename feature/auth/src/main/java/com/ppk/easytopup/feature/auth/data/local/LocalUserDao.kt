package com.ppk.easytopup.feature.auth.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LocalUserDao {
    @Query("SELECT * FROM local_users WHERE phone_number = :phoneNumber LIMIT 1")
    suspend fun findByPhone(phoneNumber: String): LocalUserEntity?

    @Query("SELECT * FROM local_users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: LocalUserEntity)
}
