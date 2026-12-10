package com.example.mobileapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The app's single on-device Room database, stored in [DATABASE_NAME].
 *
 * It is deliberately named for the whole app rather than one feature: other
 * features (for example saved parking permits or settings) should add their own
 * entity and DAO here instead of creating a second database. Adding a table
 * means raising [version] and adding a migration.
 *
 * Everything stored here is local demonstration data; nothing is sent to
 * Bristol City Council.
 */
@Database(
    entities = [RepairRequestEntity::class, StreetReportEntity::class],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    /** Access to the housing repair requests table. */
    abstract fun repairRequestDao(): RepairRequestDao
    abstract fun streetReportDao(): StreetReportDao

    /** Holds the single database instance shared by the whole app. */
    companion object {

        /** The database file name on the device. */
        const val DATABASE_NAME = "bristol_companion.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `street_reports` (
                    `reference` TEXT NOT NULL, `category` TEXT NOT NULL,
                    `description` TEXT NOT NULL, `locationLabel` TEXT NOT NULL,
                    `latitude` REAL NOT NULL, `longitude` REAL NOT NULL,
                    `photos` TEXT NOT NULL, `createdEpochDay` INTEGER NOT NULL,
                    `status` TEXT NOT NULL, PRIMARY KEY(`reference`))""")
            }
        }

        /**
         * Version 3 replaces the single optional `imageUri` column of `repair_requests`
         * with `photoUris`, a list of up to three photos (see [PhotoUriList]).
         * Every existing repair is kept; a photo already in `imageUri` becomes the first
         * (and only) entry of its list. SQLite cannot drop a column on older Android
         * versions, so the table is rebuilt and renamed.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS `repair_requests_new` (
                    `reference` TEXT NOT NULL, `room` TEXT NOT NULL, `issueType` TEXT NOT NULL,
                    `description` TEXT NOT NULL, `appointmentPreference` TEXT NOT NULL,
                    `createdEpochDay` INTEGER NOT NULL, `status` TEXT NOT NULL,
                    `photoUris` TEXT NOT NULL, `isSample` INTEGER NOT NULL, PRIMARY KEY(`reference`))""")
                db.execSQL("""INSERT INTO `repair_requests_new` (`reference`, `room`, `issueType`, `description`,
                    `appointmentPreference`, `createdEpochDay`, `status`, `photoUris`, `isSample`)
                    SELECT `reference`, `room`, `issueType`, `description`, `appointmentPreference`,
                    `createdEpochDay`, `status`, '', `isSample` FROM `repair_requests`""")
                db.query("SELECT `reference`, `imageUri` FROM `repair_requests` WHERE `imageUri` IS NOT NULL AND `imageUri` != ''").use { rows ->
                    while (rows.moveToNext()) {
                        db.execSQL(
                            "UPDATE `repair_requests_new` SET `photoUris` = ? WHERE `reference` = ?",
                            arrayOf<Any>(PhotoUriList.encode(listOf(rows.getString(1))), rows.getString(0))
                        )
                    }
                }
                db.execSQL("DROP TABLE `repair_requests`")
                db.execSQL("ALTER TABLE `repair_requests_new` RENAME TO `repair_requests`")
            }
        }

        /** Every migration, oldest first, so the app and tests open the database the same way. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `street_reports` ADD COLUMN `ownerEmail` TEXT DEFAULT NULL")
            }
        }

        val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)

        @Volatile
        private var instance: AppDatabase? = null

        /**
         * Returns the shared database, creating it the first time.
         *
         * Opening a Room database is expensive, so the app keeps exactly one.
         * The application context is used so no screen (Activity) is leaked.
         */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).addMigrations(*ALL_MIGRATIONS).build().also { instance = it }
            }
    }
}
