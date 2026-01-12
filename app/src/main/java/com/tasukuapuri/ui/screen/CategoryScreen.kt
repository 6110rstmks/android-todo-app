package com.tasukuapuri.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tasukuapuri.data.Category

@Composable
fun CategoryScreen(
    categories: List<Category>,
    onAddCategory: (String, Boolean) -> Unit,
    onSelectCategory: (Category) -> Unit,
    onDeleteCategory: (Category) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var noSubcategory by remember { mutableStateOf(false) }

    Column {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("新しいカテゴリ") }
                )
                IconButton(onClick = {
                    if (text.isNotBlank()) {
                        onAddCategory(text, noSubcategory)
                        text = ""
                        noSubcategory = false
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Checkbox(
                    checked = noSubcategory,
                    onCheckedChange = { noSubcategory = it }
                )
                Text("サブカテゴリを持たない", modifier = Modifier.clickable { noSubcategory = !noSubcategory })
            }
        }
        LazyColumn {
            items(categories) { category ->
                ListItem(
                    headlineContent = { Text(category.name) },
                    supportingContent = { if (category.noSubcategory) Text("サブカテゴリなし") },
                    modifier = Modifier.clickable { onSelectCategory(category) },
                    trailingContent = {
                        IconButton(onClick = { onDeleteCategory(category) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }
}
