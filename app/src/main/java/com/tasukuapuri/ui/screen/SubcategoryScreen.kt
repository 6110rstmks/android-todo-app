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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tasukuapuri.data.Subcategory

@Composable
fun SubcategoryScreen(
    subcategories: List<Subcategory>,
    onAddSubcategory: (String) -> Unit,
    onSelectSubcategory: (Subcategory) -> Unit,
    onDeleteSubcategory: (Subcategory) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column {
        Row(modifier = Modifier.padding(16.dp)) {
            TextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("新しいサブカテゴリ") }
            )
            IconButton(onClick = {
                if (text.isNotBlank()) {
                    onAddSubcategory(text)
                    text = ""
                }
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
        LazyColumn {
            items(subcategories) { sub ->
                ListItem(
                    headlineContent = { Text(sub.name) },
                    modifier = Modifier.clickable { onSelectSubcategory(sub) },
                    trailingContent = {
                        IconButton(onClick = { onDeleteSubcategory(sub) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                )
            }
        }
    }
}
