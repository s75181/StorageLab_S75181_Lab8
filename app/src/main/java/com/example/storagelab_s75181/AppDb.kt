package com.example.storagelab_s75181

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [RoomStudent::class, Course::class],
    version = 4,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {

    abstract fun students(): StudentDao

    abstract fun courses(): CourseDao

    companion object {

        @Volatile
        private var INSTANCE: AppDb? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS courses (
                        code TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        credit INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE courses
                    ADD COLUMN lecturer TEXT NOT NULL DEFAULT ''
                    """.trimIndent()
                )
            }
        }

        fun get(ctx: Context): AppDb {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    ctx.applicationContext,
                    AppDb::class.java,
                    "room_school.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}
