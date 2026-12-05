package com.ndadiscipline.tracker.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    /**
     * Migration 1 -> 2:
     * Preserves all existing user inspections and rules while adding
     * improvementPoints, editCount, lastEditedAtMillis, isLocked columns
     * and the correction_history audit table.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE daily_inspections ADD COLUMN improvementPoints TEXT NOT NULL DEFAULT ''"
            )
            db.execSQL(
                "ALTER TABLE daily_inspections ADD COLUMN lastEditedAtMillis INTEGER"
            )
            db.execSQL(
                "ALTER TABLE daily_inspections ADD COLUMN editCount INTEGER NOT NULL DEFAULT 0"
            )
            db.execSQL(
                "ALTER TABLE daily_inspections ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 1"
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `correction_history` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `inspectionId` INTEGER NOT NULL,
                    `previousScore` REAL NOT NULL,
                    `newScore` REAL NOT NULL,
                    `changedRulesCount` INTEGER NOT NULL,
                    `reason` TEXT NOT NULL,
                    `editedAtMillis` INTEGER NOT NULL,
                    FOREIGN KEY(`inspectionId`) REFERENCES `daily_inspections`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_correction_history_inspectionId` ON `correction_history` (`inspectionId`)"
            )
        }
    }

    val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
}
