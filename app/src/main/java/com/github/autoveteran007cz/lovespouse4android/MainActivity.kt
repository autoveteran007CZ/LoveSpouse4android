package com.github.autoveteran007cz.lovespouse4android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.math.pow
import kotlin.math.log10
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    
    companion object {
        private const val PERMISSION_REQUEST_CODE = 1
    }
    
    private lateinit var bleAdvertiser: BleAdvertiser
    private lateinit var btnAdvertising: Button
    private lateinit var gridBasicModes: GridLayout
    private lateinit var gridChannel1: GridLayout
    private lateinit var gridChannel2: GridLayout
    private lateinit var spinnerBpmMode: Spinner
    private lateinit var seekBarOnTime: SeekBar
    private lateinit var seekBarOffTime: SeekBar
    private lateinit var tvOnTime: TextView
    private lateinit var tvOffTime: TextView
    private lateinit var btnBpm: Button
    private lateinit var btnStopAll: Button
    private lateinit var tvStatus: TextView
    
    private var selectedModeId = 1
    private var bpmModeActive = false
    private var bpmIndex = 1
    private var onTime = 60L
    private var offTime = 1500L
    
    private val handler = Handler(Looper.getMainLooper())
    private var bpmRunnable: Runnable? = null
    private var pulseOn = false
    private var lastSwitch = 0L
    
    // Manufacturer data from ESP32 code
    private val modes = listOf(
        Mode(0, "Stop All", byteArrayOf(0xE5.toByte(), 0x15.toByte(), 0x7D.toByte())),
        Mode(1, "Speed 1", byteArrayOf(0xE4.toByte(), 0x9C.toByte(), 0x6C.toByte())),
        Mode(2, "Speed 2", byteArrayOf(0xE7.toByte(), 0x07.toByte(), 0x5E.toByte())),
        Mode(3, "Speed 3", byteArrayOf(0xE6.toByte(), 0x8E.toByte(), 0x4F.toByte())),
        Mode(4, "Mode 4", byteArrayOf(0xE1.toByte(), 0x31.toByte(), 0x3B.toByte())),
        Mode(5, "Mode 5", byteArrayOf(0xE0.toByte(), 0xB8.toByte(), 0x2A.toByte())),
        Mode(6, "Mode 6", byteArrayOf(0xE3.toByte(), 0x23.toByte(), 0x18.toByte())),
        Mode(7, "Mode 7", byteArrayOf(0xE2.toByte(), 0xAA.toByte(), 0x09.toByte())),
        Mode(8, "Mode 8", byteArrayOf(0xED.toByte(), 0x5D.toByte(), 0xF1.toByte())),
        Mode(9, "Mode 9", byteArrayOf(0xEC.toByte(), 0xD4.toByte(), 0xE0.toByte()))
    )
    
    private val channel1Modes = listOf(
        Mode(10, "Ch1 Stop", byteArrayOf(0xD5.toByte(), 0x96.toByte(), 0x4C.toByte())),
        Mode(11, "Ch1 Speed 1", byteArrayOf(0xD4.toByte(), 0x1F.toByte(), 0x5D.toByte())),
        Mode(12, "Ch1 Speed 2", byteArrayOf(0xD7.toByte(), 0x84.toByte(), 0x6F.toByte())),
        Mode(13, "Ch1 Speed 3", byteArrayOf(0xD6.toByte(), 0x0D.toByte(), 0x7E.toByte()))
    )
    
    private val channel2Modes = listOf(
        Mode(14, "Ch2 Stop", byteArrayOf(0xA5.toByte(), 0x11.toByte(), 0x3F.toByte())),
        Mode(15, "Ch2 Speed 1", byteArrayOf(0xA4.toByte(), 0x98.toByte(), 0x2E.toByte())),
        Mode(16, "Ch2 Speed 2", byteArrayOf(0xA7.toByte(), 0x03.toByte(), 0x1C.toByte())),
        Mode(17, "Ch2 Speed 3", byteArrayOf(0xA6.toByte(), 0x8A.toByte(), 0x0D.toByte()))
    )
    
    private val allModes = modes + channel1Modes + channel2Modes
    private val modeButtons = mutableMapOf<Int, Button>()
    
    data class Mode(val id: Int, val name: String, val data: ByteArray)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        initViews()
        checkPermissions()
        bleAdvertiser = BleAdvertiser(this)
        setupUI()
    }
    
    private fun initViews() {
        btnAdvertising = findViewById(R.id.btnAdvertising)
        gridBasicModes = findViewById(R.id.gridBasicModes)
        gridChannel1 = findViewById(R.id.gridChannel1)
        gridChannel2 = findViewById(R.id.gridChannel2)
        spinnerBpmMode = findViewById(R.id.spinnerBpmMode)
        seekBarOnTime = findViewById(R.id.seekBarOnTime)
        seekBarOffTime = findViewById(R.id.seekBarOffTime)
        tvOnTime = findViewById(R.id.tvOnTime)
        tvOffTime = findViewById(R.id.tvOffTime)
        btnBpm = findViewById(R.id.btnBpm)
        btnStopAll = findViewById(R.id.btnStopAll)
        tvStatus = findViewById(R.id.tvStatus)
    }
    
    private fun setupUI() {
        // Add mode buttons
        addModesToGrid(gridBasicModes, modes)
        addModesToGrid(gridChannel1, channel1Modes)
        addModesToGrid(gridChannel2, channel2Modes)
        
        // Setup BPM spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, allModes.map { it.name })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerBpmMode.adapter = adapter
        spinnerBpmMode.setSelection(1)
        
        // Setup seekbars
        setupSeekBars()
        
        // Advertising button
        btnAdvertising.setOnClickListener {
            if (bleAdvertiser.isAdvertising()) {
                bleAdvertiser.stopAdvertising()
                btnAdvertising.text = getString(R.string.start_advertising)
                updateStatus(getString(R.string.advertising_stopped))
            } else {
                if (bleAdvertiser.startAdvertising()) {
                    btnAdvertising.text = getString(R.string.stop_advertising)
                    updateStatus(getString(R.string.advertising_active))
                }
            }
        }
        
        // BPM button
        btnBpm.setOnClickListener {
            toggleBpmMode()
        }
        
        // Stop all button
        btnStopAll.setOnClickListener {
            stopAll()
        }
    }
    
    private fun addModesToGrid(grid: GridLayout, modesList: List<Mode>) {
        for (mode in modesList) {
            val button = Button(this).apply {
                text = mode.name
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                setBackgroundColor(ContextCompat.getColor(context, R.color.white))
                setTextColor(ContextCompat.getColor(context, R.color.black))
                setOnClickListener {
                    selectMode(mode.id)
                }
            }
            grid.addView(button)
            modeButtons[mode.id] = button
        }
    }
    
    private fun setupSeekBars() {
        // ON time seekbar (10ms to 10000ms, logarithmic)
        seekBarOnTime.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                onTime = logToLinear(progress.toDouble(), 10.0, 10000.0).roundToInt().toLong()
                tvOnTime.text = getString(R.string.on_time_label, onTime.toInt())
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        
        // OFF time seekbar (10ms to 60000ms, logarithmic)
        seekBarOffTime.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                offTime = logToLinear(progress.toDouble(), 10.0, 60000.0).roundToInt().toLong()
                tvOffTime.text = getString(R.string.off_time_label, offTime.toInt())
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        
        // Initialize values
        onTime = 60
        offTime = 1500
        seekBarOnTime.progress = linearToLog(60.0, 10.0, 10000.0).toInt()
        seekBarOffTime.progress = linearToLog(1500.0, 10.0, 60000.0).toInt()
        tvOnTime.text = getString(R.string.on_time_label, onTime.toInt())
        tvOffTime.text = getString(R.string.off_time_label, offTime.toInt())
    }
    
    private fun logToLinear(value: Double, min: Double, max: Double): Double {
        val minLog = log10(min)
        val maxLog = log10(max)
        return 10.0.pow(minLog + (maxLog - minLog) * value / 100.0)
    }
    
    private fun linearToLog(value: Double, min: Double, max: Double): Double {
        val minLog = log10(min)
        val maxLog = log10(max)
        return ((log10(value) - minLog) / (maxLog - minLog)) * 100.0
    }
    
    private fun selectMode(modeId: Int) {
        stopBpmMode()
        selectedModeId = modeId
        
        // Update button colors
        modeButtons.values.forEach { button ->
            button.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        }
        modeButtons[modeId]?.setBackgroundColor(ContextCompat.getColor(this, R.color.pink))
        
        val mode = allModes.find { it.id == modeId }
        if (mode != null) {
            bleAdvertiser.advertiseCommand(mode.data, 10)
            updateStatus("Režim: ${mode.name}")
        }
    }
    
    private fun toggleBpmMode() {
        if (bpmModeActive) {
            stopBpmMode()
        } else {
            startBpmMode()
        }
    }
    
    private fun startBpmMode() {
        bpmModeActive = true
        bpmIndex = spinnerBpmMode.selectedItemPosition
        pulseOn = false
        lastSwitch = System.currentTimeMillis()
        
        btnBpm.text = getString(R.string.stop_bpm)
        btnBpm.setBackgroundColor(ContextCompat.getColor(this, R.color.yellow))
        
        // Clear mode button selection
        modeButtons.values.forEach { button ->
            button.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        }
        
        updateStatus(getString(R.string.bpm_active) + ": ON=${onTime}ms, OFF=${offTime}ms")
        
        bpmRunnable = object : Runnable {
            override fun run() {
                val now = System.currentTimeMillis()
                val period = if (pulseOn) onTime else offTime
                
                if (now - lastSwitch >= period) {
                    pulseOn = !pulseOn
                    lastSwitch = now
                    
                    val mode = allModes.find { it.id == bpmIndex }
                    if (mode != null) {
                        if (pulseOn) {
                            val onBursts = maxOf(1, minOf(10, (onTime / 20).toInt()))
                            Thread {
                                bleAdvertiser.advertiseCommand(mode.data, onBursts)
                            }.start()
                        } else {
                            Thread {
                                bleAdvertiser.advertiseCommand(modes[0].data, 10)
                            }.start()
                        }
                    }
                }
                
                if (bpmModeActive) {
                    handler.postDelayed(this, 10)
                }
            }
        }
        handler.post(bpmRunnable!!)
    }
    
    private fun stopBpmMode() {
        bpmModeActive = false
        bpmRunnable?.let { handler.removeCallbacks(it) }
        bpmRunnable = null
        btnBpm.text = getString(R.string.start_bpm)
        btnBpm.setBackgroundColor(ContextCompat.getColor(this, R.color.pink))
    }
    
    private fun stopAll() {
        stopBpmMode()
        modeButtons.values.forEach { button ->
            button.setBackgroundColor(ContextCompat.getColor(this, R.color.white))
        }
        bleAdvertiser.advertiseCommand(modes[0].data, 10)
        updateStatus("STOP - Vše zastaveno")
    }
    
    private fun updateStatus(message: String) {
        tvStatus.text = message
    }
    
    private fun checkPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
        
        val notGranted = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (notGranted.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGranted.toTypedArray(), PERMISSION_REQUEST_CODE)
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.any { it != PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, R.string.permission_required, Toast.LENGTH_LONG).show()
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopBpmMode()
        bleAdvertiser.stopAdvertising()
    }
}
