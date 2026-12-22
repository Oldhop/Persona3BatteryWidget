package com.oldhop.persona3battery

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.*
import android.graphics.*
import android.os.BatteryManager
import android.os.SystemClock
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*

class BatteryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        updateAll(context, manager, ids)
        scheduleNext(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        when (intent.action) {
            ACTION_MINUTE_UPDATE,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED -> {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, BatteryWidgetProvider::class.java)
                )

                if (ids.isNotEmpty()) {
                    updateAll(context, manager, ids)
                    scheduleNext(context)
                }
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(updatePendingIntent(context))
    }

    companion object {
        private const val ACTION_MINUTE_UPDATE =
            "com.oldhop.persona3battery.MINUTE_UPDATE"

        private const val INTERVAL = 60_000L

        private fun updatePendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, BatteryWidgetProvider::class.java).apply {
                action = ACTION_MINUTE_UPDATE
            }

            return PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun scheduleNext(context: Context) {
            val alarmManager =
                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            alarmManager.setExact(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + INTERVAL,
                updatePendingIntent(context)
            )
        }

        private fun updateAll(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray
        ) {
            val battery = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )

            val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
            val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val percent = if (scale > 0) {
                (level * 100 / scale).coerceIn(0, 100)
            } else {
                0
            }

            val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging =
                status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

            val label = when {
                status == BatteryManager.BATTERY_STATUS_FULL -> "FULLY CHARGED"
                charging -> "CHARGING"
                else -> "ON BATTERY"
            }

            val clock = SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(Date())

            ids.forEach { id ->
                val views = RemoteViews(
                    context.packageName,
                    R.layout.battery_widget
                )

                views.setTextViewText(R.id.percent, "$percent%")
                views.setTextViewText(R.id.status, label)
                views.setTextViewText(R.id.clock, clock)
                views.setImageViewBitmap(
                    R.id.gauge,
                    gauge(percent, charging)
                )

                val launch =
                    context.packageManager.getLaunchIntentForPackage(context.packageName)

                if (launch != null) {
                    val pi = PendingIntent.getActivity(
                        context,
                        0,
                        launch,
                        PendingIntent.FLAG_UPDATE_CURRENT or
                            PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_root, pi)
                }

                manager.updateAppWidget(id, views)
            }
        }

        private fun gauge(percent: Int, charging: Boolean): Bitmap {
            val bitmap = Bitmap.createBitmap(
                220,
                220,
                Bitmap.Config.ARGB_8888
            )

            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val rect = RectF(18f, 18f, 202f, 202f)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 13f
            paint.strokeCap = Paint.Cap.ROUND

            paint.color = 0xFF17345B.toInt()
            canvas.drawArc(rect, -90f, 360f, false, paint)

            paint.color = if (charging) {
                0xFF72F5FF.toInt()
            } else {
                0xFF36B9FF.toInt()
            }

            canvas.drawArc(
                rect,
                -90f,
                360f * percent / 100f,
                false,
                paint
            )

            paint.style = Paint.Style.FILL
            paint.color = 0xFFBDEEFF.toInt()
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.NORMAL
            )
            paint.textSize = 17f
            canvas.drawText("S.E.E.S.", 110f, 105f, paint)

            paint.color = 0xFF58D8FF.toInt()
            paint.textSize = 11f
            paint.typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )
            canvas.drawText("ENERGY", 110f, 125f, paint)

            return bitmap
        }
    }
}
