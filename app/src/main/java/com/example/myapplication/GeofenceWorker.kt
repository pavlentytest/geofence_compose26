package com.example.myapplication

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

class GeofenceWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val event = inputData.getString(KEY_EVENT) ?: return Result.failure()
        val fenceId = inputData.getString(KEY_FENCE_ID) ?: "unknown"

        when (event) {
            EVENT_ENTER -> {
                Log.d("RRR", "Вошли в зону: $fenceId")
                sendNotification("Вы вошли в зону: $fenceId")
            }
            EVENT_EXIT -> {
                Log.d("RRR", "Вышли из зоны: $fenceId")
                sendNotification("Вы вышли из зоны: $fenceId")
            }
            EVENT_DWELL -> {
                Log.d("RRR", "Пребывание в зоне: $fenceId")
            }
        }

        return Result.success(workDataOf("processed" to true))
    }

    private fun sendNotification(message: String) {
        Log.d("RRR", message)
    }

    companion object {
        const val KEY_EVENT = "event"
        const val KEY_FENCE_ID = "fence_id"
        const val EVENT_ENTER = "enter"
        const val EVENT_EXIT = "exit"
        const val EVENT_DWELL = "dwell"
    }
}