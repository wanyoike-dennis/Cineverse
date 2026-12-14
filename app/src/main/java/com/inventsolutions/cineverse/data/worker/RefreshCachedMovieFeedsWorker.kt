package com.inventsolutions.cineverse.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class RefreshCachedMovieFeedsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val refreshCachedMovieFeeds: RefreshCachedMovieFeedsUseCase
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = try {
        if (refreshCachedMovieFeeds()) {
            Result.success()
        } else {
            Result.retry()
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        Result.retry()
    }
}
