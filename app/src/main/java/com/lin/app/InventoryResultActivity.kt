package com.lin.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.lin.app.databinding.ActivityInventoryResultBinding
import com.lin.app.models.Device
import com.lin.app.models.DeviceStatus
import com.lin.app.models.InventoryResult

/**
 * 盘点结果界面
 * 参考 PROJECT_DESIGN.md 第 3.4 节
 */
class InventoryResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInventoryResultBinding
    private var inventoryResult: InventoryResult? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInventoryResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val roomId = intent.getStringExtra("roomId") ?: ""
        val roomName = intent.getStringExtra("roomName") ?: "未知房间"

        binding.tvRoomName.text = roomName

        // TODO: 实际应从后端 API 获取盘点结果
        // 当前使用模拟数据
        loadMockInventoryResult(roomId, roomName)

        // Tab 切换
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                showDevicesForTab(tab?.position ?: 0)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // RecyclerView 设置
        binding.rvDevices.layoutManager = LinearLayoutManager(this)
        showDevicesForTab(0) // 默认显示"在位正常"
    }

    private fun loadMockInventoryResult(roomId: String, roomName: String) {
        // 模拟盘点结果
        val normalDevices = listOf(
            Device("DEV-001", "配电箱 A", "E200123456789", roomId, roomName, DeviceStatus.IN_STOCK),
            Device("DEV-002", "配电箱 B", "E200123456790", roomId, roomName, DeviceStatus.IN_STOCK)
        )
        val missingDevices = listOf(
            Device("DEV-003", "变压器 1", "E200123456791", roomId, roomName, DeviceStatus.BORROWED)
        )
        val wrongPlaceDevices = listOf(
            Device("DEV-004", "配电箱 C", "E200123456792", "room2", "仓库 B 区", DeviceStatus.IN_STOCK)
        )

        inventoryResult = InventoryResult(roomId, roomName, normalDevices, missingDevices, wrongPlaceDevices)
    }

    private fun showDevicesForTab(tabIndex: Int) {
        val devices = when (tabIndex) {
            0 -> inventoryResult?.normalDevices ?: emptyList()
            1 -> inventoryResult?.missingDevices ?: emptyList()
            2 -> inventoryResult?.wrongPlaceDevices ?: emptyList()
            else -> emptyList()
        }

        binding.rvDevices.adapter = DeviceResultAdapter(devices) { device ->
            // 点击设备，跳转到设备详情页
            val intent = Intent(this, DeviceDetailActivity::class.java).apply {
                putExtra("deviceId", device.deviceId)
            }
            startActivity(intent)
        }
    }
}

/**
 * 设备结果列表适配器
 */
class DeviceResultAdapter(
    private val devices: List<Device>,
    private val onItemClick: (Device) -> Unit
) : androidx.recyclerview.widget.RecyclerView.Adapter<DeviceResultAdapter.ViewHolder>() {

    class ViewHolder(val binding: com.lin.app.databinding.ItemDeviceResultBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val binding = com.lin.app.databinding.ItemDeviceResultBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val device = devices[position]
        val context = holder.itemView.context

        holder.binding.tvDeviceId.text = context.getString(R.string.device_id, device.deviceId)
        holder.binding.tvDeviceName.text = context.getString(R.string.device_name, device.deviceName)
        holder.binding.tvDeviceStatus.text = context.getString(
            R.string.device_status,
            getStatusText(context, device.status)
        )

        holder.itemView.setOnClickListener {
            onItemClick(device)
        }
    }

    override fun getItemCount() = devices.size

    private fun getStatusText(context: android.content.Context, status: DeviceStatus): String {
        return when (status) {
            DeviceStatus.IN_STOCK -> context.getString(R.string.status_in_stock)
            DeviceStatus.BORROWED -> context.getString(R.string.status_borrowed)
            DeviceStatus.SCRAPPED -> context.getString(R.string.status_scrapped)
            DeviceStatus.MAINTENANCE -> context.getString(R.string.status_maintenance)
        }
    }
}
