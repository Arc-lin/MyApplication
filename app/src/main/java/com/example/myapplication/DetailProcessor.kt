package com.example.myapplication

/**
 * 详情页面数据处理器
 * 新增功能用于测试增量覆盖率分析
 */
class DetailProcessor {

    /**
     * 处理详情页面数据
     * 包含多个条件分支
     */
    fun processDetail(item: ListItem, userType: UserType): DetailResult {
        return when (userType) {
            UserType.ADMIN -> processAsAdmin(item)
            UserType.VIP -> processAsVip(item)
            UserType.NORMAL -> processAsNormal(item)
            UserType.GUEST -> processAsGuest(item)
        }
    }

    private fun processAsAdmin(item: ListItem): DetailResult {
        // 管理员可以看到所有信息
        return if (item.type == ListItem.ItemType.ERROR) {
            DetailResult(
                title = "[ADMIN] ${item.title}",
                content = "${item.description}\n\nError Code: ${generateErrorCode(item)}",
                canEdit = true,
                canDelete = true,
                showDebugInfo = true
            )
        } else {
            DetailResult(
                title = "[ADMIN] ${item.title}",
                content = item.description,
                canEdit = true,
                canDelete = true,
                showDebugInfo = true
            )
        }
    }

    private fun processAsVip(item: ListItem): DetailResult {
        // VIP用户有编辑权限但不能删除
        val enhancedContent = when (item.type) {
            ListItem.ItemType.IMPORTANT -> "⭐ ${item.description}\n\n(Priority: High)"
            ListItem.ItemType.WARNING -> "⚠️ ${item.description}"
            else -> item.description
        }
        
        return DetailResult(
            title = "[VIP] ${item.title}",
            content = enhancedContent,
            canEdit = true,
            canDelete = false,
            showDebugInfo = false
        )
    }

    private fun processAsNormal(item: ListItem): DetailResult {
        // 普通用户只能查看
        return DetailResult(
            title = item.title,
            content = if (item.description.length > 100) {
                item.description.substring(0, 100) + "..."
            } else {
                item.description
            },
            canEdit = false,
            canDelete = false,
            showDebugInfo = false
        )
    }

    private fun processAsGuest(item: ListItem): DetailResult {
        // 游客只能看到标题
        return DetailResult(
            title = "🔒 ${item.title}",
            content = "Please login to view details",
            canEdit = false,
            canDelete = false,
            showDebugInfo = false
        )
    }

    private fun generateErrorCode(item: ListItem): String {
        return "ERR-${item.id}-${System.currentTimeMillis() % 10000}"
    }

    /**
     * 验证用户权限
     */
    fun validatePermission(userType: UserType, action: Action): Boolean {
        return when (action) {
            Action.VIEW -> true // 所有人都可以查看
            Action.EDIT -> userType == UserType.ADMIN || userType == UserType.VIP
            Action.DELETE -> userType == UserType.ADMIN
            Action.SHARE -> userType != UserType.GUEST
        }
    }

    /**
     * 格式化显示时间
     */
    fun formatTimestamp(timestamp: Long, format: TimeFormat): String {
        return when (format) {
            TimeFormat.SHORT -> {
                val hours = timestamp / (1000 * 60 * 60)
                "${hours}h ago"
            }
            TimeFormat.LONG -> {
                val date = java.util.Date(timestamp)
                java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                    .format(date)
            }
            TimeFormat.RELATIVE -> {
                val diff = System.currentTimeMillis() - timestamp
                when {
                    diff < 60000 -> "Just now"
                    diff < 3600000 -> "${diff / 60000} minutes ago"
                    diff < 86400000 -> "${diff / 3600000} hours ago"
                    else -> "${diff / 86400000} days ago"
                }
            }
        }
    }

    enum class UserType {
        ADMIN, VIP, NORMAL, GUEST
    }

    enum class Action {
        VIEW, EDIT, DELETE, SHARE
    }

    enum class TimeFormat {
        SHORT, LONG, RELATIVE
    }

    data class DetailResult(
        val title: String,
        val content: String,
        val canEdit: Boolean,
        val canDelete: Boolean,
        val showDebugInfo: Boolean
    )
    /**
     * 计算项目优先级分数 (新增功能 - 用于测试增量覆盖率)
     * 共10行代码，预期测试覆盖5行，达到50%增量覆盖率
     */
    fun calculatePriorityScore(item: ListItem, userType: UserType): Int {
        var score = item.id * 10
        if (userType == UserType.VIP) score += 50
        if (userType == UserType.ADMIN) score += 100
        if (item.type == ListItem.ItemType.IMPORTANT) score += 30
        if (item.type == ListItem.ItemType.ERROR) score += 20
        return score
    }

}