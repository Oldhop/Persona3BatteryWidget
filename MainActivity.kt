package com.oldhop.persona3battery
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.TextView
class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContentView(TextView(this).apply {
   text = "PERSONA 3 // BATTERY SYSTEM\n\nAgregá P3 Battery desde la lista de widgets de tu pantalla de inicio.\n\nNo necesita permisos especiales: Android proporciona el nivel de batería."
   textSize = 17f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; setPadding(28,28,28,28); setBackgroundColor(Color.rgb(5,15,38))
  })
 }
}
