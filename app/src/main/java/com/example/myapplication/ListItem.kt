package com.example.myapplication

/**
 * 列表项数据类
 */
data class ListItem(
    val id: Int,
    val title: String,
    val description: String,
    val type: ItemType
) {
    enum class ItemType {
        NORMAL,      // 普通项
        IMPORTANT,   // 重要项
        WARNING,     // 警告项
        ERROR,       // 错误项
        SUCCESS      // 成功项
    }
}

/**
 * 列表项处理器 - 包含不同分支逻辑
 */
class ItemProcessor {
    
    /**
     * 处理不同类型的列表项点击
     * 包含多个分支，用于测试覆盖率
     */
    fun processItemClick(item: ListItem): String {
        return when (item.type) {
            ListItem.ItemType.NORMAL -> handleNormalItem(item)
            ListItem.ItemType.IMPORTANT -> handleImportantItem(item)
            ListItem.ItemType.WARNING -> handleWarningItem(item)
            ListItem.ItemType.ERROR -> handleErrorItem(item)
            ListItem.ItemType.SUCCESS -> handleSuccessItem(item)
        }
    }
    
    private fun handleNormalItem(item: ListItem): String {
        // 普通项处理逻辑
        return "Normal: ${item.title}"
    }
    
    private fun handleImportantItem(item: ListItem): String {
        // 重要项处理逻辑 - 包含额外检查
        return if (item.id > 0) {
            "Important (#${item.id}): ${item.title}"
        } else {
            "Important (Invalid ID): ${item.title}"
        }
    }
    
    private fun handleWarningItem(item: ListItem): String {
        // 警告项处理逻辑 - 包含多个分支
        return when {
            item.description.isEmpty() -> "Warning: ${item.title} (No description)"
            item.description.length > 50 -> "Warning: ${item.title} (Long description)"
            else -> "Warning: ${item.title} - ${item.description}"
        }
    }
    
    private fun handleErrorItem(item: ListItem): String {
        // 错误项处理逻辑 - 抛出异常分支
        return if (item.title.contains("critical", ignoreCase = true)) {
            throw IllegalStateException("Critical error occurred for item: ${item.id}")
        } else {
            "Error handled: ${item.title}"
        }
    }
    
    private fun handleSuccessItem(item: ListItem): String {
        // 成功项处理逻辑
        val timestamp = System.currentTimeMillis()
        return "Success [${timestamp}]: ${item.title} processed successfully"
    }
    
    /**
     * 批量处理列表项
     * 用于测试循环覆盖
     */
    fun processItems(items: List<ListItem>): List<String> {
        val results = mutableListOf<String>()
        for (item in items) {
            try {
                val result = processItemClick(item)
                results.add(result)
            } catch (e: Exception) {
                results.add("Exception: ${e.message}")
            }
        }
        return results
    }
    
    /**
     * 获取示例数据
     */
    fun getSampleItems(): List<ListItem> {
        return listOf(
            ListItem(1, "普通任务", "这是一个普通任务项", ListItem.ItemType.NORMAL),
            ListItem(2, "重要会议", "下午3点项目评审", ListItem.ItemType.IMPORTANT),
            ListItem(3, "警告信息", "存储空间不足", ListItem.ItemType.WARNING),
            ListItem(4, "错误报告", "网络连接失败", ListItem.ItemType.ERROR),
            ListItem(5, "成功通知", "数据同步完成", ListItem.ItemType.SUCCESS),
            ListItem(6, "普通任务2", "另一个普通任务", ListItem.ItemType.NORMAL),
            ListItem(7, "重要更新", "系统版本更新", ListItem.ItemType.IMPORTANT),
            ListItem(8, "警告提示", "", ListItem.ItemType.WARNING), // 空描述分支
            ListItem(9, "部署完成", "生产环境部署成功", ListItem.ItemType.SUCCESS),
            ListItem(10, "代码审查", "PR #42 等待审查", ListItem.ItemType.IMPORTANT),
            ListItem(11, "磁盘告警", "服务器磁盘使用率超过90%，请及时清理以避免服务中断", ListItem.ItemType.WARNING),
            ListItem(12, "critical故障", "数据库连接池耗尽", ListItem.ItemType.ERROR)
        )
    }

    /**
     * 根据条件过滤列表项（新增方法）
     * 用于测试增量覆盖率分析
     */
    fun filterItems(
        items: List<ListItem>,
        filterType: FilterType,
        keyword: String? = null
    ): List<ListItem> {
        return when (filterType) {
            FilterType.ALL -> items
            FilterType.HIGH_PRIORITY -> items.filter { 
                it.type == ListItem.ItemType.IMPORTANT || 
                it.type == ListItem.ItemType.ERROR 
            }
            FilterType.COMPLETED -> items.filter { 
                it.type == ListItem.ItemType.SUCCESS 
            }
            FilterType.PENDING -> items.filter { 
                it.type != ListItem.ItemType.SUCCESS 
            }
            FilterType.BY_KEYWORD -> {
                if (keyword.isNullOrEmpty()) {
                    emptyList()
                } else {
                    items.filter { 
                        it.title.contains(keyword, ignoreCase = true) ||
                        it.description.contains(keyword, ignoreCase = true)
                    }
                }
            }
        }
    }

    /**
     * 计算任务统计信息（新增方法）
     */
    fun calculateStats(items: List<ListItem>): TaskStats {
        val total = items.size
        val important = items.count { it.type == ListItem.ItemType.IMPORTANT }
        val warning = items.count { it.type == ListItem.ItemType.WARNING }
        val error = items.count { it.type == ListItem.ItemType.ERROR }
        val success = items.count { it.type == ListItem.ItemType.SUCCESS }
        val normal = items.count { it.type == ListItem.ItemType.NORMAL }
        
        val completionRate = if (total > 0) {
            (success.toDouble() / total) * 100
        } else 0.0
        
        val hasErrors = error > 0
        val requiresAttention = important > 0 || warning > 0 || error > 0
        
        return TaskStats(
            total = total,
            important = important,
            warning = warning,
            error = error,
            success = success,
            normal = normal,
            completionRate = completionRate,
            hasErrors = hasErrors,
            requiresAttention = requiresAttention
        )
    }

    enum class FilterType {
        ALL, HIGH_PRIORITY, COMPLETED, PENDING, BY_KEYWORD
    }

    data class TaskStats(
        val total: Int,
        val important: Int,
        val warning: Int,
        val error: Int,
        val success: Int,
        val normal: Int,
        val completionRate: Double,
        val hasErrors: Boolean,
        val requiresAttention: Boolean
    )
}