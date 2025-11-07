package com.task.manager.viewModel

import android.app.Application
import androidx.lifecycle.*
import com.task.manager.data.Task
import com.task.manager.data.TaskDatabase
import com.task.manager.data.TaskRepository

import kotlinx.coroutines.launch


class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TaskRepository
    val allTasks: LiveData<List<Task>>


    private val _searchQuery = MutableLiveData<String>("")
    val searchResults: LiveData<List<Task>>


    init {
        val dao = TaskDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(dao)
        allTasks = repository.getAllTasks()


        searchResults = _searchQuery.switchMap { query ->
            if (query.isBlank()) repository.getAllTasks() else repository.searchTasks(query)
        }
    }


    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }


    fun insert(task: Task, onComplete: (() -> Unit)? = null) = viewModelScope.launch {
        repository.insert(task)
        onComplete?.invoke()
    }


    fun update(task: Task, onComplete: (() -> Unit)? = null) = viewModelScope.launch {
        repository.update(task)
        onComplete?.invoke()
    }


    fun delete(task: Task, onComplete: (() -> Unit)? = null) = viewModelScope.launch {
        repository.delete(task)
        onComplete?.invoke()
    }
}
