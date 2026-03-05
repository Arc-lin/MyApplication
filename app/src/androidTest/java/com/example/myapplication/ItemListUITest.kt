package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.myapplication.ui.list.ItemListScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * UI 自动化测试 - 测试列表项点击交互
 * 覆盖新增的列表项（id 9-12）
 */
@RunWith(AndroidJUnit4::class)
class ItemListUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testListDisplaysAllItems() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ItemListScreen()
            }
        }

        // 验证原有项存在
        composeTestRule.onNodeWithText("普通任务").assertIsDisplayed()
        composeTestRule.onNodeWithText("重要会议").assertIsDisplayed()

        // 滚动到新增项并验证
        composeTestRule.onNodeWithText("部署完成").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("代码审查").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("磁盘告警").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("critical故障").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun testClickDeploySuccess() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ItemListScreen()
            }
        }

        // 滚动到"部署完成"并点击
        composeTestRule.onNodeWithText("部署完成").performScrollTo().performClick()

        // 验证对话框显示处理结果
        composeTestRule.onNodeWithText("处理结果").assertIsDisplayed()
        // SUCCESS 类型会显示 "Success [timestamp]: 部署完成 processed successfully"
        composeTestRule.onNodeWithText("确定").assertIsDisplayed()

        // 关闭对话框
        composeTestRule.onNodeWithText("确定").performClick()
        composeTestRule.onNodeWithText("处理结果").assertDoesNotExist()
    }

    @Test
    fun testClickCodeReview() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ItemListScreen()
            }
        }

        // 滚动到"代码审查"并点击 (IMPORTANT 类型，id > 0)
        composeTestRule.onNodeWithText("代码审查").performScrollTo().performClick()

        // 验证对话框出现
        composeTestRule.onNodeWithText("处理结果").assertIsDisplayed()
        composeTestRule.onNodeWithText("确定").performClick()
    }

    @Test
    fun testClickDiskWarning() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ItemListScreen()
            }
        }

        // 滚动到"磁盘告警"并点击 (WARNING 类型，长描述 > 50 字符)
        composeTestRule.onNodeWithText("磁盘告警").performScrollTo().performClick()

        // 验证对话框出现
        composeTestRule.onNodeWithText("处理结果").assertIsDisplayed()
        composeTestRule.onNodeWithText("确定").performClick()
    }

    @Test
    fun testClickNormalTask() {
        composeTestRule.setContent {
            MyApplicationTheme {
                ItemListScreen()
            }
        }

        // 点击第一个普通项
        composeTestRule.onNodeWithText("普通任务").performClick()

        // 验证对话框显示
        composeTestRule.onNodeWithText("处理结果").assertIsDisplayed()
        composeTestRule.onNodeWithText("确定").performClick()
    }
}
