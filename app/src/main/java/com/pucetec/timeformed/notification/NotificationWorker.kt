package com.pucetec.timeformed.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * 🔔 Worker que ejecuta las notificaciones en el momento programado
 */
class NotificationWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            // Obtener datos de la notificación
            val takeId = inputData.getLong(NotificationHelper.EXTRA_TAKE_ID, -1)
            val medicationName = inputData.getString(NotificationHelper.EXTRA_MEDICATION_NAME) ?: "Medicamento"
            val dose = inputData.getString(NotificationHelper.EXTRA_DOSE) ?: "Dosis no especificada"

            if (takeId == -1L) {
                android.util.Log.e("NotificationWorker", "❌ Take ID inválido")
                return Result.failure()
            }

            android.util.Log.d("NotificationWorker", "🔔 Ejecutando notificación para take ID: $takeId")

            // Crear helper y mostrar notificación
            val notificationHelper = NotificationHelper(applicationContext)
            notificationHelper.showNotification(takeId, medicationName, dose)

            android.util.Log.d("NotificationWorker", "✅ Notificación ejecutada exitosamente")
            Result.success()

        } catch (e: Exception) {
            android.util.Log.e("NotificationWorker", "❌ Error ejecutando notificación: ${e.message}")
            Result.failure()
        }
    }
}