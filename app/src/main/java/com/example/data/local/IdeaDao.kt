package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IdeaDao {
    // Idea Queries
    @Query("SELECT * FROM ideas ORDER BY isPinned DESC, id DESC")
    fun getAllIdeas(): Flow<List<Idea>>

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    suspend fun getIdeaById(id: Int): Idea?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: Idea): Long

    @Update
    suspend fun updateIdea(idea: Idea)

    @Query("DELETE FROM ideas WHERE id = :id")
    suspend fun deleteIdeaById(id: Int)

    // Job Queries
    @Query("SELECT * FROM job_items ORDER BY timestamp DESC")
    fun getAllJobs(): Flow<List<JobItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobItem)

    @Query("DELETE FROM job_items WHERE id = :id")
    suspend fun deleteJobById(id: String)

    // History Queries
    @Query("SELECT * FROM history_logs ORDER BY id DESC")
    fun getAllHistoryLogs(): Flow<List<HistoryLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryLog(log: HistoryLog)
}
