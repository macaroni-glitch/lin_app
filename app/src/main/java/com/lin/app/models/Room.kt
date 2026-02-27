package com.lin.app.models

/**
 * 房间模型
 * 参考 PROJECT_DESIGN.md 第 4.2 节
 */
data class Room(
    val roomId: String,    // 房间 ID
    val roomName: String   // 房间名称（如"仓库 A 区"）
)
