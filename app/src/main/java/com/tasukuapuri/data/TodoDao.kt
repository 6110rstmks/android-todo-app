package com.tasukuapuri.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    // Categories
    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    // Subcategories
    @Query("SELECT * FROM subcategories WHERE categoryId = :categoryId")
    fun getSubcategoriesForCategory(categoryId: Long): Flow<List<Subcategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubcategory(subcategory: Subcategory)

    @Delete
    suspend fun deleteSubcategory(subcategory: Subcategory)

    // Tasks
    @Query("SELECT * FROM tasks WHERE subcategoryId = :subcategoryId")
    fun getTasksForSubcategory(subcategoryId: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE categoryId = :categoryId")
    fun getTasksForCategory(categoryId: Long): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)
}
