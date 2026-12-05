package com.ndadiscipline.tracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ndadiscipline.tracker.data.local.dao.InspectionDao
import com.ndadiscipline.tracker.data.local.dao.RuleDao
import com.ndadiscipline.tracker.data.local.entity.CorrectionHistoryEntity
import com.ndadiscipline.tracker.data.local.entity.DailyInspectionEntity
import com.ndadiscipline.tracker.data.local.entity.InspectionEntryEntity
import com.ndadiscipline.tracker.data.local.entity.RuleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RuleEntity::class,
        DailyInspectionEntity::class,
        InspectionEntryEntity::class,
        CorrectionHistoryEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ruleDao(): RuleDao
    abstract fun inspectionDao(): InspectionDao

    companion object {
        private const val DATABASE_NAME = "nda_discipline_tracker.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context, applicationScope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext, applicationScope).also {
                    INSTANCE = it
                }
            }
        }

        private fun buildDatabase(
            context: Context,
            applicationScope: CoroutineScope
        ): AppDatabase {
            lateinit var dbInstance: AppDatabase
            dbInstance = Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        applicationScope.launch(Dispatchers.IO) {
                            val ruleDao = dbInstance.ruleDao()
                            if (ruleDao.countAllRules() == 0) {
                                ruleDao.insertRules(DefaultRulesSeed.createDefaultRules())
                            }
                        }
                    }
                })
                .build()
            return dbInstance
        }
    }
}
