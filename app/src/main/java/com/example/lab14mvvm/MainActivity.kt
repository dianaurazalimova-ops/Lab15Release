package com.example.lab14mvvm

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.fragment.app.FragmentActivity
import com.example.lab14mvvm.todo.TodoMvcActivity
import com.example.lab14mvvm.todo.TodoMvvmActivity
import com.example.lab14mvvm.ui.MeasurementFragment

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 24, 22, 10) }
        layout.addView(TextView(this).apply { text = "ЛР14 — MVVM и тестирование"; textSize = 23f })
        layout.addView(Button(this).apply { text = "Журнал измерений (MVVM)"; setOnClickListener { openMeasurements() } })
        layout.addView(Button(this).apply { text = "Список задач — MVC"; setOnClickListener { startActivity(Intent(this@MainActivity, TodoMvcActivity::class.java)) } })
        layout.addView(Button(this).apply { text = "Список задач — MVVM"; setOnClickListener { startActivity(Intent(this@MainActivity, TodoMvvmActivity::class.java)) } })
        layout.addView(TextView(this).apply { text = "Поверни устройство: init ViewModel не должен повторяться. В Logcat фильтр Lab14VM."; textSize = 14f })
        val frame = android.widget.FrameLayout(this).apply { id = 0x0F140001 }
        layout.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(layout)
        if (savedInstanceState == null) supportFragmentManager.beginTransaction().replace(frame.id, MeasurementFragment()).commit()
    }
    private fun openMeasurements() {
        // Журнал уже показан ниже кнопок на главном экране.
        Toast.makeText(this, "Журнал измерений открыт ниже", Toast.LENGTH_SHORT).show()
    }
}
