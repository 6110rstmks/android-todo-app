package com.tasukuapuri.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tasukuapuri.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(private val repository: TodoRepository) : ViewModel() {

    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory

    val subcategories: StateFlow<List<Subcategory>> = _selectedCategory
        .flatMapLatest { category ->
            if (category != null && !category.noSubcategory) {
                repository.getSubcategories(category.id)
            } else {
                MutableStateFlow(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSubcategoryId = MutableStateFlow<Long?>(null)
    val selectedSubcategoryId: StateFlow<Long?> = _selectedSubcategoryId

    val tasks: StateFlow<List<Task>> = _selectedCategory
        .flatMapLatest { category ->
            _selectedSubcategoryId.flatMapLatest { subId ->
                when {
                    subId != null -> repository.getTasksForSubcategory(subId)
                    category != null && category.noSubcategory -> repository.getTasksForCategory(category.id)
                    else -> MutableStateFlow(emptyList())
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
        _selectedSubcategoryId.value = null
    }

    fun selectSubcategory(id: Long?) {
        _selectedSubcategoryId.value = id
    }

    fun addCategory(name: String, noSubcategory: Boolean) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, noSubcategory = noSubcategory))
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun addSubcategory(name: String) {
        val categoryId = _selectedCategory.value?.id ?: return
        viewModelScope.launch {
            repository.insertSubcategory(Subcategory(categoryId = categoryId, name = name))
        }
    }

    fun deleteSubcategory(subcategory: Subcategory) {
        viewModelScope.launch {
            repository.deleteSubcategory(subcategory)
        }
    }

    fun addTask(title: String) {
        val category = _selectedCategory.value ?: return
        val subId = _selectedSubcategoryId.value
        viewModelScope.launch {
            if (subId != null) {
                repository.insertTask(Task(subcategoryId = subId, title = title))
            } else if (category.noSubcategory) {
                repository.insertTask(Task(categoryId = category.id, title = title))
            }
        }
    }

    fun toggleTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
