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
            ListItem(8, "警告提示", "", ListItem.ItemType.WARNING) // 空描述分支
        )
    }
}