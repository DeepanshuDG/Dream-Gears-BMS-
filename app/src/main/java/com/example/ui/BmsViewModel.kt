package com.example.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

// BMS brand types
enum class BmsBrand {
    JBD, JK, DALY, SMART_BMS
}

// Device model representable in Bluetooth scan
data class BmsDevice(
    val id: String,
    val name: String,
    val brand: BmsBrand,
    val macAddress: String,
    val supportsWifi: Boolean,
    val rssi: Int,
    var isConnected: Boolean = false,
    var isWifiConnected: Boolean = false,
    var wifiSsid: String? = null
)

// Active warnings
data class BmsWarning(
    val id: String,
    val title: String,
    val severity: String, // "High", "Medium", "Low"
    val timestamp: String
)

data class HealthDetails(
    val score: Int,
    val rating: String,
    val description: String,
    val cellDeltaMv: Float,
    val maxCellVoltage: Float,
    val minCellVoltage: Float
)

class BmsViewModel : ViewModel() {

    // Theme toggle state: null means follow system, true means force dark, false means force light
    private val _forcedDarkTheme = MutableStateFlow<Boolean?>(false)
    val forcedDarkTheme: StateFlow<Boolean?> = _forcedDarkTheme.asStateFlow()

    fun toggleTheme(systemInDark: Boolean) {
        val current = _forcedDarkTheme.value ?: systemInDark
        _forcedDarkTheme.value = !current
    }

    fun setDarkTheme(isDark: Boolean) {
        _forcedDarkTheme.value = isDark
    }

    // BMS series support (3S to 128S, defaults to 16)
    private val _bmsSeries = MutableStateFlow(16)
    val bmsSeries: StateFlow<Int> = _bmsSeries.asStateFlow()

    fun setBmsSeries(series: Int) {
        val validatedSeries = series.coerceIn(3, 128)
        _bmsSeries.value = validatedSeries
        // Re-generate list of cell voltages of matching length
        _cellVoltages.value = List(validatedSeries) { 3.325f + Random.nextFloat() * 0.015f }
        // Update overall pack voltage
        _voltage.value = _cellVoltages.value.sum()
    }

    // Login credentials & state
    private val _masterEmail = "dgbms@official.com"
    private val _masterPassword = "DGBMS@2026"

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // User Signup & Session States
    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail.asStateFlow()
    private val _userPassword = MutableStateFlow<String?>(null)

    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _isUserSignedUp = MutableStateFlow(false)
    val isUserSignedUp: StateFlow<Boolean> = _isUserSignedUp.asStateFlow()

    private val _userAuthError = MutableStateFlow<String?>(null)
    val userAuthError: StateFlow<String?> = _userAuthError.asStateFlow()

    private val _userEditAccessGranted = MutableStateFlow(false)
    val userEditAccessGranted: StateFlow<Boolean> = _userEditAccessGranted.asStateFlow()

    // Splash navigation state
    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    // Navigation selection
    private val _currentTab = MutableStateFlow("Home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    // Bluetooth / WiFi device listing
    private val _availableDevices = MutableStateFlow<List<BmsDevice>>(emptyList())
    val availableDevices: StateFlow<List<BmsDevice>> = _availableDevices.asStateFlow()

    private val _connectedDevice = MutableStateFlow<BmsDevice?>(null)
    val connectedDevice: StateFlow<BmsDevice?> = _connectedDevice.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // QR Code Scanner State
    private val _qrScannerActive = MutableStateFlow(false)
    val qrScannerActive: StateFlow<Boolean> = _qrScannerActive.asStateFlow()

    // WiFi dialog connectivity
    private val _wifiSetupDevice = MutableStateFlow<BmsDevice?>(null)
    val wifiSetupDevice: StateFlow<BmsDevice?> = _wifiSetupDevice.asStateFlow()

    // Live BMS Telemetry
    private val _soc = MutableStateFlow(82) // 0-100%
    val soc: StateFlow<Int> = _soc.asStateFlow()

    private val _voltage = MutableStateFlow(53.2f) // V
    val voltage: StateFlow<Float> = _voltage.asStateFlow()

    private val _current = MutableStateFlow(0.0f) // A
    val current: StateFlow<Float> = _current.asStateFlow()

    private val _temperature = MutableStateFlow(28.5f) // °C
    val temperature: StateFlow<Float> = _temperature.asStateFlow()

    private val _capacityAh = MutableStateFlow(120.0f) // Remaining Ah
    val capacityAh: StateFlow<Float> = _capacityAh.asStateFlow()

    private val _cellVoltages = MutableStateFlow<List<Float>>(emptyList())
    val cellVoltages: StateFlow<List<Float>> = _cellVoltages.asStateFlow()

    private val _cycleCount = MutableStateFlow(142)
    val cycleCount: StateFlow<Int> = _cycleCount.asStateFlow()

    private val _tempHistory = MutableStateFlow<List<Float>>(listOf(28.0f, 28.2f, 28.3f, 28.4f, 28.5f))
    val tempHistory: StateFlow<List<Float>> = _tempHistory.asStateFlow()

    // Control toggles
    private val _chargeSwitch = MutableStateFlow(true)
    val chargeSwitch: StateFlow<Boolean> = _chargeSwitch.asStateFlow()

    private val _dischargeSwitch = MutableStateFlow(true)
    val dischargeSwitch: StateFlow<Boolean> = _dischargeSwitch.asStateFlow()

    private val _autoBalanceActive = MutableStateFlow(true)
    val autoBalanceActive: StateFlow<Boolean> = _autoBalanceActive.asStateFlow()

    // Protection Alarms & Warnings
    val warningLogs = mutableStateListOf<BmsWarning>()

    // Configurable Parameters (editable in master mode)
    private val _paramOverVoltageCutoff = MutableStateFlow(3.65f)
    val paramOverVoltageCutoff: StateFlow<Float> = _paramOverVoltageCutoff.asStateFlow()

    private val _paramOverVoltageRelease = MutableStateFlow(3.45f)
    val paramOverVoltageRelease: StateFlow<Float> = _paramOverVoltageRelease.asStateFlow()

    private val _paramUnderVoltageCutoff = MutableStateFlow(2.50f)
    val paramUnderVoltageCutoff: StateFlow<Float> = _paramUnderVoltageCutoff.asStateFlow()

    private val _paramUnderVoltageRelease = MutableStateFlow(2.90f)
    val paramUnderVoltageRelease: StateFlow<Float> = _paramUnderVoltageRelease.asStateFlow()

    private val _paramOverCurrentCutoff = MutableStateFlow(120.0f)
    val paramOverCurrentCutoff: StateFlow<Float> = _paramOverCurrentCutoff.asStateFlow()

    private val _paramOverCurrentReleaseDelay = MutableStateFlow(10.0f)
    val paramOverCurrentReleaseDelay: StateFlow<Float> = _paramOverCurrentReleaseDelay.asStateFlow()

    private val _paramOverTempCutoff = MutableStateFlow(65.0f)
    val paramOverTempCutoff: StateFlow<Float> = _paramOverTempCutoff.asStateFlow()

    private val _paramOverTempRelease = MutableStateFlow(50.0f)
    val paramOverTempRelease: StateFlow<Float> = _paramOverTempRelease.asStateFlow()

    private val _paramNominalCapacity = MutableStateFlow(150.0f)
    val paramNominalCapacity: StateFlow<Float> = _paramNominalCapacity.asStateFlow()

    private val _paramCellBalanceThreshold = MutableStateFlow(3.40f)
    val paramCellBalanceThreshold: StateFlow<Float> = _paramCellBalanceThreshold.asStateFlow()

    // Active Simulation Job
    private var simulationJob: Job? = null

    init {
        // Build initial cell list based on current series count
        _cellVoltages.value = List(_bmsSeries.value) { 3.325f + Random.nextFloat() * 0.015f }

        // Populate initial mock warning log
        warningLogs.add(BmsWarning("w1", "Ambient High Temp Warning", "Medium", "10:15 AM"))
        warningLogs.add(BmsWarning("w2", "Cell 4 Overvoltage Limit reached", "High", "10:48 AM"))

        // Build list of simulated smart BMS devices in range
        resetScanList()

        // Start real-time BMS parameter simulation loop
        startBmsTelemetrySimulation()
    }

    // Dismiss splash after a nice aesthetic delay
    fun dismissSplash() {
        viewModelScope.launch {
            delay(1800)
            _showSplash.value = false
        }
    }

    // Master login
    fun attemptLogin(email: String, pass: String): Boolean {
        if (email.trim().lowercase() == _masterEmail && pass == _masterPassword) {
            _isLoggedIn.value = true
            _loginError.value = null
            return true
        } else {
            _loginError.value = "Invalid Master Credentials. Try again."
            return false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun signUpUser(email: String, pass: String): Boolean {
        if (email.isBlank() || pass.isBlank()) {
            _userAuthError.value = "Email and Password cannot be empty."
            return false
        }
        if (!email.contains("@") || email.length < 5) {
            _userAuthError.value = "Please enter a valid email address."
            return false
        }
        if (pass.length < 6) {
            _userAuthError.value = "Password must be at least 6 characters."
            return false
        }
        _userEmail.value = email.trim().lowercase()
        _userPassword.value = pass
        _isUserSignedUp.value = true
        _isUserLoggedIn.value = true
        _userAuthError.value = null
        return true
    }

    fun logInUser(email: String, pass: String): Boolean {
        if (!_isUserSignedUp.value) {
            _userAuthError.value = "No account found. Please sign up first."
            return false
        }
        if (email.trim().lowercase() == _userEmail.value && pass == _userPassword.value) {
            _isUserLoggedIn.value = true
            _userAuthError.value = null
            return true
        } else {
            _userAuthError.value = "Invalid email or password."
            return false
        }
    }

    fun logOutUser() {
        _isUserLoggedIn.value = false
    }

    fun setUserEditAccessGranted(granted: Boolean) {
        _userEditAccessGranted.value = granted
    }

    fun clearUserAuthError() {
        _userAuthError.value = null
    }

    fun setTab(tab: String) {
        _currentTab.value = tab
    }

    fun startScanning() {
        _isScanning.value = true
        viewModelScope.launch {
            // Simulate Bluetooth scan discover delay
            resetScanList()
            delay(2000)
            _isScanning.value = false
        }
    }

    fun stopScanning() {
        _isScanning.value = false
    }

    fun setQrScannerActive(active: Boolean) {
        _qrScannerActive.value = active
    }

    private fun extractSeriesCount(deviceName: String): Int {
        val regex = "(\\d+)S".toRegex()
        val matchResult = regex.find(deviceName)
        return matchResult?.groupValues?.get(1)?.toIntOrNull() ?: 16
    }

    // Connects / disconnects BMS over simulated Bluetooth
    fun connectDevice(device: BmsDevice) {
        val updatedList = _availableDevices.value.map { dev ->
            if (dev.id == device.id) {
                val conn = !dev.isConnected
                dev.copy(isConnected = conn)
            } else {
                dev.copy(isConnected = false) // only 1 bms active
            }
        }
        _availableDevices.value = updatedList
        
        val active = updatedList.firstOrNull { it.isConnected }
        _connectedDevice.value = active

        if (active != null) {
            // If connected, sync initial capacity percentage
            _soc.value = Random.nextInt(65, 95)
            // Extract series count from device name
            val sCount = extractSeriesCount(active.name)
            _bmsSeries.value = sCount
            // Generate cell voltages suited for this specific connected device
            _cellVoltages.value = List(sCount) { 3.295f + Random.nextFloat() * 0.035f }
            _voltage.value = _cellVoltages.value.sum()
        }
    }

    // Initiates Wi-Fi pairing configuration popup dialog
    fun setWifiSetupDevice(device: BmsDevice?) {
        _wifiSetupDevice.value = device
    }

    // Connects BMS to Wi-Fi to support Remote Web Cloud tracking
    fun connectDeviceToWifi(device: BmsDevice, ssid: String) {
        val updatedList = _availableDevices.value.map { dev ->
            if (dev.id == device.id) {
                dev.copy(isWifiConnected = true, wifiSsid = ssid)
            } else {
                dev
            }
        }
        _availableDevices.value = updatedList
        _wifiSetupDevice.value = null

        // If this device is the currently connected telemetry source, update it
        if (_connectedDevice.value?.id == device.id) {
            _connectedDevice.value = _connectedDevice.value?.copy(isWifiConnected = true, wifiSsid = ssid)
        }
    }

    // CONTROL SWITCHES
    fun toggleChargeSwitch() {
        _chargeSwitch.value = !_chargeSwitch.value
    }

    fun toggleDischargeSwitch() {
        _dischargeSwitch.value = !_dischargeSwitch.value
    }

    fun toggleAutoBalance() {
        _autoBalanceActive.value = !_autoBalanceActive.value
    }

    fun clearWarning() {
        // Clears software protection warning messages
        warningLogs.clear()
        warningLogs.add(BmsWarning("sys", "All software protections reset successfully", "Low", "Just Now"))
    }

    fun resetCapacity() {
        // Appends remaining capacity (capacityAh) to match the nominal capacity programmed in Parameters tab
        _capacityAh.value = _paramNominalCapacity.value
        _soc.value = 100
        // Voltage goes to nominal charge top voltage
        _voltage.value = _bmsSeries.value * 3.35f
    }

    // PARAMETERS PROGRAMMING (master only)
    fun saveParameters(
        overVolt: Float,
        overVoltRel: Float,
        underVolt: Float,
        underVoltRel: Float,
        overCurr: Float,
        overCurrRelDelay: Float,
        overTemp: Float,
        overTempRel: Float,
        nominalAh: Float,
        balanceThresh: Float,
        series: Int
    ) {
        _paramOverVoltageCutoff.value = overVolt
        _paramOverVoltageRelease.value = overVoltRel
        _paramUnderVoltageCutoff.value = underVolt
        _paramUnderVoltageRelease.value = underVoltRel
        _paramOverCurrentCutoff.value = overCurr
        _paramOverCurrentReleaseDelay.value = overCurrRelDelay
        _paramOverTempCutoff.value = overTemp
        _paramOverTempRelease.value = overTempRel
        _paramNominalCapacity.value = nominalAh
        _paramCellBalanceThreshold.value = balanceThresh
        
        if (_bmsSeries.value != series) {
            setBmsSeries(series)
        }
    }

    fun calculateBatteryHealth(): HealthDetails {
        val cells = _cellVoltages.value
        if (cells.isEmpty()) return HealthDetails(100, "Excellent", "System initializing...", 0.0f, 3.3f, 3.3f)

        val cycles = _cycleCount.value
        val temp = _temperature.value
        val curr = _current.value
        
        // 1. Cycle Life degradation (LFP cells lose capacity over cycles)
        val cycleDegradation = cycles * 0.015f // 142 cycles -> ~2.13% degradation
        var health = 100f - cycleDegradation

        // 2. Temperature trend stress penalty
        // LFP performs best between 15°C and 35°C
        val tempPenalty = when {
            temp > 45f -> (temp - 45f) * 1.5f + 5f // heavy penalty for over-temp
            temp > 35f -> (temp - 35f) * 0.4f
            temp < 10f -> (10f - temp) * 0.5f
            else -> 0f
        }
        health -= tempPenalty

        // 3. Cell Voltage Variance (balancing delta)
        // For LFP, delta < 20mV is Excellent, 20-50mV is Good, > 50mV is Poor, > 100mV is Critical
        val minCell = cells.minOrNull() ?: 3.3f
        val maxCell = cells.maxOrNull() ?: 3.3f
        val delta = maxCell - minCell // in Volts, e.g. 0.035V -> 35mV
        
        val deltaMv = delta * 1000f
        val variancePenalty = when {
            deltaMv > 100f -> (deltaMv - 100f) * 0.3f + 15f
            deltaMv > 30f -> (deltaMv - 30f) * 0.15f
            else -> 0f
        }
        health -= variancePenalty

        // 4. Charge/Discharge C-Rate stress penalty
        val nominalCap = _paramNominalCapacity.value.coerceAtLeast(1.0f)
        val cRate = kotlin.math.abs(curr) / nominalCap
        val ratePenalty = if (cRate > 0.5f) {
            (cRate - 0.5f) * 10f
        } else {
            0f
        }
        health -= ratePenalty

        // Constrain between 0 and 100
        val finalScore = health.coerceIn(0f, 100f).toInt()
        
        val rating = when {
            finalScore >= 95 -> "Excellent"
            finalScore >= 88 -> "Good"
            finalScore >= 75 -> "Fair"
            else -> "Poor"
        }

        // Generate dynamic health description text
        val description = when {
            finalScore >= 95 -> "LFP chemistry is highly balanced with minimal impedance. Low degradation rate."
            finalScore >= 88 -> "Pack is healthy. Small cell mismatch observed (${String.format("%.1f", deltaMv)}mV Voltage Difference). Normal aging."
            finalScore >= 75 -> "Moderate cell unbalance (${String.format("%.1f", deltaMv)}mV Voltage Difference) or high cycles. Balancing active."
            else -> "High Voltage Difference or temperature stress detected! Performance might be limited."
        }

        return HealthDetails(finalScore, rating, description, deltaMv, maxCell, minCell)
    }

    // Scanning list reset helper
    private fun resetScanList() {
        _availableDevices.value = listOf(
            BmsDevice("bms1", "JBD-SmartBMS_16S", BmsBrand.JBD, "FA:4B:92:1C:32:E5", supportsWifi = true, rssi = -54),
            BmsDevice("bms2", "JK-B2A24S20P", BmsBrand.JK, "CD:12:0A:9E:FF:45", supportsWifi = true, rssi = -62),
            BmsDevice("bms3", "DGBMS-Pro_128S", BmsBrand.SMART_BMS, "AA:BB:CC:DD:EE:FF", supportsWifi = true, rssi = -41),
            BmsDevice("bms4", "DALY-LFP_32S", BmsBrand.DALY, "00:1A:7D:DA:71:02", supportsWifi = false, rssi = -78),
            BmsDevice("bms5", "DGBMS-Ultra_96S", BmsBrand.SMART_BMS, "AA:BB:CC:DD:EE:FE", supportsWifi = true, rssi = -48),
            BmsDevice("bms6", "JK-B1A8S10P_V2", BmsBrand.JK, "22:5E:AA:99:C1:B4", supportsWifi = false, rssi = -85)
        )
    }

    // BMS live physics telemetry loop
    private fun startBmsTelemetrySimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (true) {
                delay(1500) // update speed: 1.5s
                
                // Only simulate dynamic telemetry if a BMS is active/connected
                if (_connectedDevice.value != null) {
                    val chargeOn = _chargeSwitch.value
                    val dischargeOn = _dischargeSwitch.value

                    // Compute live current
                    val targetCurrent = when {
                        chargeOn && dischargeOn -> {
                            // both on: let's fluctuate around net charge/discharge
                            14.2f + Random.nextFloat() * 2.0f
                        }
                        chargeOn -> {
                            // Charging: positive current
                            22.5f + Random.nextFloat() * 1.5f
                        }
                        dischargeOn -> {
                            // Discharging: negative current
                            -12.8f - Random.nextFloat() * 3.5f
                        }
                        else -> {
                            0.0f
                        }
                    }
                    
                    _current.value = targetCurrent

                    // Compute SOC changes based on current flow
                    val socDelta = when {
                        targetCurrent > 0.1f -> {
                            // charging
                            if (_soc.value < 100) {
                                if (Random.nextFloat() > 0.7f) 1 else 0
                            } else 0
                        }
                        targetCurrent < -0.1f -> {
                            // discharging
                            if (_soc.value > 0) {
                                if (Random.nextFloat() > 0.7f) -1 else 0
                            } else 0
                        }
                        else -> 0
                    }
                    _soc.value = (_soc.value + socDelta).coerceIn(0, 100)

                    // Adjust remaining capacity Ah relative to SOC
                    _capacityAh.value = (_paramNominalCapacity.value * (_soc.value / 100.0f)).coerceIn(0.0f, _paramNominalCapacity.value)

                    // Temperature simulation (increases slightly under load or charge)
                    val loadFactor = if (kotlin.math.abs(targetCurrent) > 5.0f) 0.05f else -0.02f
                    _temperature.value = (_temperature.value + loadFactor * Random.nextFloat() + Random.nextFloat() * 0.01f).coerceIn(20.0f, 48.0f)

                    // Update temperature history
                    val currentHistory = _tempHistory.value.toMutableList()
                    currentHistory.add(_temperature.value)
                    if (currentHistory.size > 15) {
                        currentHistory.removeAt(0)
                    }
                    _tempHistory.value = currentHistory

                    // Live Cell balancing simulation
                    val baseCells = _cellVoltages.value.map { voltageVal ->
                        var cellVolt = voltageVal
                        if (targetCurrent > 0.1f) {
                            // voltage rises under charging
                            cellVolt += 0.002f + Random.nextFloat() * 0.001f
                        } else if (targetCurrent < -0.1f) {
                            // voltage drops under load
                            cellVolt -= 0.003f + Random.nextFloat() * 0.001f
                        } else {
                            // rest state drift towards nominal LFP 3.30V
                            if (cellVolt > 3.32f) cellVolt -= 0.0005f
                            else if (cellVolt < 3.28f) cellVolt += 0.0005f
                        }
                        cellVolt.coerceIn(2.6f, _paramOverVoltageCutoff.value + 0.1f)
                    }

                    // Perform active balance simulation if enabled
                    val avgVoltage = baseCells.average().toFloat()
                    val updatedCells = baseCells.map { voltageVal ->
                        var cellVolt = voltageVal
                        if (_autoBalanceActive.value) {
                            val diff = cellVolt - avgVoltage
                            // Pull the cell voltage closer to the pack average dynamically
                            cellVolt -= diff * 0.15f
                        }
                        cellVolt.coerceIn(2.6f, _paramOverVoltageCutoff.value + 0.1f)
                    }
                    _cellVoltages.value = updatedCells

                    // Pack total voltage sum of cell voltages
                    _voltage.value = updatedCells.sum()

                    // Randomly log protection alerts if loads are high
                    if (_temperature.value > 45.0f && warningLogs.none { it.title.contains("Temperature") }) {
                        warningLogs.add(BmsWarning("w_temp", "High pack temperature trigger limit", "Medium", "Just Now"))
                    }
                } else {
                    // No connected device: zero out active live indicators
                    _current.value = 0.0f
                    _voltage.value = 0.0f
                    _soc.value = 0
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
    }
}
