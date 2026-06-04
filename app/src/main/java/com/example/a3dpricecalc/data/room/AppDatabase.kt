package com.example.a3dpricecalc.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FilamentEntity::class,
        MaterialEntity::class,
        ProjectEntity::class,
        FilamentUsageEntity::class,
        MaterialUsageEntity::class,
        PrinterEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun filamentDao(): FilamentDao
    abstract fun materialDao(): MaterialDao
    abstract fun projectDao(): ProjectDao
    abstract fun filamentUsageDao(): FilamentUsageDao
    abstract fun materialUsageDao(): MaterialUsageDao
    abstract fun printerDao(): PrinterDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "a3dpricecalc-db"
                )
                    .addMigrations(MIGRATION_4_5)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE filament_usages ADD COLUMN filament_name TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE filament_usages ADD COLUMN price_per_kg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE material_usages ADD COLUMN material_name TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE material_usages ADD COLUMN price_per_unit REAL NOT NULL DEFAULT 0.0")
                db.execSQL(
                    """
                    UPDATE filament_usages
                    SET filament_name = COALESCE((SELECT name FROM filaments WHERE filaments.id = filament_usages.filament_id), ''),
                        price_per_kg = COALESCE((
                            SELECT CASE
                                WHEN spool_weight_grams > 0 THEN spool_price / (spool_weight_grams / 1000.0)
                                ELSE 0.0
                            END
                            FROM filaments
                            WHERE filaments.id = filament_usages.filament_id
                        ), 0.0)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    UPDATE material_usages
                    SET material_name = COALESCE((SELECT name FROM materials WHERE materials.id = material_usages.material_id), ''),
                        price_per_unit = COALESCE((SELECT price_per_unit FROM materials WHERE materials.id = material_usages.material_id), 0.0)
                    """.trimIndent()
                )
            }
        }
    }
}
