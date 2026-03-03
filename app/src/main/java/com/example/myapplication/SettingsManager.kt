package com.example.myapplication

import android.content.Context
import android.content.SharedPreferences

/**
 * 设置管理器
 * 新增功能用于测试增量覆盖率分析
 */
class SettingsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "app_settings", 
        Context.MODE_PRIVATE
    )

    /**
     * 保存设置值
     * 包含类型检查和验证逻辑
     */
    fun saveSetting(key: String, value: Any): Boolean {
        return when (value) {
            is String -> {
                if (value.length > 1000) {
                    saveLargeString(key, value)
                } else {
                    prefs.edit().putString(key, value).apply()
                    true
                }
            }
            is Int -> {
                if (value < 0) {
                    saveNegativeInt(key, value)
                } else {
                    prefs.edit().putInt(key, value).apply()
                    true
                }
            }
            is Boolean -> {
                prefs.edit().putBoolean(key, value).apply()
                true
            }
            is Long -> {
                prefs.edit().putLong(key, value).apply()
                true
            }
            is Float -> {
                if (value.isNaN() || value.isInfinite()) {
                    false
                } else {
                    prefs.edit().putFloat(key, value).apply()
                    true
                }
            }
            is Set<*> -> {
                @Suppress("UNCHECKED_CAST")
                val stringSet = value as? Set<String>
                if (stringSet != null) {
                    prefs.edit().putStringSet(key, stringSet).apply()
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }

    private fun saveLargeString(key: String, value: String): Boolean {
        // 分段保存大字符串
        val chunks = value.chunked(1000)
        prefs.edit().putInt("${key}_chunks", chunks.size).apply()
        chunks.forEachIndexed { index, chunk ->
            prefs.edit().putString("${key}_$index", chunk).apply()
        }
        return true
    }

    private fun saveNegativeInt(key: String, value: Int): Boolean {
        // 特殊处理负数
        prefs.edit().putInt("${key}_negative", value).apply()
        return true
    }

    /**
     * 读取设置值
     */
    @Suppress("UNCHECKED_CAST")
    fun <T> getSetting(key: String, defaultValue: T): T {
        return when (defaultValue) {
            is String -> prefs.getString(key, defaultValue) as T
            is Int -> prefs.getInt(key, defaultValue) as T
            is Boolean -> prefs.getBoolean(key, defaultValue) as T
            is Long -> prefs.getLong(key, defaultValue) as T
            is Float -> prefs.getFloat(key, defaultValue) as T
            is Set<*> -> prefs.getStringSet(key, defaultValue as Set<String>) as T
            else -> defaultValue
        }
    }

    /**
     * 验证设置值
     */
    fun validateSetting(key: String, value: Any): ValidationResult {
        return when {
            key.isEmpty() -> ValidationResult.Error("Key cannot be empty")
            key.length > 100 -> ValidationResult.Error("Key too long")
            value is String && value.contains("\u0000") -> 
                ValidationResult.Error("String contains null character")
            value is Int && value > Int.MAX_VALUE / 2 -> 
                ValidationResult.Warning("Value might overflow")
            value is Float && (value.isNaN() || value.isInfinite()) -> 
                ValidationResult.Error("Invalid float value")
            key.startsWith("system_") -> 
                ValidationResult.Error("Reserved key prefix")
            key.startsWith("internal_") && value !is String -> 
                ValidationResult.Warning("Internal keys should use String values")
            else -> ValidationResult.Success
        }
    }

    /**
     * 批量保存设置
     */
    fun saveSettingsBatch(settings: Map<String, Any>): BatchResult {
        var successCount = 0
        var failedCount = 0
        val failedKeys = mutableListOf<String>()

        settings.forEach { (key, value) ->
            val validation = validateSetting(key, value)
            when (validation) {
                is ValidationResult.Success -> {
                    if (saveSetting(key, value)) {
                        successCount++
                    } else {
                        failedCount++
                        failedKeys.add(key)
                    }
                }
                is ValidationResult.Warning -> {
                    // 警告但仍尝试保存
                    if (saveSetting(key, value)) {
                        successCount++
                    } else {
                        failedCount++
                        failedKeys.add(key)
                    }
                }
                is ValidationResult.Error -> {
                    failedCount++
                    failedKeys.add(key)
                }
            }
        }

        return BatchResult(successCount, failedCount, failedKeys)
    }

    /**
     * 清除设置
     */
    fun clearSettings(scope: ClearScope): Int {
        return when (scope) {
            ClearScope.ALL -> {
                val count = prefs.all.size
                prefs.edit().clear().apply()
                count
            }
            ClearScope.USER -> {
                val userKeys = prefs.all.keys.filter { !it.startsWith("system_") }
                userKeys.forEach { prefs.edit().remove(it).apply() }
                userKeys.size
            }
            ClearScope.SYSTEM -> {
                val systemKeys = prefs.all.keys.filter { it.startsWith("system_") }
                systemKeys.forEach { prefs.edit().remove(it).apply() }
                systemKeys.size
            }
            ClearScope.INTERNAL -> {
                val internalKeys = prefs.all.keys.filter { it.startsWith("internal_") }
                internalKeys.forEach { prefs.edit().remove(it).apply() }
                internalKeys.size
            }
        }
    }

    /**
     * 导出设置
     */
    fun exportSettings(format: ExportFormat): String {
        val allSettings = prefs.all
        return when (format) {
            ExportFormat.JSON -> {
                val jsonBuilder = StringBuilder("{")
                allSettings.entries.forEachIndexed { index, entry ->
                    jsonBuilder.append("\"${entry.key}\": \"${entry.value}\"")
                    if (index < allSettings.size - 1) {
                        jsonBuilder.append(", ")
                    }
                }
                jsonBuilder.append("}")
                jsonBuilder.toString()
            }
            ExportFormat.XML -> {
                val xmlBuilder = StringBuilder("<settings>")
                allSettings.forEach { (key, value) ->
                    xmlBuilder.append("<entry key=\"$key\">$value</entry>")
                }
                xmlBuilder.append("</settings>")
                xmlBuilder.toString()
            }
            ExportFormat.PROPERTIES -> {
                val propBuilder = StringBuilder()
                allSettings.forEach { (key, value) ->
                    propBuilder.append("$key=$value\n")
                }
                propBuilder.toString()
            }
        }
    }

    /**
     * 获取设置统计
     */
    fun getSettingsStats(): SettingsStats {
        val all = prefs.all
        val stringCount = all.values.count { it is String }
        val intCount = all.values.count { it is Int }
        val boolCount = all.values.count { it is Boolean }
        val longCount = all.values.count { it is Long }
        val floatCount = all.values.count { it is Float }
        val setCount = all.values.count { it is Set<*> }
        val otherCount = all.size - stringCount - intCount - boolCount - longCount - floatCount - setCount

        return SettingsStats(
            total = all.size,
            stringCount = stringCount,
            intCount = intCount,
            boolCount = boolCount,
            longCount = longCount,
            floatCount = floatCount,
            setCount = setCount,
            otherCount = otherCount
        )
    }

    // 密封类定义
    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Warning(val message: String) : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }

    data class BatchResult(
        val successCount: Int,
        val failedCount: Int,
        val failedKeys: List<String>
    )

    data class SettingsStats(
        val total: Int,
        val stringCount: Int,
        val intCount: Int,
        val boolCount: Int,
        val longCount: Int,
        val floatCount: Int,
        val setCount: Int,
        val otherCount: Int
    )

    enum class ClearScope {
        ALL, USER, SYSTEM, INTERNAL
    }

    enum class ExportFormat {
        JSON, XML, PROPERTIES
    }
}