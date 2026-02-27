package com.lin.app.models

/**
 * 借还记录模型
 * 参考 PROJECT_DESIGN.md 第 4.3 节
 */
data class Transaction(
    val transactionId: String,      // 记录 ID
    val deviceId: String,            // 设备编号
    val type: TransactionType,      // 操作类型
    val operator: String,           // 操作人
    val timestamp: Long,             // 操作时间（时间戳）
    val remark: String? = null       // 备注/去向/来源
)

enum class TransactionType {
    BORROW,    // 借出
    RETURN     // 归还
}
