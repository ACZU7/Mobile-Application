package com.example.mobileapplication

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileapplication.data.local.*
import com.example.mobileapplication.data.model.*
import com.example.mobileapplication.data.repository.StreetReportRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class StreetPersistenceTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private fun open(name: String) = Room.databaseBuilder(context, AppDatabase::class.java, name)
        .addMigrations(*AppDatabase.ALL_MIGRATIONS).build()

    @Test fun importedPhotoRemainsReadableAfterSourceRemovalAndRejectsInvalidContent() = runBlocking {
        val source = java.io.File(context.cacheDir, "photo-source-${UUID.randomUUID()}.jpg")
        val invalid = java.io.File(context.cacheDir, "photo-invalid-${UUID.randomUUID()}.jpg")
        var copied: String? = null
        try {
            val image = android.graphics.Bitmap.createBitmap(20, 20, android.graphics.Bitmap.Config.ARGB_8888)
            source.outputStream().use { image.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it) }
            image.recycle()
            copied = com.example.mobileapplication.ui.streetissues.StreetPhotoStorage.copyFromPicker(context, android.net.Uri.fromFile(source))
            assertNotNull(copied)
            source.delete()
            val saved = java.io.File(android.net.Uri.parse(copied).path!!)
            assertTrue(saved.length() > 0)
            invalid.writeText("This is not an image")
            assertNull(com.example.mobileapplication.ui.streetissues.StreetPhotoStorage.copyFromPicker(context, android.net.Uri.fromFile(invalid)))
            // Removal is restricted to the private attachment directory.
            com.example.mobileapplication.ui.streetissues.StreetPhotoStorage.delete(context, android.net.Uri.fromFile(invalid).toString())
            assertTrue(invalid.exists())
        } finally {
            source.delete(); invalid.delete()
            copied?.let { com.example.mobileapplication.ui.streetissues.StreetPhotoStorage.delete(context, it) }
        }
    }

    @Test fun repairPhotoSurvivesDatabaseReopen() = runBlocking {
        val name = "repair-photo-${UUID.randomUUID()}.db"
        var db = open(name)
        try {
            val saved = com.example.mobileapplication.data.repository.RepairRepository(db.repairRequestDao())
                .addRequest(com.example.mobileapplication.data.model.Room.KITCHEN, IssueType.LEAK, "Fictional tap leak", AppointmentPreference.MORNING,
                    photoUris = listOf("file:///private/repair-photo.jpg"))
            db.close()
            db = open(name)
            val restored = com.example.mobileapplication.data.repository.RepairRepository(db.repairRequestDao())
                .getRequest(saved.reference)
            assertEquals(saved, restored)
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun reportsAndPhotoReferencesSurviveDatabaseReopen() = runBlocking {
        val name = "street-test-${UUID.randomUUID()}.db"
        var db = open(name)
        try {
            val repo = StreetReportRepository(dao = db.streetReportDao())
            val saved = repo.save(StreetCategory.GRAFFITI, "Fictional wall damage", "Demo lane",
                listOf("file:///private/photo one.jpg", "file:///private/Ã˜ÂµÃ™Ë†Ã˜Â±Ã˜Â©.jpg"))
            repo.updateStatus(saved.reference, StreetStatus.FIXED)
            db.close()
            db = open(name)
            val restored = StreetReportRepository(dao = db.streetReportDao())
            restored.load()
            assertEquals(saved.copy(status = StreetStatus.FIXED), restored.get(saved.reference))
            assertEquals(3, restored.reports.value.size)
            val next = restored.save(StreetCategory.POTHOLE, "Fictional road damage", "Demo road")
            assertNotEquals(saved.reference, next.reference)
            assertEquals(4, restored.reports.value.size)
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun versionThreeMigrationKeepsUnownedReportsAndPersistsNewAccountOwnership() = runBlocking {
        val name = "owner-migration-${UUID.randomUUID()}.db"
        val path = context.getDatabasePath(name)
        path.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            old.execSQL("""CREATE TABLE repair_requests (`reference` TEXT NOT NULL PRIMARY KEY,
                `room` TEXT NOT NULL, `issueType` TEXT NOT NULL, `description` TEXT NOT NULL,
                `appointmentPreference` TEXT NOT NULL, `createdEpochDay` INTEGER NOT NULL,
                `status` TEXT NOT NULL, `photoUris` TEXT NOT NULL, `isSample` INTEGER NOT NULL)""")
            old.execSQL("""CREATE TABLE street_reports (`reference` TEXT NOT NULL PRIMARY KEY,
                `category` TEXT NOT NULL, `description` TEXT NOT NULL, `locationLabel` TEXT NOT NULL,
                `latitude` REAL NOT NULL, `longitude` REAL NOT NULL, `photos` TEXT NOT NULL,
                `createdEpochDay` INTEGER NOT NULL, `status` TEXT NOT NULL)""")
            old.execSQL("INSERT INTO street_reports VALUES ('SR-2026-0099','POTHOLE','Preserve legacy report','Park Street',51.45,-2.60,'',20779,'SUBMITTED')")
            old.version = 3
        }
        var db = open(name)
        try {
            val repository = StreetReportRepository(seedSamples = false, dao = db.streetReportDao())
            repository.load()
            val legacy = repository.reports.value.single()
            assertNull(legacy.ownerEmail)
            assertFalse(legacy.belongsTo(Session("resident@example.com", Role.RESIDENT)))
            val own = repository.save(StreetCategory.POTHOLE, "Owned report", "Park Street", ownerEmail = "resident@example.com")
            db.close(); db = open(name)
            assertEquals("resident@example.com", db.streetReportDao().getAll().single { it.reference == own.reference }.ownerEmail)
            assertEquals(2, db.streetReportDao().getAll().size)
        } finally { db.close(); context.deleteDatabase(name) }
    }

    @Test fun versionOneMigrationKeepsHousingAndAllowsStreetReports() = runBlocking {
        val name = "migration-test-${UUID.randomUUID()}.db"
        val path = context.getDatabasePath(name)
        path.parentFile!!.mkdirs()
        // Exact version-one table layout from the exported Room schema.
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            old.execSQL("""CREATE TABLE repair_requests (`reference` TEXT NOT NULL PRIMARY KEY,
                `room` TEXT NOT NULL, `issueType` TEXT NOT NULL, `description` TEXT NOT NULL,
                `appointmentPreference` TEXT NOT NULL, `createdEpochDay` INTEGER NOT NULL,
                `status` TEXT NOT NULL, `imageUri` TEXT, `isSample` INTEGER NOT NULL)""")
            old.execSQL("INSERT INTO repair_requests VALUES ('HR-2026-0004','KITCHEN','LEAK','Retain this repair','MORNING',20779,'SUBMITTED',NULL,0)")
            old.version = 1
        }
        val db = open(name)
        try {
            assertEquals("Retain this repair", db.repairRequestDao().findByReference("HR-2026-0004")?.description)
            val repo = StreetReportRepository(dao = db.streetReportDao())
            val report = repo.save(StreetCategory.POTHOLE, "Fictional road damage", "Demo road")
            assertEquals(report, repo.get(report.reference))
            assertEquals(1, db.repairRequestDao().count())
        } finally { db.close(); context.deleteDatabase(name) }
    }
}
