package com.example.btkeyboard

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

@SuppressLint("MissingPermission")
class MainActivity : FlutterActivity() {
    private lateinit var channel: MethodChannel
    private var hid: BluetoothHidDevice? = null
    private var host: BluetoothDevice? = null
    private val adapter by lazy { getSystemService(BluetoothManager::class.java).adapter }

    // HID keyboard descriptor, report ID 1
    private val descriptor = intArrayOf(
        0x05,0x01,0x09,0x06,0xA1,0x01,0x85,0x01,
        0x05,0x07,0x19,0xE0,0x29,0xE7,0x15,0x00,0x25,0x01,0x75,0x01,0x95,0x08,0x81,0x02,
        0x95,0x01,0x75,0x08,0x81,0x01,
        0x95,0x06,0x75,0x08,0x15,0x00,0x25,0x65,0x05,0x07,0x19,0x00,0x29,0x65,0x81,0x00,
        0xC0
    ).map { it.toByte() }.toByteArray()

    private fun status(s: String) = runOnUiThread { channel.invokeMethod("status", s) }

    override fun configureFlutterEngine(engine: FlutterEngine) {
        super.configureFlutterEngine(engine)
        channel = MethodChannel(engine.dartExecutor.binaryMessenger, "hid")
        channel.setMethodCallHandler { call, result ->
            if (!allowed()) {
                result.success(null)
                return@setMethodCallHandler
            }
            when (call.method) {
                "start" -> { start(); result.success(null) }
                "devices" -> result.success(adapter.bondedDevices.map { "${it.name}\n${it.address}" })
                "connect" -> {
                    hid?.connect(adapter.getRemoteDevice(call.arguments as String))
                    result.success(null)
                }
                "key" -> {
                    send(call.argument<Int>("mod")!!, call.argument<Int>("code")!!)
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun allowed(): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        val need = arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
        if (need.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }) return true
        requestPermissions(need, 1)
        return false
    }

    private fun discoverable() =
        startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE))

    private fun start() {
        if (hid != null) return discoverable()
        adapter.getProfileProxy(this, object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(p: Int, proxy: BluetoothProfile) {
                hid = proxy as BluetoothHidDevice
                val sdp = BluetoothHidDeviceAppSdpSettings(
                    "BT Keyboard", "Keyboard", "me",
                    BluetoothHidDevice.SUBCLASS1_KEYBOARD, descriptor)
                hid?.registerApp(sdp, null, null, mainExecutor, object : BluetoothHidDevice.Callback() {
                    override fun onAppStatusChanged(d: BluetoothDevice?, registered: Boolean) {
                        if (registered) { status("พร้อมแล้ว จับคู่จากคอมได้"); discoverable() }
                        else status("ลงทะเบียนคีย์บอร์ดไม่สำเร็จ")
                    }
                    override fun onConnectionStateChanged(d: BluetoothDevice, state: Int) {
                        if (state == BluetoothProfile.STATE_CONNECTED) {
                            host = d; status("เชื่อมต่อ ${d.name} แล้ว")
                        } else if (state == BluetoothProfile.STATE_DISCONNECTED) {
                            host = null; status("หลุดการเชื่อมต่อ")
                        }
                    }
                })
            }
            override fun onServiceDisconnected(p: Int) { hid = null; host = null }
        }, BluetoothProfile.HID_DEVICE)
    }

    private fun send(mod: Int, code: Int) {
        val d = host ?: return
        val report = ByteArray(8)
        report[0] = mod.toByte()
        report[2] = code.toByte()
        hid?.sendReport(d, 1, report)
        hid?.sendReport(d, 1, ByteArray(8)) // ปล่อยปุ่ม
    }
}
