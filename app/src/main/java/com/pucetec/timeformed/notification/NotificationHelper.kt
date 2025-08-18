package com.pucetec.timeformed.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.pucetec.timeformed.MainActivity
// import com.pucetec.timeformed.R  // Comentado temporalmente
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "medication_reminders"
        const val CHANNEL_NAME = "Recordatorios de Medicamentos"
        const val CHANNEL_DESCRIPTION = "Notificaciones para recordarte tomar tus medicamentos"

        // Extras para identificar la notificación
        const val EXTRA_TAKE_ID = "take_id"
        const val EXTRA_MEDICATION_NAME = "medication_name"
        const val EXTRA_DOSE = "dose"
    }

    init {
        createNotificationChannel()
    }

    /**
     * 🔔 Crear canal de notificaciones (requerido para Android 8+)
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                setShowBadge(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * ⏰ Programar notificación para una toma específica
     */
    fun scheduleNotification(
        takeId: Long,
        medicationName: String,
        dose: String,
        scheduledDateTime: LocalDateTime
    ) {
        // Calcular delay hasta la hora programada
        val now = LocalDateTime.now()
        val delayMillis = if (scheduledDateTime.isAfter(now)) {
            val nowMillis = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val scheduledMillis = scheduledDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            scheduledMillis - nowMillis
        } else {
            0L // Si ya pasó, no programar
        }

        if (delayMillis > 0) {
            // Crear datos para el Worker
            val inputData = Data.Builder()
                .putLong(EXTRA_TAKE_ID, takeId)
                .putString(EXTRA_MEDICATION_NAME, medicationName)
                .putString(EXTRA_DOSE, dose)
                .build()

            // Crear trabajo único para esta toma
            val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(inputData)
                .addTag("take_$takeId")
                .build()

            // Programar el trabajo
            WorkManager.getInstance(context)
                .enqueueUniqueWork(
                    "notification_take_$takeId",
                    ExistingWorkPolicy.REPLACE,
                    workRequest
                )

            android.util.Log.d("NotificationHelper", "📅 Notificación programada para $medicationName a las $scheduledDateTime (delay: ${delayMillis}ms)")
        }
    }

    /**
     * ❌ Cancelar notificación específica
     */
    fun cancelNotification(takeId: Long) {
        WorkManager.getInstance(context)
            .cancelUniqueWork("notification_take_$takeId")
        android.util.Log.d("NotificationHelper", "❌ Notificación cancelada para take ID: $takeId")
    }

    /**
     * 📱 Mostrar notificación inmediata
     */
    fun showNotification(
        takeId: Long,
        medicationName: String,
        dose: String
    ) {
        // Verificar permisos
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                android.util.Log.w("NotificationHelper", "⚠️ Sin permisos de notificación")
                return
            }
        }

        // Intent para abrir la app cuando se toque la notificación
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_TAKE_ID, takeId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            takeId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Crear la notificación
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Usando ícono del sistema temporalmente
            .setContentTitle("💊 Hora de tu medicamento")
            .setContentText("$medicationName - $dose")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Es hora de tomar tu medicamento:\n$medicationName - $dose"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        // Mostrar la notificación
        with(NotificationManagerCompat.from(context)) {
            notify(takeId.toInt(), notification)
        }

        android.util.Log.d("NotificationHelper", "📱 Notificación mostrada para $medicationName")
    }

    /**
     * 🔄 Reprogramar notificación (útil para posponer)
     */
    fun rescheduleNotification(
        takeId: Long,
        medicationName: String,
        dose: String,
        newDateTime: LocalDateTime
    ) {
        // Cancelar la anterior
        cancelNotification(takeId)

        // Programar la nueva
        scheduleNotification(takeId, medicationName, dose, newDateTime)

        android.util.Log.d("NotificationHelper", "🔄 Notificación reprogramada para $medicationName a las $newDateTime")
    }
}