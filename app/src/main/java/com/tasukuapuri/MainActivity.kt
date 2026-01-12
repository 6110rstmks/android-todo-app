package com.tasukuapuri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tasukuapuri.data.TodoDatabase
import com.tasukuapuri.data.TodoRepository
import com.tasukuapuri.ui.screen.*
import com.tasukuapuri.ui.theme.TasukuapuriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TasukuapuriTheme {
                val context = LocalContext.current
                val database = TodoDatabase.getDatabase(context)
                val repository = TodoRepository(database.todoDao())
                val viewModel: TodoViewModel = viewModel(
                    factory = TodoViewModelFactory(repository)
                )
                TodoApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(viewModel: TodoViewModel) {
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedSubcategoryId by viewModel.selectedSubcategoryId.collectAsState()

    val categories by viewModel.categories.collectAsState()
    val subcategories by viewModel.subcategories.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            selectedSubcategoryId != null -> "タスク"
                            selectedCategory?.noSubcategory == true -> "タスク (カテゴリ直下)"
                            selectedCategory != null -> "サブカテゴリ"
                            else -> "カテゴリ"
                        }
                    )
                },
                navigationIcon = {
                    if (selectedCategory != null) {
                        IconButton(onClick = {
                            if (selectedSubcategoryId != null) {
                                viewModel.selectSubcategory(null)
                            } else {
                                viewModel.selectCategory(null)
                            }
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                selectedSubcategoryId != null || (selectedCategory != null && selectedCategory?.noSubcategory == true) -> {
                    TaskScreen(
                        tasks = tasks,
                        onAddTask = { viewModel.addTask(it) },
                        onToggleTask = { viewModel.toggleTask(it) },
                        onDeleteTask = { viewModel.deleteTask(it) }
                    )
                }
                selectedCategory != null -> {
                    SubcategoryScreen(
                        subcategories = subcategories,
                        onAddSubcategory = { viewModel.addSubcategory(it) },
                        onSelectSubcategory = { viewModel.selectSubcategory(it.id) },
                        onDeleteSubcategory = { viewModel.deleteSubcategory(it) }
                    )
                }
                else -> {
                    CategoryScreen(
                        categories = categories,
                        onAddCategory = { name, noSub -> viewModel.addCategory(name, noSub) },
                        onSelectCategory = { viewModel.selectCategory(it) },
                        onDeleteCategory = { viewModel.deleteCategory(it) }
                    )
                }
            }
        }
    }
}
