package com.oldhop.persona3battery
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.*
import android.graphics.*
import android.os.BatteryManager
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.*
class BatteryWidgetProvider : AppWidgetProvider() {
 override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = updateAll(context, manager, ids)
 override fun onReceive(context: Context, intent: Intent) {
  super.onReceive(context, intent)
  if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_POWER_CONNECTED || intent.action == Intent.ACTION_POWER_DISCONNECTED) {
   val mgr = AppWidgetManager.getInstance(context)
   updateAll(context, mgr, mgr.getAppWidgetIds(ComponentName(context, BatteryWidgetProvider::class.java)))
  }
 }
 companion object {
  private fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
   val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
   val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
   val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
   val percent = if (scale > 0) (level * 100 / scale).coerceIn(0,100) else 0
   val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
   val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
   val label = when { status == BatteryManager.BATTERY_STATUS_FULL -> "FULLY CHARGED"; charging -> "CHARGING"; else -> "ON BATTERY" }
   val clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
   ids.forEach { id ->
    val views = RemoteViews(context.packageName, R.layout.battery_widget)
    views.setTextViewText(R.id.percent, "$percent%")
    views.setTextViewText(R.id.status, label)
    views.setTextViewText(R.id.clock, clock)
    views.setImageViewBitmap(R.id.gauge, gauge(percent, charging))
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
    if (launch != null) {
     val pi = PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
     views.setOnClickPendingIntent(R.id.widget_root, pi)
    }
    manager.updateAppWidget(id, views)
   }
  }
  private fun gauge(percent: Int, charging: Boolean): Bitmap {
   val b = Bitmap.createBitmap(220,220,Bitmap.Config.ARGB_8888); val c = Canvas(b); val p = Paint(Paint.ANTI_ALIAS_FLAG)
   val r = RectF(18f,18f,202f,202f); p.style = Paint.Style.STROKE; p.strokeWidth = 13f; p.strokeCap = Paint.Cap.ROUND
   p.color = 0xFF17345B.toInt(); c.drawArc(r,-90f,360f,false,p)
   p.color = if (charging) 0xFF72F5FF.toInt() else 0xFF36B9FF.toInt(); c.drawArc(r,-90f,360f*percent/100f,false,p)
   p.style = Paint.Style.FILL; p.color = 0xFFBDEEFF.toInt(); p.textAlign = Paint.Align.CENTER
   p.typeface = Typeface.create("sans-serif-medium",Typeface.NORMAL); p.textSize = 17f; c.drawText("S.E.E.S.",110f,105f,p)
   p.color = 0xFF58D8FF.toInt(); p.textSize = 11f; p.typeface = Typeface.create("sans-serif",Typeface.BOLD); c.drawText("ENERGY",110f,125f,p)
   return b
  }
 }
}
