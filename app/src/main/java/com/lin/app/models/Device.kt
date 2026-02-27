package com.lin.app.models

/**
 * 设备模型
 * 参考 PROJECT_DESIGN.md 第 4.1 节
 */
data class Device(
    val deviceId: String,           // 设备编号（主键）
    val deviceName: String,         // 设备名称
    val rfidTag: String,            // RFID 标签号
    val roomId: String,             // 所属房间 ID
    val roomName: String,           // 所属房间名称
    val status: DeviceStatus,       // 设备状态枚举
    val lastSeenAt: Long? = null    // 最后扫描时间（时间戳）
)

enum class DeviceStatus {
    IN_STOCK,      // 在库
    BORROWED,      // 借出
    SCRAPPED,      // 报废
    MAINTENANCE    // 维修中
}
