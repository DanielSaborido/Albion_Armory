package com.example.albionarmory.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.example.albionarmory.data.local.entity.BuildEntity

@Dao
interface BuildDao {
    @Query("SELECT * FROM builds ORDER BY id DESC")
    fun getAllBuilds(): Flow<List<BuildEntity>>

    @Query("SELECT * FROM builds WHERE id = :buildId")
    suspend fun getBuildById(buildId: Long): BuildEntity?

    @Insert
    suspend fun insertBuild(build: BuildEntity): Long

    @Update
    suspend fun updateBuild(build: BuildEntity)

    @Delete
    suspend fun deleteBuild(build: BuildEntity)

    @Query("DELETE FROM builds")
    suspend fun deleteAllBuilds()
}