package com.lin.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.lin.app.databinding.ActivityDeviceDetailBinding
import com.lin.app.models.Device
import com.lin.app.models.DeviceStatus
import com.lin.app.models.Transaction
import com.lin.app.models.TransactionType
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 设备详情界面
 * 参考 PROJECT_DESIGN.md 第 3.5 节
 */
class DeviceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeviceDetailBinding
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeviceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val deviceId = intent.getStringExtra("deviceId") ?: ""

        // TODO: 实际应从后端 API 获取设备详情和借还记录
        // 当前使用模拟数据
        loadMockDeviceData(deviceId)

        // RecyclerView 设置
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
    }

    private fun loadMockDeviceData(deviceId: String) {
        // 模拟设备信息
        val device = Device(
            deviceId = deviceId,
            deviceName = "配电箱 A",
            rfidTag = "E200123456789",
            roomId = "room1",
            roomName = "仓库 A 区",
            status = DeviceStatus.IN_STOCK
        )

        // 显示设备基本信息
        binding.tvDeviceId.text = getString(R.string.device_id, device.deviceId)
        binding.tvDeviceName.text = getString(R.string.device_name, device.deviceName)
        binding.tvCurrentRoom.text = getString(R.string.current_room, device.roomName)
        binding.tvDeviceStatus.text = getString(
            R.string.device_status,
            getStatusText(device.status)
        )
        binding.tvRfidTag.text = getString(R.string.rfid_tag, device.rfidTag)

        // 模拟最近三条借还记录
        val transactions = listOf(
            Transaction(
                transactionId = "T001",
                deviceId = deviceId,
                type = TransactionType.BORROW,
                operator = "张三",
                timestamp = System.currentTimeMillis() - 86400000 * 3, // 3天前
                remark = "借给工程部使用"
            ),
            Transaction(
                transactionId = "T002",
                deviceId = deviceId,
                type = TransactionType.RETURN,
                operator = "李四",
                timestamp = System.currentTimeMillis() - 86400000 * 2, // 2天前
                remark = "已归还"
            ),
            Transaction(
                transactionId = "T003",
                deviceId = deviceId,
                type = TransactionType.BORROW,
                operator = "王五",
                timestamp = System.currentTimeMillis() - 86400000, // 1天前
                remark = "临时借用"
            )
        )

        binding.rvTransactions.adapter = TransactionAdapter(transactions)
    }

    private fun getStatusText(status: DeviceStatus): String {
        return when (status) {
            DeviceStatus.IN_STOCK -> getString(R.string.status_in_stock)
            DeviceStatus.BORROWED -> getString(R.string.status_borrowed)
            DeviceStatus.SCRAPPED -> getString(R.string.status_scrapped)
            DeviceStatus.MAINTENANCE -> getString(R.string.status_maintenance)
        }
    }
}

/**
 * 借还记录列表适配器
 */
class TransactionAdapter(private val transactions: List<Transaction>) :
    androidx.recyclerview.widget.RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    class ViewHolder(val binding: com.lin.app.databinding.ItemTransactionBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val binding = com.lin.app.databinding.ItemTransactionBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]
        val context = holder.itemView.context

        // 操作类型
        val typeText = when (transaction.type) {
            TransactionType.BORROW -> context.getString(R.string.transaction_type_borrow)
            TransactionType.RETURN -> context.getString(R.string.transaction_type_return)
        }
        holder.binding.tvTransactionType.text = typeText

        // 操作人
        holder.binding.tvTransactionOperator.text =
            context.getString(R.string.transaction_operator, transaction.operator)

        // 操作时间
        val timeText = dateFormat.format(java.util.Date(transaction.timestamp))
        holder.binding.tvTransactionTime.text =
            context.getString(R.string.transaction_time, timeText)

        // 备注
        if (transaction.remark.isNullOrBlank()) {
            holder.binding.tvTransactionRemark.visibility = android.view.View.GONE
        } else {
            holder.binding.tvTransactionRemark.visibility = android.view.View.VISIBLE
            holder.binding.tvTransactionRemark.text =
                context.getString(R.string.transaction_remark, transaction.remark)
        }
    }

    override fun getItemCount() = transactions.size
}
