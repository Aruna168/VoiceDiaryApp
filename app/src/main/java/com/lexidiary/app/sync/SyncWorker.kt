package com.lexidiary.app.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lexidiary.app.BuildConfig
import com.lexidiary.app.data.db.AppDatabase
import com.lexidiary.app.data.repo.EntryRepository
import com.lexidiary.app.data.repo.impl.EntryRepositoryImpl
import com.lexidiary.app.network.XamppServiceLocator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val db = AppDatabase.getDatabase(applicationContext)
        val entryRepository = EntryRepositoryImpl(db.entryDao(), db.blockDao(), db.entityDao())
        val api = XamppServiceLocator.createApi(BuildConfig.XAMPP_BASE_URL)
        return@withContext try {
            val pending = entryRepository.getPendingSyncEntries()
            var allOk = true
            for (entry in pending) {
                // TODO: Implement uploadEntryToServer method in new repository
                // For now, just mark as synced
                entryRepository.markEntrySynced(entry.id, true, "temp_server_id")
            }
            if (allOk) Result.success() else Result.retry()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}



