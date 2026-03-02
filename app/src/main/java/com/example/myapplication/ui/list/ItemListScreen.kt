package com.example.myapplication.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.ItemProcessor
import com.example.myapplication.ListItem

@Composable
fun ItemListScreen() {
    val processor = remember { ItemProcessor() }
    val items = remember { processor.getSampleItems() }
    var selectedResult by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "任务列表",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items) { item ->
                ItemCard(
                    item = item,
                    onClick = {
                        val result = processor.processItemClick(item)
                        selectedResult = result
                        showDialog = true
                    }
                )
            }
        }
    }

    // 显示处理结果对话框
    if (showDialog && selectedResult != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("处理结果") },
            text = { Text(selectedResult!!) },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("确定")
                }
            }
        )
    }
}

@Composable
fun ItemCard(
    item: ListItem,
    onClick: () -> Unit
) {
    val icon: androidx.compose.ui.graphics.vector.ImageVector
    val color: Color
    
    when (item.type) {
        ListItem.ItemType.NORMAL -> {
            icon = Icons.Default.List
            color = Color.Gray
        }
        ListItem.ItemType.IMPORTANT -> {
            icon = Icons.Default.Star
            color = Color(0xFFFFA000)
        }
        ListItem.ItemType.WARNING -> {
            icon = Icons.Default.Warning
            color = Color(0xFFFF9800)
        }
        ListItem.ItemType.ERROR -> {
            icon = Icons.Default.Warning
            color = Color(0xFFF44336)
        }
        ListItem.ItemType.SUCCESS -> {
            icon = Icons.Default.CheckCircle
            color = Color(0xFF4CAF50)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(40.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium
                )
                if (item.description.isNotEmpty()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 类型标签
            AssistChip(
                onClick = { },
                label = { 
                    Text(
                        text = when (item.type) {
                            ListItem.ItemType.NORMAL -> "普通"
                            ListItem.ItemType.IMPORTANT -> "重要"
                            ListItem.ItemType.WARNING -> "警告"
                            ListItem.ItemType.ERROR -> "错误"
                            ListItem.ItemType.SUCCESS -> "成功"
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    labelColor = color
                )
            )
        }
    }
}