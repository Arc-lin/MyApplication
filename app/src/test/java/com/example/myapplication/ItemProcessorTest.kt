package com.example.myapplication

import org.junit.Test
import org.junit.Assert.*

/**
 * ItemProcessor 单元测试
 * 
 * 注意：这个测试故意不覆盖所有分支，用于演示不完全覆盖的覆盖率报告
 */
class ItemProcessorTest {
    
    private val processor = ItemProcessor()
    
    @Test
    fun testProcessNormalItem() {
        // 测试普通项处理
        val item = ListItem(1, "测试任务", "描述", ListItem.ItemType.NORMAL)
        val result = processor.processItemClick(item)
        
        assertTrue(result.contains("Normal"))
        assertTrue(result.contains("测试任务"))
    }
    
    @Test
    fun testProcessImportantItem() {
        // 测试重要项处理（ID > 0 分支）
        val item = ListItem(100, "重要任务", "描述", ListItem.ItemType.IMPORTANT)
        val result = processor.processItemClick(item)
        
        assertTrue(result.contains("Important"))
        assertTrue(result.contains("#100"))
    }
    
    @Test
    fun testProcessWarningItem_withDescription() {
        // 测试警告项（有描述，长度 < 50 分支）
        val item = ListItem(3, "警告", "短描述", ListItem.ItemType.WARNING)
        val result = processor.processItemClick(item)
        
        assertTrue(result.contains("Warning"))
        assertTrue(result.contains("短描述"))
    }
    
    @Test
    fun testProcessSuccessItem() {
        // 测试成功项
        val item = ListItem(5, "成功任务", "", ListItem.ItemType.SUCCESS)
        val result = processor.processItemClick(item)
        
        assertTrue(result.contains("Success"))
        assertTrue(result.contains("成功任务"))
    }
    
    @Test
    fun testProcessItems() {
        // 测试批量处理
        val items = listOf(
            ListItem(1, "任务1", "", ListItem.ItemType.NORMAL),
            ListItem(2, "任务2", "", ListItem.ItemType.SUCCESS)
        )
        
        val results = processor.processItems(items)
        
        assertEquals(2, results.size)
        assertTrue(results[0].contains("Normal"))
        assertTrue(results[1].contains("Success"))
    }
    
    // ========== 新增方法的测试（部分覆盖） ==========
    
    @Test
    fun testFilterItems_All() {
        // 测试过滤所有项
        val items = processor.getSampleItems()
        val result = processor.filterItems(items, ItemProcessor.FilterType.ALL)
        
        assertEquals(items.size, result.size)
    }
    
    @Test
    fun testFilterItems_ByKeyword() {
        // 测试按关键词过滤
        val items = listOf(
            ListItem(1, "任务一", "描述", ListItem.ItemType.NORMAL),
            ListItem(2, "任务二", "关键词在这里", ListItem.ItemType.NORMAL)
        )
        val result = processor.filterItems(items, ItemProcessor.FilterType.BY_KEYWORD, "关键词")
        
        assertEquals(1, result.size)
        assertEquals("任务二", result[0].title)
    }
    
    @Test
    fun testCalculateStats() {
        // 测试统计计算
        val items = listOf(
            ListItem(1, "任务1", "", ListItem.ItemType.NORMAL),
            ListItem(2, "任务2", "", ListItem.ItemType.SUCCESS),
            ListItem(3, "任务3", "", ListItem.ItemType.ERROR)
        )
        val stats = processor.calculateStats(items)
        
        assertEquals(3, stats.total)
        assertEquals(1, stats.success)
        assertEquals(1, stats.error)
        assertEquals(1, stats.normal)
        assertTrue(stats.hasErrors)
        assertTrue(stats.requiresAttention)
    }
    
    // 注意：以下测试被故意省略，导致不完全覆盖：
    // ========== 原有未覆盖的方法 ==========
    // - testProcessImportantItem_invalidId (重要项 ID <= 0 分支)
    // - testProcessWarningItem_emptyDescription (警告项空描述分支)
    // - testProcessWarningItem_longDescription (警告项长描述分支)
    // - testProcessErrorItem (错误项处理分支)
    // - testProcessErrorItem_critical (错误项 critical 异常分支)
    
    // ========== 新增未覆盖的方法 ==========
    // - testFilterItems_HighPriority() - 高优先级过滤
    // - testFilterItems_Completed() - 已完成过滤
    // - testFilterItems_Pending() - 待处理过滤
    // - testFilterItems_ByKeyword_Empty() - 空关键词分支
    // - testCalculateStats_Empty() - 空列表统计
}