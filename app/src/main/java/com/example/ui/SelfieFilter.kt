package com.example.ui

enum class SelfieFilter(
    val id: String,
    val displayName: String,
    val description: String,
    val colorMatrix: FloatArray
) {
    ORIGINAL(
        "original", "原生", "自然光感", floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    ROMANTIC_PINK(
        "pink", "粉樱", "韩系粉嫩少女感", floatArrayOf(
            1.15f, 0f, 0f, 0f, 25f,
            0f, 1.02f, 0f, 0f, 10f,
            0f, 0f, 1.10f, 0f, 15f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    ELEGANT_GREY(
        "grey", "冷灰", "高级冷调杂志感", floatArrayOf(
            0.85f, 0.1f, 0.1f, 0f, 12f,
            0.1f, 0.85f, 0.1f, 0f, 12f,
            0.1f, 0.1f, 0.95f, 0f, 18f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    WARM_HONEY(
        "honey", "蜜桃", "暖烘烘奶油肌", floatArrayOf(
            1.14f, 0f, 0f, 0f, 20f,
            0f, 1.08f, 0f, 0f, 14f,
            0f, 0f, 0.92f, 0f, -8f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    FRESH_SODA(
        "soda", "汽水", "盐系清爽夏日感", floatArrayOf(
            0.92f, 0f, 0f, 0f, -10f,
            0f, 1.06f, 0f, 0f, 12f,
            0f, 0f, 1.18f, 0f, 28f,
            0f, 0f, 0f, 1f, 0f
        )
    ),
    RETRO_FILM(
        "retro", "胶片", "复古文艺胶片感", floatArrayOf(
            0.96f, 0.04f, 0f, 0f, 18f,
            0.04f, 0.92f, 0f, 0f, 8f,
            0f, 0.04f, 0.82f, 0f, -12f,
            0f, 0f, 0f, 1f, 0f
        )
    )
}
