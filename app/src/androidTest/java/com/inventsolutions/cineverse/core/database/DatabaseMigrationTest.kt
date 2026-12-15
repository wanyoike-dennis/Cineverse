package com.inventsolutions.cineverse.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        CineverseDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate7To8CreatesTvCatalogueCacheTable() {
        helper.createDatabase("cineverse-v7-v8", 7).close()
        val db = helper.runMigrationsAndValidate(
            "cineverse-v7-v8", 8, true, DatabaseMigrations.MIGRATION_7_8
        )
        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='cached_tv_collections'").use {
            assertTrue(it.moveToFirst())
        }
        db.close()
    }
}
