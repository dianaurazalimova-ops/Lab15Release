package com.example.lab14mvvm.todo

import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import com.example.lab14mvvm.R

// MVC: Activity является Controller, непосредственно меняет Model и вызывает render().
class TodoMvcActivity : ComponentActivity() {
    private val model = mutableListOf<Todo>()
    private var next = 1L
    private lateinit var input: EditText
    private lateinit var list: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 36, 20, 12) }
        root.addView(TextView(this).apply { text = "Список задач — MVC"; textSize = 24f })
        input = EditText(this).apply { id = R.id.todo_input; hint = "Новая задача" }; root.addView(input)
        root.addView(Button(this).apply { id = R.id.todo_add; text = "Добавить"; setOnClickListener {
            if (input.text.isNotBlank()) { model.add(Todo(next++, input.text.toString().trim())); input.text.clear(); render() }
        } })
        list = LinearLayout(this).apply { id = R.id.todo_list; orientation = LinearLayout.VERTICAL }
        root.addView(list); setContentView(root); render()
    }
    private fun render() { list.removeAllViews(); model.forEach { t ->
        list.addView(Button(this).apply { text = "${t.title}   ✕"; setOnClickListener { model.removeAll { it.id == t.id }; render() } })
    } }
}
