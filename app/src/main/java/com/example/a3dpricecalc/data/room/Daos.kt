package com.example.a3dpricecalc.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface FilamentDao {
    @Query("SELECT * FROM filaments")
    suspend fun getAll(): List<FilamentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FilamentEntity): Long

    @Query("DELETE FROM filaments WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MaterialDao {
    @Query("SELECT * FROM materials")
    suspend fun getAll(): List<MaterialEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MaterialEntity): Long

    @Query("DELETE FROM materials WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects")
    suspend fun getAll(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE projects SET printer_id = :newPrinterId WHERE printer_id = :oldPrinterId")
    suspend fun replacePrinter(oldPrinterId: Long, newPrinterId: Long)
}

@Dao
interface FilamentUsageDao {
    @Query("SELECT * FROM filament_usages")
    suspend fun getAll(): List<FilamentUsageEntity>

    @Query("SELECT * FROM filament_usages WHERE project_id = :projectId")
    suspend fun getForProject(projectId: Long): List<FilamentUsageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FilamentUsageEntity): Long

    @Query("DELETE FROM filament_usages WHERE project_id = :projectId")
    suspend fun deleteForProject(projectId: Long)
}

@Dao
interface PrinterDao {
    @Query("SELECT * FROM printers")
    suspend fun getAll(): List<PrinterEntity>

    @Query("SELECT * FROM printers WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PrinterEntity?

    @Query("UPDATE printers SET is_default = 0")
    suspend fun clearDefault()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PrinterEntity): Long

    @Query("DELETE FROM printers WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MaterialUsageDao {
    @Query("SELECT * FROM material_usages")
    suspend fun getAll(): List<MaterialUsageEntity>

    @Query("SELECT * FROM material_usages WHERE project_id = :projectId")
    suspend fun getForProject(projectId: Long): List<MaterialUsageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MaterialUsageEntity): Long

    @Query("DELETE FROM material_usages WHERE project_id = :projectId")
    suspend fun deleteForProject(projectId: Long)
}
