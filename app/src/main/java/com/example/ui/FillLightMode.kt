package com.example.ui

import androidx.compose.ui.graphics.Color

enum class FillLightMode(
    val displayName: String,
    val color: Color,
    val description: String,
    val colorHex: String
) {
    OFF("关闭", Color.Transparent, "无补光", "#00000000"),
    COOL_WHITE("冷白光", Color(0xFFF9FAFB), "透亮白净，美白提亮", "#FFF9FAFB"),
    WARM_CANDLE("暖阳光", Color(0xFFFFFBF0), "温馨柔和, 奶油质感", "#FFFFFBF0"),
    ROSE_GLOW("蜜桃粉", Color(0xFFFFEFF2), "粉嫩红润, 元气满满", "#FFFFEFF2")
}
