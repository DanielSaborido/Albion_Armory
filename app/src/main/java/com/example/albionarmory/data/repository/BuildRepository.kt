package com.example.albionarmory.data.repository

import com.example.albionarmory.data.local.dao.BuildDao
import com.example.albionarmory.data.local.entity.BuildEntity
import kotlinx.coroutines.flow.Flow

class BuildRepository(
    private val buildDao: BuildDao
) {
    fun getAllBuilds(): Flow<List<BuildEntity>> {
        return buildDao.getAllBuilds()
    }

    suspend fun getBuildById(buildId: Long): BuildEntity? {
        return buildDao.getBuildById(buildId)
    }

    suspend fun saveBuild(build: BuildEntity): Long {
        return buildDao.insertBuild(build)
    }

    suspend fun updateBuild(build: BuildEntity) {
        buildDao.updateBuild(build)
    }

    suspend fun deleteBuild(build: BuildEntity) {
        buildDao.deleteBuild(build)
    }

    suspend fun deleteAllBuilds() {
        buildDao.deleteAllBuilds()
    }
}
