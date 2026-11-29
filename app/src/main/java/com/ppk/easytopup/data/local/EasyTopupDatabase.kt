package com.ppk.easytopup.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ppk.easytopup.feature.auth.data.local.LocalUserDao
import com.ppk.easytopup.feature.auth.data.local.LocalUserEntity
import com.ppk.easytopup.feature.topup.data.local.dao.IspDao
import com.ppk.easytopup.feature.topup.data.local.dao.IspPrefixDao
import com.ppk.easytopup.feature.topup.data.local.dao.TopupPlanDao
import com.ppk.easytopup.feature.topup.data.local.entity.IspEntity
import com.ppk.easytopup.feature.topup.data.local.entity.IspPrefixEntity
import com.ppk.easytopup.feature.topup.data.local.entity.TopupPlanEntity
import com.ppk.easytopup.shared.trnx.data.local.dao.TrnxHistoryDao
import com.ppk.easytopup.shared.trnx.data.local.entity.TrnxHistoryEntity

@Database(
    entities = [
        IspEntity::class,
        TopupPlanEntity::class,
        IspPrefixEntity::class,
        TrnxHistoryEntity::class,
        LocalUserEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class EasyTopupDatabase : RoomDatabase() {
    abstract fun ispDao(): IspDao
    abstract fun topupPlanDao(): TopupPlanDao
    abstract fun ispPrefixDao(): IspPrefixDao
    abstract fun trnxHistoryDao(): TrnxHistoryDao
    abstract fun localUserDao(): LocalUserDao

    companion object {
        const val NAME = "easytopup.db"
    }
}
