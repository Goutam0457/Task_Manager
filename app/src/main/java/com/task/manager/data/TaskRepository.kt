package com.task.manager.data

import androidx.lifecycle.LiveData


 class TaskRepository(private val dao: TaskDao) {
    fun getAllTasks(): LiveData<List<Task>> = dao.getAllTasks()
    suspend fun insert(task: Task) = dao.insert(task)
    suspend fun update(task: Task) = dao.update(task)
    suspend fun delete(task: Task) = dao.delete(task)
    fun searchTasks(query: String): LiveData<List<Task>> = dao.searchTasks("%$query%")
}