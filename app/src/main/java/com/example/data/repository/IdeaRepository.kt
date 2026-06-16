package com.example.data.repository

import com.example.data.local.Idea
import com.example.data.local.IdeaDao
import com.example.data.local.JobItem
import com.example.data.local.HistoryLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class IdeaRepository(private val ideaDao: IdeaDao) {

    val allIdeas: Flow<List<Idea>> = ideaDao.getAllIdeas()
    val allJobs: Flow<List<JobItem>> = ideaDao.getAllJobs()
    val allHistoryLogs: Flow<List<HistoryLog>> = ideaDao.getAllHistoryLogs()

    suspend fun getIdeaById(id: Int): Idea? = ideaDao.getIdeaById(id)

    suspend fun insertIdea(idea: Idea): Long = ideaDao.insertIdea(idea)

    suspend fun updateIdea(idea: Idea) = ideaDao.updateIdea(idea)

    suspend fun deleteIdeaById(id: Int) = ideaDao.deleteIdeaById(id)

    suspend fun insertJob(job: JobItem) = ideaDao.insertJob(job)

    suspend fun deleteJobById(id: String) = ideaDao.deleteJobById(id)

    suspend fun insertHistoryLog(log: HistoryLog) = ideaDao.insertHistoryLog(log)

    suspend fun prepopulateIfEmpty() {
        val currentIdeas = allIdeas.first()
        if (currentIdeas.isEmpty()) {
            // First time pre-populate ideas
            val ideas = listOf(
                Idea(
                    title = "Project Aether: Decentralized Energy Grid Protocol",
                    abstractText = "The proposed system utilizes a decentralized approach to cryptographic identity management. By leveraging lattice-based cryptography, we ensure resistance against future Shor-algorithm attacks.\n\n### Proposed Protocol\n1. User generates a master seed locally using entropy-rich biometric markers.\n2. The seed is used to derive a hierarchical tree of unique identifiers.\n3. Every transaction is signed with a short-lived key derived from the current state of the lattice.\n\n### Security Implications\n- Total immunity to existing quantum factoring techniques.\n- Zero-knowledge proof support for identity verification without disclosure of PII.\n- Immutable audit trails via IdeaVault's cryptographic integrity rail.",
                    folder = "Tech Startups",
                    status = "Verifying Cryptographic Hash",
                    hash = "f3e4d5a6b7c8d9e0f1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4",
                    lastSync = "2m ago",
                    isPinned = true,
                    confidenceScore = 92,
                    strength = "High barrier to entry due to specialized cryptography requirements.",
                    weakness = "Dependence on localized hardware infrastructure for initial rollout.",
                    valueProposition = "Reducing energy waste by 34% through autonomous peer-to-peer redistribution at the edge.",
                    referenceId = "882-X9"
                ),
                Idea(
                    title = "NeuralLink UI Kit",
                    abstractText = "Bespoke design system for brain-computer interfaces with low-latency visual feedback components.\n\n### Key Concepts\n- Real-time EEG wave tracing components.\n- Focus-intensity progress rings with cognitive damping shaders.\n- Motor imagination trigger layout grids.",
                    folder = "Design Concepts",
                    status = "Draft",
                    hash = "7c8d9e0f1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f3e4d5a6b",
                    lastSync = "10m ago",
                    isPinned = true,
                    confidenceScore = 85,
                    strength = "Intuitive mapping guidelines for mental gesture tracking.",
                    weakness = "Requires highly low-latency dynamic display devices.",
                    valueProposition = "Standardizes the UI architecture for cerebral interface inputs securely.",
                    referenceId = "882-X9"
                ),
                Idea(
                    title = "Micro-Turbine Design",
                    abstractText = "Vertical axis wind turbine prototype for urban environments. Optimized for low-velocity turbulent air flows commonly found around high-rise residential properties.",
                    folder = "Tech Startups",
                    status = "Verified IP",
                    hash = "9e0f1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f3e4d5a6b7c8d",
                    lastSync = "1h ago",
                    isPinned = false,
                    confidenceScore = 89,
                    strength = "High mechanical efficiency in high-density areas.",
                    weakness = "Noise pollution constraints require precise composite acoustics.",
                    valueProposition = "Enables micro-generation localized closely to metropolitan energy sinks.",
                    referenceId = "301-T2"
                ),
                Idea(
                    title = "Eco-Resin Polymer",
                    abstractText = "Biodegradable resin formula for large scale 3D printing. Engineered utilizing plant-based starch derivatives to ensure structural integrity up to 95C and rapid soil degradation inside 6 months.",
                    folder = "Tech Startups",
                    status = "In Review",
                    hash = "1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f3e4d5a6b7c8d9e0f",
                    lastSync = "4h ago",
                    isPinned = false,
                    confidenceScore = 91,
                    strength = "Carbon-negative production process.",
                    weakness = "Moisture absorption under humid operations blocks print speeds.",
                    valueProposition = "Replaces petroleum polymers in commercial heavy industrial rapid prototyping.",
                    referenceId = "442-A5"
                )
            )
            for (i in ideas) {
                ideaDao.insertIdea(i)
            }

            // Populate default background jobs
            val jobs = listOf(
                JobItem("#IV-9021-X", "ai_enhance_logic", "Processing", "02m 14s ago", "node-alpha-1", System.currentTimeMillis() - 100000),
                JobItem("#IV-8942-S", "swot_generation_v2", "Pending", "05m 12s ago", "queue-master", System.currentTimeMillis() - 300000),
                JobItem("#IV-8871-C", "hmac_verification", "Completed", "12m 45s ago", "node-delta-4", System.currentTimeMillis() - 700000),
                JobItem("#IV-8869-P", "ip_fragmentation", "Completed", "14m 20s ago", "node-beta-2", System.currentTimeMillis() - 900000)
            )
            for (j in jobs) {
                ideaDao.insertJob(j)
            }

            // Populate immutable history logs
            val logs = listOf(
                HistoryLog(timestamp = "14:02:11 GMT", eventType = "BLOCK_APPENDED", details = "Snapshot: { \"action\": \"EDIT\", \"id\": \"9021\", \"author\": \"SHA-256:7e8b...\", \"delta\": \"0.14kb\" }", extra = "HMAC-SHA256: 3c9b7e...af1e"),
                HistoryLog(timestamp = "13:58:02 GMT", eventType = "IP_VERIFIED", details = "Protocol: RSA-4096 Digital Signature\nSignature verified against root authority. Integrity check 100% pass.", extra = ""),
                HistoryLog(timestamp = "13:45:10 GMT", eventType = "USER_LOGIN", details = "Device: Mac Studio (192.168.1.42)\nMFA Session Validated.", extra = ""),
                HistoryLog(timestamp = "12:00:00 GMT", eventType = "ENCRYPTION_ROTATED", details = "Action: Automatic key rotation.\nNext schedule: 24h.", extra = "")
            )
            for (l in logs) {
                ideaDao.insertHistoryLog(l)
            }
        }
    }
}
