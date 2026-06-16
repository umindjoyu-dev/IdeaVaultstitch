package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ideas")
data class Idea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val abstractText: String,
    val folder: String,
    val status: String,
    val hash: String,
    val lastSync: String,
    val isPinned: Boolean,
    val confidenceScore: Int = 92,
    val strength: String = "High barrier to entry due to specialized cryptography requirements.",
    val weakness: String = "Dependence on localized hardware infrastructure for initial rollout.",
    val valueProposition: String = "Reducing energy waste by 34% through autonomous peer-to-peer redistribution at the edge.",
    val referenceId: String = ""
)

@Entity(tableName = "job_items")
data class JobItem(
    @PrimaryKey val id: String,
    val processType: String,
    val status: String,
    val initiated: String,
    val worker: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "history_logs")
data class HistoryLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: String,
    val eventType: String,
    val details: String,
    val extra: String = ""
)
