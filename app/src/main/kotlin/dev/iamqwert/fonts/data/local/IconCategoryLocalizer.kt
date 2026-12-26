package dev.iamqwert.fonts.data.local

import java.util.Locale

object IconCategoryLocalizer {
    private val zhCnMap: Map<String, String> = mapOf(
        "action" to "操作",
        "actions" to "操作",
        "activities" to "活动",
        "alert" to "提醒",
        "alerts" to "提醒",
        "android" to "Android",
        "audio & video" to "影音",
        "audio&video" to "影音",
        "av" to "影音",
        "brand" to "品牌",
        "brands" to "品牌",
        "business" to "商务",
        "business & payment" to "商务与支付",
        "business & payments" to "商务与支付",
        "common" to "常用",
        "common action" to "常用操作",
        "common actions" to "常用操作",
        "communicate" to "通讯",
        "communication" to "通讯",
        "content" to "内容",
        "design" to "设计",
        "device" to "设备",
        "devices" to "设备",
        "editor" to "编辑",
        "file" to "文件",
        "files" to "文件",
        "hardware" to "硬件",
        "health" to "健康",
        "home" to "家居",
        "household" to "居家生活",
        "image" to "图像",
        "images" to "图像",
        "maps" to "地图",
        "navigation" to "导航",
        "notification" to "通知",
        "notifications" to "通知",
        "people" to "人物",
        "photo & image" to "影像",
        "photo & images" to "影像",
        "places" to "地点",
        "privacy" to "隐私",
        "privacy & security" to "隐私与安全",
        "search" to "搜索",
        "security" to "安全",
        "shopping" to "购物",
        "social" to "社交",
        "sports" to "运动",
        "text" to "文本",
        "text formatting" to "文本排版",
        "toggle" to "开关",
        "transit" to "交通",
        "transportation" to "交通",
        "travel" to "出行",
        "ui action" to "界面操作",
        "ui actions" to "界面操作",
        "weather" to "天气",
    )

    fun localize(
        category: String,
        isChinese: Boolean = Locale.getDefault().language.equals("zh", ignoreCase = true),
    ): String {
        val trimmed = category.trim()
        if (trimmed.isEmpty()) return trimmed
        if (!isChinese) return trimmed
        val key = trimmed.lowercase(Locale.US).replace(Regex("\\s+"), " ")
        return zhCnMap[key] ?: trimmed
    }
}
