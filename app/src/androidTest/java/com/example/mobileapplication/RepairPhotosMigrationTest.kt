package com.example.mobileapplication

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.local.AppDatabase
import com.example.mobileapplication.data.local.toModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

/**
 * Checks the version 2 to 3 migration, which replaces a repair's single `imageUri`
 * with a list of photos. Room also checks on open that the migrated table matches
 * the entity exactly, so a wrong column would fail here.
 */
@RunWith(AndroidJUnit4::class)
class RepairPhotosMigrationTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun versionTwoRepairs_areKept_andAnOldPhotoBecomesTheFirstPhoto() = runBlocking {
        val name = "repair-migration-${UUID.randomUUID()}.db"
        val path = context.getDatabasePath(name)
        path.parentFile!!.mkdirs()
        // Exact version-two layout of both tables, from schemas/.../2.json.
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            old.execSQL("""CREATE TABLE `repair_requests` (`reference` TEXT NOT NULL, `room` TEXT NOT NULL,
                `issueType` TEXT NOT NULL, `description` TEXT NOT NULL, `appointmentPreference` TEXT NOT NULL,
                `createdEpochDay` INTEGER NOT NULL, `status` TEXT NOT NULL, `imageUri` TEXT,
                `isSample` INTEGER NOT NULL, PRIMARY KEY(`reference`))""")
            old.execSQL("""CREATE TABLE `street_reports` (`reference` TEXT NOT NULL, `category` TEXT NOT NULL,
                `description` TEXT NOT NULL, `locationLabel` TEXT NOT NULL, `latitude` REAL NOT NULL,
                `longitude` REAL NOT NULL, `photos` TEXT NOT NULL, `createdEpochDay` INTEGER NOT NULL,
                `status` TEXT NOT NULL, PRIMARY KEY(`reference`))""")
            old.execSQL("INSERT INTO repair_requests VALUES ('HR-2026-0001','BATHROOM','LEAK','Sample repair','MORNING',20710,'COMPLETED',NULL,1)")
            old.execSQL("INSERT INTO repair_requests VALUES ('HR-2026-0004','KITCHEN','HEATING','Keep this repair','AFTERNOON',20779,'IN_PROGRESS','file:///photos/old.jpg',0)")
            old.execSQL("INSERT INTO street_reports VALUES ('SR-2026-0001','POTHOLE','Keep this report','Demo road',51.45,-2.58,'',20779,'SUBMITTED')")
            old.version = 2
        }

        val db = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(*AppDatabase.ALL_MIGRATIONS).build()
        try {
            val dao = db.repairRequestDao()
            assertEquals(2, dao.count())

            val sample = dao.findByReference("HR-2026-0001")!!.toModel()
            assertEquals("Sample repair", sample.description)
            assertEquals(emptyList<String>(), sample.photoUris)
            assertEquals(true, sample.isSample)

            val own = dao.findByReference("HR-2026-0004")!!.toModel()
            assertEquals("Keep this repair", own.description)
            assertEquals("IN_PROGRESS", own.status.name)
            assertEquals(listOf("file:///photos/old.jpg"), own.photoUris)

            assertEquals("Keep this report", db.streetReportDao().getAll().single().description)
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
    }
}
