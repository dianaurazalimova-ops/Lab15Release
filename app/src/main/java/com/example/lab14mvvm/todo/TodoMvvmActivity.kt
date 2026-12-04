package com.example.lab14mvvm.todo

import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lab14mvvm.R
import kotlinx.coroutines.launch

// MVVM: UI делегирует действия ViewModel, получает StateFlow; состояние живёт при повороте.
class TodoMvvmActivity : ComponentActivity() {
    private val vm: TodoViewModel by viewModels { viewModelFactory { initializer { TodoViewModel(InMemoryTodoRepository()) } } }
    private lateinit var input: EditText
    private lateinit var list: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 36, 20, 12) }
        root.addView(TextView(this).apply { text = "Список задач — MVVM"; textSize = 24f })
        input = EditText(this).apply { id = R.id.todo_input; hint = "Новая задача" }; root.addView(input)
        root.addView(Button(this).apply { id = R.id.todo_add; text = "Добавить"; setOnClickListener { vm.onAdd(input.text.toString()); input.text.clear() } })
        list = LinearLayout(this).apply { id = R.id.todo_list; orientation = LinearLayout.VERTICAL }
        root.addView(list); setContentView(root)
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { vm.state.collect { items ->
            list.removeAllViews(); items.forEach { t -> list.addView(Button(this@TodoMvvmActivity).apply { text = "${t.title}   ✕"; setOnClickListener { vm.onDelete(t.id) } }) }
        } } }
    }
}
