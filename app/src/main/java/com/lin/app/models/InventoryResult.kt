package com.lin.app.models

/**
 * 盘点结果模型
 * 参考 PROJECT_DESIGN.md 第 4.4 节
 */
data class InventoryResult(
    val roomId: String,
    val roomName: String,
    val normalDevices: List<Device>,        // 在位正常
    val missingDevices: List<Device>,       // 疑似丢失
    val wrongPlaceDevices: List<Device>     // 位置异常
)
