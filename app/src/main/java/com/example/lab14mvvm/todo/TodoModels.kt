package com.example.lab14mvvm.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Прототип списка задач: одинаковый функционал MVC и MVVM, разная организация логики.
data class Todo(val id: Long, val title: String)
interface TodoRepository {
    val tasks: StateFlow<List<Todo>>
    fun add(text: String)
    fun remove(id: Long)
}
class InMemoryTodoRepository : TodoRepository {
    private val items = MutableStateFlow<List<Todo>>(emptyList())
    override val tasks: StateFlow<List<Todo>> = items.asStateFlow()
    private var nextId = 1L
    override fun add(text: String) { if (text.isNotBlank()) items.update { it + Todo(nextId++, text.trim()) } }
    override fun remove(id: Long) { items.update { xs -> xs.filterNot { it.id == id } } }
}
class TodoViewModel(private val repository: TodoRepository) : ViewModel() {
    val state: StateFlow<List<Todo>> = repository.tasks
    fun onAdd(text: String) { repository.add(text) }
    fun onDelete(id: Long) { repository.remove(id) }
}
