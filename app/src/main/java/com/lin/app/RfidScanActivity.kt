package com.lin.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.lin.app.databinding.ActivityRfidScanBinding
import com.lin.app.models.Device
import com.lin.app.models.Room
import java.util.concurrent.CopyOnWriteArrayList

/**
 * RFID 扫描界面
 * 参考 PROJECT_DESIGN.md 第 3.3 节
 */
class RfidScanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRfidScanBinding
    private var isScanning = false
    private val scannedDevices = CopyOnWriteArrayList<Device>() // 线程安全的列表
    private var selectedRoom: Room? = null

    // 模拟房间列表（实际应从后端 API 获取）
    private val mockRooms = listOf(
        Room("room1", "仓库 A 区"),
        Room("room2", "仓库 B 区"),
        Room("room3", "配电室 1"),
        Room("room4", "设备领用室")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRfidScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 房间选择
        binding.etRoom.setOnClickListener {
            showRoomSelectionDialog()
        }

        // 开始/停止扫描
        binding.btnStartStopScan.setOnClickListener {
            if (selectedRoom == null) {
                Toast.makeText(this, getString(R.string.no_room_selected), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (isScanning) {
                stopScanning()
            } else {
                startScanning()
            }
        }

        // 生成盘点结果
        binding.btnGenerateResult.setOnClickListener {
            if (scannedDevices.isEmpty()) {
                Toast.makeText(this, getString(R.string.no_devices_scanned), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            generateInventoryResult()
        }

        // RecyclerView 设置
        binding.rvScannedDevices.layoutManager = LinearLayoutManager(this)
        binding.rvScannedDevices.adapter = ScannedDeviceAdapter(scannedDevices)
    }

    private fun showRoomSelectionDialog() {
        val roomNames = mockRooms.map { it.roomName }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.select_room))
            .setItems(roomNames) { _, which ->
                selectedRoom = mockRooms[which]
                binding.etRoom.setText(selectedRoom!!.roomName)
            }
            .show()
    }

    private fun startScanning() {
        isScanning = true
        // 清空上次扫描结果
        scannedDevices.clear()
        binding.rvScannedDevices.adapter?.notifyDataSetChanged()

        binding.btnStartStopScan.text = getString(R.string.stop_scan)
        binding.tvScanStatus.visibility = android.view.View.VISIBLE
        binding.tvScanStatus.text = getString(R.string.scanning)
        binding.btnGenerateResult.visibility = android.view.View.GONE
        binding.etRoom.isEnabled = false

        // TODO: 集成真实 RFID SDK，当前使用模拟数据
        simulateRfidScanning()
    }

    private fun stopScanning() {
        isScanning = false
        binding.btnStartStopScan.text = getString(R.string.start_rfid_scan)
        binding.etRoom.isEnabled = true
        if (scannedDevices.isNotEmpty()) {
            updateScanStatus()
            binding.tvScanStatus.visibility = android.view.View.VISIBLE
            binding.btnGenerateResult.visibility = android.view.View.VISIBLE
        } else {
            binding.tvScanStatus.visibility = android.view.View.GONE
            binding.btnGenerateResult.visibility = android.view.View.GONE
        }
    }

    /**
     * 模拟 RFID 扫描（实际应调用 RFID SDK）
     */
    private fun simulateRfidScanning() {
        // 模拟扫描到一些设备
        val mockDevices = listOf(
            Device("DEV-001", "配电箱 A", "E200123456789", selectedRoom!!.roomId, selectedRoom!!.roomName, com.lin.app.models.DeviceStatus.IN_STOCK),
            Device("DEV-002", "配电箱 B", "E200123456790", selectedRoom!!.roomId, selectedRoom!!.roomName, com.lin.app.models.DeviceStatus.IN_STOCK),
            Device("DEV-003", "变压器 1", "E200123456791", selectedRoom!!.roomId, selectedRoom!!.roomName, com.lin.app.models.DeviceStatus.IN_STOCK)
        )

        Thread {
            mockDevices.forEach { device ->
                if (isScanning) {
                    runOnUiThread {
                        if (!scannedDevices.any { it.rfidTag == device.rfidTag }) {
                            scannedDevices.add(device)
                            binding.rvScannedDevices.adapter?.notifyItemInserted(scannedDevices.size - 1)
                            updateScanStatus()
                        }
                    }
                    Thread.sleep(1000) // 模拟扫描间隔
                }
            }
            runOnUiThread {
                stopScanning()
            }
        }.start()
    }

    private fun updateScanStatus() {
        binding.tvScanStatus.text = getString(R.string.scanned_count, scannedDevices.size)
    }

    private fun generateInventoryResult() {
        // 跳转到盘点结果界面，传递扫描到的设备列表和房间信息
        val intent = Intent(this, InventoryResultActivity::class.java).apply {
            putExtra("roomId", selectedRoom!!.roomId)
            putExtra("roomName", selectedRoom!!.roomName)
            // 注意：实际应传递序列化的设备列表，这里简化处理
            // 实际项目中应使用 Parcelable 或 JSON 序列化
        }
        startActivity(intent)
    }
}

/**
 * 扫描设备列表适配器
 */
class ScannedDeviceAdapter(private val devices: List<Device>) :
    androidx.recyclerview.widget.RecyclerView.Adapter<ScannedDeviceAdapter.ViewHolder>() {

    class ViewHolder(val binding: com.lin.app.databinding.ItemScannedDeviceBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val binding = com.lin.app.databinding.ItemScannedDeviceBinding.inflate(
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
        holder.binding.tvRfidTag.text = context.getString(R.string.rfid_tag, device.rfidTag)
    }

    override fun getItemCount() = devices.size
}
