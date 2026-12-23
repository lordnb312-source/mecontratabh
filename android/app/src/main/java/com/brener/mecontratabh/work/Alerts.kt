package com.brener.mecontratabh.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.brener.mecontratabh.MainActivity
import com.brener.mecontratabh.R
import com.brener.mecontratabh.data.JobSourceFactory
import com.brener.mecontratabh.data.local.AppDatabase
import com.brener.mecontratabh.data.local.JobStateEntity
import com.brener.mecontratabh.data.local.ProfileStore
import com.brener.mecontratabh.domain.MatchEngine
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

object Notifications {
    private const val CHANNEL_ID = "novas_vagas"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Novas vagas compatíveis",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Alertas de vagas novas em BH e região nas suas áreas"
                    }
                )
            }
        }
    }

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    fun notify(context: Context, title: String, text: String, id: Int = 1001) {
        if (!canNotify(context)) return
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permissão revogada entre a checagem e o envio: apenas ignora.
        }
    }
}

object AlertScheduler {
    private const val WORK_NAME = "verificar-novas-vagas"

    fun schedule(context: Context, enabled: Boolean, intervalHours: Int) {
        val workManager = WorkManager.getInstance(context)
        if (!enabled) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<AlertWorker>(
            intervalHours.coerceAtLeast(1).toLong(), TimeUnit.HOURS
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        workManager.enqueueUniquePeriodicWork(
            WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request
        )
    }
}

/**
 * Verificação periódica: consulta a fonte configurada, deduplica pelo
 * estado salvo e notifica apenas vagas novas acima do limiar.
 */
class AlertWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val profile = ProfileStore(context).profile.first()
        if (!profile.alertsEnabled || !profile.onboardingDone) return Result.success()

        val source = JobSourceFactory.create()
        val jobs = try {
            source.fetchJobs(profile)
        } catch (_: Exception) {
            return Result.retry()
        }

        val dao = AppDatabase.get(context).jobStateDao()
        val states = dao.getAll().associateBy { it.dedupeKey }
        val ranked = MatchEngine.rank(profile, jobs, System.currentTimeMillis())
        val fresh = ranked.filter { scored ->
            scored.score >= profile.alertThreshold &&
                states[scored.job.dedupeKey]?.notified != true
        }
        if (fresh.isEmpty()) return Result.success()

        fresh.forEach { scored ->
            val previous = states[scored.job.dedupeKey]
            dao.upsert(
                (previous ?: JobStateEntity(scored.job.dedupeKey)).copy(notified = true)
            )
        }

        val top = fresh.first()
        val demoSuffix = if (source.isDemo) " (demonstração)" else ""
        val text = if (fresh.size == 1) {
            "${top.job.title} — ${top.job.neighborhood}, ${top.job.city} " +
                "(${top.score}% de compatibilidade)$demoSuffix"
        } else {
            "${fresh.size} vagas novas nas suas áreas. Destaque: " +
                "${top.job.title} (${top.score}%)$demoSuffix"
        }
        Notifications.notify(context, "Nova vaga compatível em BH", text)
        return Result.success()
    }
}
