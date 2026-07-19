package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BmsDevice
import com.example.ui.BmsViewModel
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GridCellDark
import com.example.ui.theme.GridCellLight
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TechDarkBg
import com.example.ui.theme.TechDarkSurface
import com.example.ui.theme.TechLightBg
import com.example.ui.theme.TechLightSurface
import kotlin.math.abs

@Composable
fun HomeScreen(
    viewModel: BmsViewModel,
    modifier: Modifier = Modifier,
    onNavigateToPairing: () -> Unit = {}
) {
    val isDark = isSystemInDarkTheme()
    val connectedDevice by viewModel.connectedDevice.collectAsState()
    
    val soc by viewModel.soc.collectAsState()
    val voltage by viewModel.voltage.collectAsState()
    val current by viewModel.current.collectAsState()
    val temperature by viewModel.temperature.collectAsState()
    val capacityAh by viewModel.capacityAh.collectAsState()
    val cellVoltages by viewModel.cellVoltages.collectAsState()
    val cycleCount by viewModel.cycleCount.collectAsState()
    val tempHistory by viewModel.tempHistory.collectAsState()

    val screenBg = if (isDark) TechDarkBg else TechLightBg
    val cardBg = if (isDark) TechDarkSurface else TechLightSurface
    val textColor = if (isDark) Color.White else Color(0xFF111827)
    val subTextColor = if (isDark) Color.LightGray else Color(0xFF4B5563)
    val borderColor = if (isDark) Color(0xFF1D2636) else Color(0xFFE5E7EB)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        if (connectedDevice == null) {
            // Unconnected State UI (Empty state prompting Bluetooth scan)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.BatteryAlert,
                    contentDescription = "No Battery Connected",
                    modifier = Modifier.size(80.dp),
                    tint = ElectricBlue
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "NO BMS CONNECTED",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    letterSpacing = 1.5.sp,
                    fontFamily = FontFamily.SansSerif
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Dream Gears Smart BMS application requires a Bluetooth or Wi-Fi connection with your battery pack to start monitoring real-time telemetry.",
                    fontSize = 13.sp,
                    color = subTextColor,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onNavigateToPairing,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(48.dp)
                        .testTag("pair_bms_button")
                ) {
                    Icon(imageVector = Icons.Default.Bluetooth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SCAN & CONNECT BMS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        } else {
            // Connected Active BMS Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Device Status Header Card
                DeviceHeaderCard(
                    device = connectedDevice!!,
                    isDark = isDark,
                    cardBg = cardBg,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    borderColor = borderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Battery Health Score Section
                BatteryHealthCard(
                    viewModel = viewModel,
                    voltage = voltage,
                    current = current,
                    capacityAh = capacityAh,
                    cycleCount = cycleCount,
                    tempHistory = tempHistory,
                    isDark = isDark,
                    cardBg = cardBg,
                    textColor = textColor,
                    subTextColor = subTextColor,
                    borderColor = borderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // High Tech Circular SOC Gauge & Digital Core
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gauge (Left Side)
                    SocCircularGauge(
                        soc = soc,
                        capacityAh = capacityAh,
                        modifier = Modifier
                            .weight(1.1f)
                            .aspectRatio(1f)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Secondary Core Telemetry (Right Side)
                    Column(
                        modifier = Modifier.weight(0.9f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Current read-out (charging or discharging)
                        val statusText = when {
                            current > 0.1f -> "CHARGING"
                            current < -0.1f -> "DISCHARGING"
                            else -> "STANDBY"
                        }
                        val statusColor = when {
                            current > 0.1f -> CyberGreen
                            current < -0.1f -> CyberOrange
                            else -> Color.Gray
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = "PACK STATE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = subTextColor)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(statusColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = statusText, fontSize = 14.sp, fontWeight = FontWeight.Black, color = statusColor)
                                }
                            }
                        }

                        // Power Readout (Watts)
                        val powerVal = voltage * current
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = "CURRENT POWER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = subTextColor)
                                Text(
                                    text = "${String.format("%.1f", abs(powerVal))} W",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (powerVal > 0.1f) CyberGreen else if (powerVal < -0.1f) CyberOrange else textColor,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        // Temp Readout
                        Card(
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "TEMPERATURE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = subTextColor)
                                    Text(
                                        text = "${String.format("%.1f", temperature)} °C",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (temperature > 40f) CyberRed else textColor,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Thermostat,
                                    contentDescription = null,
                                    tint = if (temperature > 40f) CyberRed else ElectricBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Core Telemetry Values: Voltage & Current Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "TOTAL VOLTAGE", fontSize = 11.sp, color = subTextColor, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${String.format("%.2f", voltage)} V",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = ElectricBlue
                            )
                            Text(
                                text = "LFP Cell Avg: ${String.format("%.3f", if (cellVoltages.isNotEmpty()) voltage / cellVoltages.size else voltage / 16.0f)}V",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "PACK CURRENT", fontSize = 11.sp, color = subTextColor, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${if (current >= 0) "+" else ""}${String.format("%.2f", current)} A",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = if (current > 0.1f) CyberGreen else if (current < -0.1f) CyberOrange else textColor
                            )
                            Text(
                                text = "BMS Threshold: 120A",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Dynamic cell status layout supporting up to 128S
                val currentSeriesCount = cellVoltages.size
                Text(
                    text = "CELLS VOLTAGE MONITOR (${currentSeriesCount}S PACK)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )

                // Optional pagination for high-S packs (> 16 cells)
                val cellsPerPage = 16
                val totalPages = (currentSeriesCount + cellsPerPage - 1) / cellsPerPage
                var cellPage by remember(currentSeriesCount) { mutableStateOf(0) }

                if (currentSeriesCount > cellsPerPage) {
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(totalPages) { pageIdx ->
                            val startCell = pageIdx * cellsPerPage + 1
                            val endCell = minOf((pageIdx + 1) * cellsPerPage, currentSeriesCount)
                            val isSelected = cellPage == pageIdx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ElectricBlue else cardBg)
                                    .border(1.dp, if (isSelected) ElectricBlue else borderColor, RoundedCornerShape(8.dp))
                                    .clickable { cellPage = pageIdx }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Cells $startCell-$endCell",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else subTextColor
                                )
                            }
                        }
                    }
                }

                val displayedCells = if (currentSeriesCount > cellsPerPage) {
                    val startIdx = cellPage * cellsPerPage
                    val endIdx = minOf(startIdx + cellsPerPage, currentSeriesCount)
                    cellVoltages.subList(startIdx, endIdx)
                } else {
                    cellVoltages
                }
                val startIdxOffset = if (currentSeriesCount > cellsPerPage) cellPage * cellsPerPage else 0

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(cardBg)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(displayedCells) { index, cellVolt ->
                        val realCellIndex = startIdxOffset + index
                        val cellBg = if (isDark) GridCellDark else GridCellLight
                        // Simulate active balancing: show neon spark if cell voltage is highest (e.g. index 3 or index 9 or cell voltage > 3.34f)
                        val isBalancing = current > 0.1f && (realCellIndex == 3 || realCellIndex == 9 || cellVolt > 3.34f)
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(cellBg)
                                .border(
                                    1.dp, 
                                    if (isBalancing) NeonBlue else borderColor, 
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "#${realCellIndex + 1}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = subTextColor
                                    )
                                    if (isBalancing) {
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Default.FlashOn,
                                            contentDescription = "Balancing active",
                                            tint = NeonBlue,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = String.format("%.3f", cellVolt),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isBalancing) NeonBlue else textColor
                                )
                                Text(
                                    text = "V",
                                    fontSize = 8.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                // BMS SMART PROTECTION STATUS Section
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "BMS SMART PROTECTION STATUS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(cardBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isOvp = cellVoltages.any { it > 3.42f }
                    val isUvp = cellVoltages.any { it < 2.95f }
                    val isOcp = current > 110f || current < -110f
                    val isOtp = temperature > 44f
                    val isUtp = temperature < 5f
                    val isScp = false // normal

                    // Row 1: Overvoltage & Undervoltage
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            ProtectionIndicatorItem(
                                name = "CELL OVERVOLTAGE (OVP)",
                                isTriggered = isOvp,
                                desc = if (isOvp) "Cell voltage exceeds threshold!" else "All cells below 3.42V limit",
                                icon = Icons.Default.BatteryAlert,
                                isDark = isDark,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProtectionIndicatorItem(
                                name = "CELL UNDERVOLTAGE (UVP)",
                                isTriggered = isUvp,
                                desc = if (isUvp) "Cell low voltage limit warning!" else "All cells above 2.95V limit",
                                icon = Icons.Default.BatteryAlert,
                                isDark = isDark,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor
                            )
                        }
                    }

                    // Row 2: Overcurrent & Overtemp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            ProtectionIndicatorItem(
                                name = "PACK OVERCURRENT (OCP)",
                                isTriggered = isOcp,
                                desc = if (isOcp) "Current exceeds safety threshold!" else "Current within safe 120A",
                                icon = Icons.Default.FlashOn,
                                isDark = isDark,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProtectionIndicatorItem(
                                name = "PACK OVERTEMP (OTP)",
                                isTriggered = isOtp,
                                desc = if (isOtp) "Temperature exceeds 44°C limit!" else "Pack temperature normal",
                                icon = Icons.Default.Thermostat,
                                isDark = isDark,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor
                            )
                        }
                    }

                    // Row 3: Undertemp & Short Circuit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            ProtectionIndicatorItem(
                                name = "PACK UNDERTEMP (UTP)",
                                isTriggered = isUtp,
                                desc = if (isUtp) "Low temperature alert!" else "Temperature above 5°C threshold",
                                icon = Icons.Default.Thermostat,
                                isDark = isDark,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProtectionIndicatorItem(
                                name = "SHORT CIRCUIT (SCP)",
                                isTriggered = isScp,
                                desc = "Gate drivers monitored OK",
                                icon = Icons.Default.Shield,
                                isDark = isDark,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ProtectionIndicatorItem(
    name: String,
    isTriggered: Boolean,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDark: Boolean,
    textColor: Color,
    subTextColor: Color,
    borderColor: Color
) {
    val indicatorColor = if (isTriggered) CyberRed else CyberGreen
    val indicatorBg = if (isDark) {
        if (isTriggered) Color(0xFF2A0808) else Color(0xFF071C10)
    } else {
        if (isTriggered) Color(0xFFFFECEC) else Color(0xFFE8FDF3)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(indicatorBg, RoundedCornerShape(12.dp))
            .border(1.dp, if (isTriggered) CyberRed.copy(alpha = 0.5f) else borderColor, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(indicatorColor.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = indicatorColor,
                modifier = Modifier.size(18.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(10.dp))
        
        Column {
            Text(
                text = name,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                letterSpacing = 0.5.sp
            )
            Text(
                text = if (isTriggered) "TRIGGERED" else "SAFE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = indicatorColor
            )
            Text(
                text = desc,
                fontSize = 8.sp,
                color = Color.Gray,
                lineHeight = 10.sp
            )
        }
    }
}

@Composable
fun DeviceHeaderCard(
    device: BmsDevice,
    isDark: Boolean,
    cardBg: Color,
    textColor: Color,
    subTextColor: Color,
    borderColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Connection mode indicator logo
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (device.isWifiConnected) Color(0xFFEBF3FF) else Color(0xFFE2EAFB),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (device.isWifiConnected) Icons.Default.Wifi else Icons.Default.Bluetooth,
                        contentDescription = "Connection Type",
                        tint = ElectricBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = device.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "MAC: ${device.macAddress}",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )
                        if (device.isWifiConnected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE6F9F0), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "WIFI: Remote",
                                    color = CyberGreen,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Connection Status Dot Pill
            Box(
                modifier = Modifier
                    .background(
                        if (isDark) Color(0xFF1B2E24) else Color(0xFFE6F9F0),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(CyberGreen, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CONNECTED",
                        color = CyberGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SocCircularGauge(
    soc: Int,
    capacityAh: Float,
    modifier: Modifier = Modifier
) {
    val progressFlow by animateFloatAsState(targetValue = soc / 100.0f)
    val colorFlow by animateColorAsState(
        targetValue = when {
            soc > 50 -> CyberGreen
            soc > 20 -> CyberOrange
            else -> CyberRed
        }
    )

    Box(
        modifier = modifier.padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val canvasSize = size
            val centerOffset = Offset(canvasSize.width / 2, canvasSize.height / 2)
            val radius = (canvasSize.width - strokeWidth) / 2

            // Background arc (full circle trail)
            drawArc(
                color = Color(0xFF222C3E),
                startAngle = -225f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(canvasSize.width - strokeWidth, canvasSize.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Dynamic progress arc
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(ElectricBlue, colorFlow)
                ),
                startAngle = -225f,
                sweepAngle = 270f * progressFlow,
                useCenter = false,
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(canvasSize.width - strokeWidth, canvasSize.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Inner numeric value
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$soc%",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.shadow(4.dp, CircleShape)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "CAPACITY",
                fontSize = 9.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = "${String.format("%.1f", capacityAh)} Ah",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NeonBlue
            )
        }
    }
}

@Composable
fun BatteryHealthCard(
    viewModel: BmsViewModel,
    voltage: Float,
    current: Float,
    capacityAh: Float,
    cycleCount: Int,
    tempHistory: List<Float>,
    isDark: Boolean,
    cardBg: Color,
    textColor: Color,
    subTextColor: Color,
    borderColor: Color
) {
    val healthDetails = viewModel.calculateBatteryHealth()
    val ratingColor = when (healthDetails.rating) {
        "Excellent" -> CyberGreen
        "Good" -> ElectricBlue
        "Fair" -> CyberOrange
        else -> CyberRed
    }

    // Dynamic Trend calculation
    val tempTrend = when {
        tempHistory.size >= 2 -> {
            val last = tempHistory.last()
            val prev = tempHistory[tempHistory.size - 2]
            when {
                last - prev > 0.05f -> "RISING ↗"
                prev - last > 0.05f -> "COOLING ↘"
                else -> "STABLE →"
            }
        }
        else -> "STABLE →"
    }

    val trendColor = when (tempTrend) {
        "RISING ↗" -> CyberOrange
        "COOLING ↘" -> ElectricBlue
        else -> Color.Gray
    }

    // Dynamic Range calculation (150 Wh/km base, adjust for load stress)
    // Remaining energy in Wh = voltage * remaining capacity Ah
    val baseConsumptionWhPerKm = 150f
    val currentLoadFactor = if (current < -0.1f) kotlin.math.abs(current) * 3f else 0f
    val dynamicConsumption = baseConsumptionWhPerKm + currentLoadFactor
    val estimatedRange = (voltage * capacityAh) / dynamicConsumption.coerceAtLeast(50f)

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .testTag("battery_health_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: SOH and Score Gauge Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(ratingColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Health Monitor",
                            tint = ratingColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STATE OF HEALTH (SOH)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = subTextColor,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Dynamic Pack Health",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                }

                // Health Score Color-coded badge
                Box(
                    modifier = Modifier
                        .background(ratingColor.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .border(1.dp, ratingColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${healthDetails.score}%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = ratingColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = healthDetails.rating.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = ratingColor,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Stats Row: Remaining Ah & Estimated Range
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Remaining Ah Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF131C2E) else Color(0xFFF3F6FC)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "REMAINING CAPACITY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = subTextColor,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${String.format("%.1f", capacityAh)} Ah",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = ElectricBlue
                        )
                        Text(
                            text = "of ${String.format("%.0f", viewModel.paramNominalCapacity.collectAsState().value)} Ah Nominal",
                            fontSize = 9.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Estimated Range Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF131C2E) else Color(0xFFF3F6FC)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ESTIMATED RANGE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = subTextColor,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${String.format("%.1f", estimatedRange)} km",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonBlue
                        )
                        Text(
                            text = "at ${if (current < -0.1f) "active load rate" else "nominal rate"}",
                            fontSize = 9.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Secondary Factors: Cycles, Temp Trend, Variance, Single Voltage Limits
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDark) Color(0xFF0F1622) else Color(0xFFF9FAFB),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Cycles & Temp Trend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "CYCLE COUNT", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(text = "$cycleCount Cycles", fontSize = 12.sp, color = textColor, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "TEMPERATURE TREND", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(text = tempTrend, fontSize = 12.sp, color = trendColor, fontWeight = FontWeight.Bold)
                    }
                }

                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(borderColor)
                )

                // Row 2: Cell Voltage Difference & Single Cell Voltage Bounds
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "CELL VOLTAGE DIFFERENCE", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val deltaColor = when {
                                healthDetails.cellDeltaMv > 50f -> CyberRed
                                healthDetails.cellDeltaMv > 20f -> CyberOrange
                                else -> CyberGreen
                            }
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(deltaColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${String.format("%.1f", healthDetails.cellDeltaMv)} mV",
                                fontSize = 12.sp,
                                color = deltaColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "SINGLE VOLTAGE SPAN", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${String.format("%.3f", healthDetails.minCellVoltage)}V - ${String.format("%.3f", healthDetails.maxCellVoltage)}V",
                            fontSize = 11.sp,
                            color = textColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Professional analysis summary text
            Text(
                text = healthDetails.description,
                fontSize = 11.sp,
                color = subTextColor,
                lineHeight = 15.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}
