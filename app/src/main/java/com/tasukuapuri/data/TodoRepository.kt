package com.tasukuapuri.data

import kotlinx.coroutines.flow.Flow

class TodoRepository(private val todoDao: TodoDao) {
    val allCategories: Flow<List<Category>> = todoDao.getAllCategories()

    fun getSubcategories(categoryId: Long): Flow<List<Subcategory>> =
        todoDao.getSubcategoriesForCategory(categoryId)

    fun getTasksForSubcategory(subcategoryId: Long): Flow<List<Task>> =
        todoDao.getTasksForSubcategory(subcategoryId)

    fun getTasksForCategory(categoryId: Long): Flow<List<Task>> =
        todoDao.getTasksForCategory(categoryId)

    suspend fun insertCategory(category: Category) = todoDao.insertCategory(category)
    suspend fun deleteCategory(category: Category) = todoDao.deleteCategory(category)

    suspend fun insertSubcategory(subcategory: Subcategory) = todoDao.insertSubcategory(subcategory)
    suspend fun deleteSubcategory(subcategory: Subcategory) = todoDao.deleteSubcategory(subcategory)

    suspend fun insertTask(task: Task) = todoDao.insertTask(task)
    suspend fun updateTask(task: Task) = todoDao.updateTask(task)
    suspend fun deleteTask(task: Task) = todoDao.deleteTask(task)
}
