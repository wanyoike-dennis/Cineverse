package com.inventsolutions.cineverse.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class RefreshCachedMovieFeedsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val refreshCachedMovieFeeds: RefreshCachedMovieFeedsUseCase
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result =
        if (refreshCachedMovieFeeds()) {
            Result.success()
        } else {
            Result.retry()
        }
}
