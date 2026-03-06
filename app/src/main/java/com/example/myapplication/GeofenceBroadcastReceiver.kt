package com.example.myapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return

        if (geofencingEvent.hasError()) {
            Log.e("RRR", "Ошибка: ${geofencingEvent.errorCode}")
            return
        }

        val transition = geofencingEvent.geofenceTransition
        val geofences = geofencingEvent.triggeringGeofences ?: emptyList()

        geofences.forEach { geofence ->
            val fenceId = geofence.requestId

            val eventType = when (transition) {
                Geofence.GEOFENCE_TRANSITION_ENTER -> GeofenceWorker.EVENT_ENTER
                Geofence.GEOFENCE_TRANSITION_EXIT -> GeofenceWorker.EVENT_EXIT
                Geofence.GEOFENCE_TRANSITION_DWELL -> GeofenceWorker.EVENT_DWELL
                else -> return@forEach
            }

            val workRequest = OneTimeWorkRequestBuilder<GeofenceWorker>()
                .setInputData(
                    workDataOf(
                        GeofenceWorker.KEY_EVENT to eventType,
                        GeofenceWorker.KEY_FENCE_ID to fenceId
                    )
                )
                .build()

            WorkManager.getInstance(context).enqueue(workRequest)
        }
    }
}