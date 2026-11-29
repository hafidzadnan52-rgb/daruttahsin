package com.example.data

import android.content.Context
import com.example.model.AppDataBundle
import com.example.model.FIXED_CLASSES
import com.example.model.Progress
import com.example.model.Student
import com.example.model.Targets
import com.example.model.UserAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class DaruttahsinRepository(
    context: Context,
    private val dao: DaruttahsinDao = AppDatabase.getInstance(context).daruttahsinDao(),
    val remoteSync: RemoteSyncService = RemoteSyncService()
) {
    private val prefs = context.applicationContext.getSharedPreferences("daruttahsin_prefs", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val bundleFlow: Flow<AppDataBundle> = dao.observeBundle().map { entity ->
        if (entity == null) {
            defaultBundle()
        } else {
            runCatching { json.decodeFromString<AppDataBundle>(entity.jsonPayload) }
                .getOrElse { defaultBundle() }
        }
    }

    private fun hasPendingDataSync(): Boolean = prefs.getBoolean("pending_data_sync", false)
    private fun setPendingDataSync(pending: Boolean) {
        prefs.edit().putBoolean("pending_data_sync", pending).apply()
    }

    private fun hasPendingUsersSync(): Boolean = prefs.getBoolean("pending_users_sync", false)
    private fun setPendingUsersSync(pending: Boolean) {
        prefs.edit().putBoolean("pending_users_sync", pending).apply()
    }

    suspend fun initializeAndSync(): Boolean = syncMutex.withLock {
        val local = dao.getBundleOnce()
        if (local == null) {
            saveLocalBundle(defaultBundle())
        }
        val currentLocal = getCurrentBundle()

        // Push any unconfirmed local edits first before pulling remote state so local changes are never overwritten.
        if (hasPendingDataSync()) {
            val pushDataRes = remoteSync.pushDataToRtdb(currentLocal)
            if (pushDataRes.isFailure) {
                return@withLock false
            }
            setPendingDataSync(false)
        }
        if (hasPendingUsersSync()) {
            val pushUsersRes = remoteSync.pushUsersToRtdb(currentLocal.users)
            if (pushUsersRes.isFailure) {
                return@withLock false
            }
            setPendingUsersSync(false)
        }

        val remoteResult = remoteSync.fetchFromRtdb()
        return@withLock if (remoteResult.isSuccess) {
            val remote = remoteResult.getOrThrow()
            saveLocalBundle(remote)
            true
        } else {
            false
        }
    }

    suspend fun getCurrentBundle(): AppDataBundle {
        val existing = dao.getBundleOnce() ?: return defaultBundle().also { saveLocalBundle(it) }
        return runCatching { json.decodeFromString<AppDataBundle>(existing.jsonPayload) }
            .getOrElse { defaultBundle() }
    }

    suspend fun updateBundle(
        pushData: Boolean = true,
        pushUsers: Boolean = false,
        transform: (AppDataBundle) -> AppDataBundle
    ): Boolean = syncMutex.withLock {
        val updated = transform(getCurrentBundle())
        saveLocalBundle(updated)
        var synced = true
        if (pushData) {
            setPendingDataSync(true)
            if (remoteSync.pushDataToRtdb(updated).isSuccess) {
                setPendingDataSync(false)
            } else {
                synced = false
            }
        }
        if (pushUsers) {
            setPendingUsersSync(true)
            if (remoteSync.pushUsersToRtdb(updated.users).isSuccess) {
                setPendingUsersSync(false)
            } else {
                synced = false
            }
        }
        return@withLock synced
    }

    suspend fun saveUserPhoto(username: String, dataUrl: String?): Boolean {
        updateBundle(pushData = false, pushUsers = false) { cur ->
            val nextPhotos = cur.userPhotos.toMutableMap()
            if (dataUrl.isNullOrBlank()) nextPhotos.remove(username) else nextPhotos[username] = dataUrl
            cur.copy(userPhotos = nextPhotos)
        }
        return remoteSync.pushUserPhotoToRtdb(username, dataUrl).isSuccess
    }

    private suspend fun saveLocalBundle(bundle: AppDataBundle) {
        dao.upsertBundle(
            AppStateEntity(
                key = "bundle",
                jsonPayload = json.encodeToString(bundle),
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.clearStudents()
        dao.upsertStudents(
            bundle.students.values.map { s ->
                StudentCacheEntity(
                    id = s.id,
                    name = s.name,
                    studentClass = s.studentClass,
                    totalZiyadah = s.totalZiyadah,
                    latestRating = s.latestRating
                )
            }
        )
    }

    fun getRememberedUsername(): String? = prefs.getString("remembered_username", null)

    fun setRememberedUsername(username: String?) {
        prefs.edit().apply {
            if (username.isNullOrBlank()) remove("remembered_username")
            else putString("remembered_username", username)
        }.apply()
    }

    companion object {
        private val syncMutex = Mutex()

        fun defaultBundle(): AppDataBundle = AppDataBundle(
            students = linkedMapOf(
                "ahmad" to Student(
                    id = "ahmad",
                    name = "Ahmad",
                    studentClass = FIXED_CLASSES[1],
                    scheduleTime = "sore",
                    targetUnit = "ayat",
                    dailyTarget = 5,
                    murajaahTarget = 1,
                    targets = Targets(
                        tahsin = "Talaqqi Juz 30",
                        murajaah = "1 surah/pertemuan",
                        ziyadah = "5 ayat/pertemuan",
                        materi = "2 tajwid + 2 fiqih"
                    ),
                    progress = Progress(tahsin = 80, murajaah = 90, ziyadah = 75, tilawah = 70, materi = 100),
                    currentHafalan = "An-Nas 1-6 & Al-Falaq 1-5",
                    attendance = "8/8",
                    latestRating = 4,
                    totalZiyadah = 20
                ),
                "fatimah" to Student(
                    id = "fatimah",
                    name = "Fatimah",
                    studentClass = FIXED_CLASSES[0],
                    scheduleTime = "maghrib",
                    targetUnit = "baris",
                    dailyTarget = 3,
                    murajaahTarget = 1,
                    targets = Targets(
                        tahsin = "Iqra' 3 halaman 1-25",
                        murajaah = "1 surah/pertemuan",
                        ziyadah = "3 baris/pertemuan",
                        materi = "3 tajwid + 1 fiqih"
                    ),
                    progress = Progress(tahsin = 65, murajaah = 78, ziyadah = 50, tilawah = 60, materi = 90),
                    currentHafalan = "Iqra' 3 hal 15-18",
                    attendance = "6/8",
                    latestRating = 3,
                    totalZiyadah = 12
                )
            ),
            users = linkedMapOf(
                "admin" to UserAccount(username = "admin", password = "admin", role = "admin", name = "Ustadz"),
                "murid" to UserAccount(username = "murid", password = "murid", role = "murid", studentId = "ahmad", name = "Wali Ahmad")
            )
        )
    }
}
