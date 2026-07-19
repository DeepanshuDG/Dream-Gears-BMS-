package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.BmsViewModel
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TechDarkBg
import com.example.ui.theme.TechDarkSurface
import com.example.ui.theme.TechLightBg
import com.example.ui.theme.TechLightSurface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ParametersScreen(
    viewModel: BmsViewModel,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val userEditAccessGranted by viewModel.userEditAccessGranted.collectAsState()

    // Determine if the parameters can be edited
    val canEdit = isLoggedIn || (isUserLoggedIn && userEditAccessGranted)

    val screenBg = if (isDark) TechDarkBg else TechLightBg
    val cardBg = if (isDark) TechDarkSurface else TechLightSurface
    val textColor = if (isDark) Color.White else Color(0xFF111827)
    val subTextColor = if (isDark) Color.LightGray else Color(0xFF4B5563)
    val borderColor = if (isDark) Color(0xFF1D2636) else Color(0xFFE5E7EB)

    val overVoltageVal by viewModel.paramOverVoltageCutoff.collectAsState()
    val overVoltageReleaseVal by viewModel.paramOverVoltageRelease.collectAsState()
    val underVoltageVal by viewModel.paramUnderVoltageCutoff.collectAsState()
    val underVoltageReleaseVal by viewModel.paramUnderVoltageRelease.collectAsState()
    val overCurrentVal by viewModel.paramOverCurrentCutoff.collectAsState()
    val overCurrentReleaseDelayVal by viewModel.paramOverCurrentReleaseDelay.collectAsState()
    val overTempVal by viewModel.paramOverTempCutoff.collectAsState()
    val overTempReleaseVal by viewModel.paramOverTempRelease.collectAsState()
    val nominalCapacityVal by viewModel.paramNominalCapacity.collectAsState()
    val balanceThreshVal by viewModel.paramCellBalanceThreshold.collectAsState()
    val bmsSeriesVal by viewModel.bmsSeries.collectAsState()

    var overVoltage by remember { mutableStateOf(overVoltageVal.toString()) }
    var overVoltageRelease by remember { mutableStateOf(overVoltageReleaseVal.toString()) }
    var underVoltage by remember { mutableStateOf(underVoltageVal.toString()) }
    var underVoltageRelease by remember { mutableStateOf(underVoltageReleaseVal.toString()) }
    var overCurrent by remember { mutableStateOf(overCurrentVal.toString()) }
    var overCurrentReleaseDelay by remember { mutableStateOf(overCurrentReleaseDelayVal.toString()) }
    var overTemp by remember { mutableStateOf(overTempVal.toString()) }
    var overTempRelease by remember { mutableStateOf(overTempReleaseVal.toString()) }
    var nominalCapacity by remember { mutableStateOf(nominalCapacityVal.toString()) }
    var balanceThresh by remember { mutableStateOf(balanceThreshVal.toString()) }
    var bmsSeries by remember(bmsSeriesVal) { mutableStateOf(bmsSeriesVal.toString()) }

    var showSuccessBanner by remember { mutableStateOf(false) }
    var showMasterLoginDialog by remember { mutableStateOf(false) }

    // Sync input fields with live values when NOT in edit mode
    LaunchedEffect(
        overVoltageVal, overVoltageReleaseVal,
        underVoltageVal, underVoltageReleaseVal,
        overCurrentVal, overCurrentReleaseDelayVal,
        overTempVal, overTempReleaseVal,
        nominalCapacityVal, balanceThreshVal, bmsSeriesVal, canEdit
    ) {
        if (!canEdit) {
            overVoltage = overVoltageVal.toString()
            overVoltageRelease = overVoltageReleaseVal.toString()
            underVoltage = underVoltageVal.toString()
            underVoltageRelease = underVoltageReleaseVal.toString()
            overCurrent = overCurrentVal.toString()
            overCurrentReleaseDelay = overCurrentReleaseDelayVal.toString()
            overTemp = overTempVal.toString()
            overTempRelease = overTempReleaseVal.toString()
            nominalCapacity = nominalCapacityVal.toString()
            balanceThresh = balanceThreshVal.toString()
            bmsSeries = bmsSeriesVal.toString()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BMS PROGRAMMING MODULE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ElectricBlue,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "View and customize live smart battery limits and registers.",
                        fontSize = 11.sp,
                        color = subTextColor,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (isLoggedIn) {
                    Box(
                        modifier = Modifier
                            .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, CyberGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "MASTER MODE ACTIVE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                        }
                    }
                } else if (canEdit) {
                    // User edit mode active
                    Box(
                        modifier = Modifier
                            .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, CyberGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "EDIT GRANTED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CyberGreen)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(Color.Gray.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "PARAMETERS LOCKED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Authorization Status Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(
                        if (canEdit) CyberGreen.copy(alpha = 0.08f) else Color.Gray.copy(alpha = 0.08f),
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        if (canEdit) CyberGreen.copy(alpha = 0.3f) else borderColor,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (canEdit) CyberGreen.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (canEdit) Icons.Default.VerifiedUser else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (canEdit) CyberGreen else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (canEdit) {
                                if (isLoggedIn) "Master Mode Authorized" else "User Account Authorized"
                            } else {
                                "Read-Only / Live Parameters View"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Text(
                            text = if (canEdit) {
                                if (isLoggedIn) "You are logged in as Master. Full register write capability active." else "Authorized via your account ($userEmail) with delegated Master access."
                            } else {
                                "Register changes are locked. Authorize with Master ID or log into a granted user account to write modifications."
                            },
                            fontSize = 10.sp,
                            color = Color.Gray,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Success update banner
            AnimatedVisibility(
                visible = showSuccessBanner,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, CyberGreen, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Update, contentDescription = null, tint = CyberGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Smart BMS parameter registers written successfully!",
                            color = CyberGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Safety Warning disclaimer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(CyberRed.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .border(1.dp, CyberRed.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = CyberRed, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "CAUTION: Modifying cell limits incorrectly can cause battery pack degradation, damage, or fire. Program only matching LiFePO4 or NMC datasheet specifications.",
                        color = if (isDark) Color.LightGray else Color(0xFF7F1D1D),
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }

            // Configuration Inputs Card
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PROGRAMMING PARAMETERS (REGISTER VALUES)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Over-voltage limit input
                    ParamInputRow(
                        label = "Over-Voltage Cutoff Limit (V)",
                        value = overVoltage,
                        onValueChange = { overVoltage = it },
                        placeholder = "3.65",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_over_voltage",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Over-voltage release input
                    ParamInputRow(
                        label = "Over-Voltage Release/Recovery (V)",
                        value = overVoltageRelease,
                        onValueChange = { overVoltageRelease = it },
                        placeholder = "3.45",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_over_voltage_release",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Under-voltage limit input
                    ParamInputRow(
                        label = "Under-Voltage Cutoff Limit (V)",
                        value = underVoltage,
                        onValueChange = { underVoltage = it },
                        placeholder = "2.50",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_under_voltage",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Under-voltage release input
                    ParamInputRow(
                        label = "Under-Voltage Release/Recovery (V)",
                        value = underVoltageRelease,
                        onValueChange = { underVoltageRelease = it },
                        placeholder = "2.90",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_under_voltage_release",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Over-current threshold
                    ParamInputRow(
                        label = "BMS Over-Current Trigger (A)",
                        value = overCurrent,
                        onValueChange = { overCurrent = it },
                        placeholder = "120.0",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_over_current",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Over-current release delay
                    ParamInputRow(
                        label = "BMS Over-Current Auto-Release Delay (s)",
                        value = overCurrentReleaseDelay,
                        onValueChange = { overCurrentReleaseDelay = it },
                        placeholder = "10.0",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_over_current_release_delay",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Over-temp cutoff
                    ParamInputRow(
                        label = "Over-Temp Protection Cutoff (°C)",
                        value = overTemp,
                        onValueChange = { overTemp = it },
                        placeholder = "65.0",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_over_temp",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Over-temp release
                    ParamInputRow(
                        label = "Over-Temp Protection Release (°C)",
                        value = overTempRelease,
                        onValueChange = { overTempRelease = it },
                        placeholder = "50.0",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_over_temp_release",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Nominal Capacity
                    ParamInputRow(
                        label = "Total Nominal Capacity (Ah)",
                        value = nominalCapacity,
                        onValueChange = { nominalCapacity = it },
                        placeholder = "150.0",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_nominal_capacity",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Cell Balance threshold
                    ParamInputRow(
                        label = "Cell Balance Starting Threshold (V)",
                        value = balanceThresh,
                        onValueChange = { balanceThresh = it },
                        placeholder = "3.40",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_balance_threshold",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // BMS Series Support
                    ParamInputRow(
                        label = "BMS Series Support (3S - 128S)",
                        value = bmsSeries,
                        onValueChange = { bmsSeries = it },
                        placeholder = "16",
                        isDark = isDark,
                        borderColor = borderColor,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "param_bms_series",
                        enabled = canEdit
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Save Button or Login Trigger
                    Button(
                        onClick = {
                            if (canEdit) {
                                val oV = overVoltage.toFloatOrNull() ?: overVoltageVal
                                val oVR = overVoltageRelease.toFloatOrNull() ?: overVoltageReleaseVal
                                val uV = underVoltage.toFloatOrNull() ?: underVoltageVal
                                val uVR = underVoltageRelease.toFloatOrNull() ?: underVoltageReleaseVal
                                val oC = overCurrent.toFloatOrNull() ?: overCurrentVal
                                val oCRD = overCurrentReleaseDelay.toFloatOrNull() ?: overCurrentReleaseDelayVal
                                val oT = overTemp.toFloatOrNull() ?: overTempVal
                                val oTR = overTempRelease.toFloatOrNull() ?: overTempReleaseVal
                                val nC = nominalCapacity.toFloatOrNull() ?: nominalCapacityVal
                                val bT = balanceThresh.toFloatOrNull() ?: balanceThreshVal
                                val sV = bmsSeries.toIntOrNull()?.coerceIn(3, 128) ?: bmsSeriesVal

                                viewModel.saveParameters(oV, oVR, uV, uVR, oC, oCRD, oT, oTR, nC, bT, sV)

                                CoroutineScope(Dispatchers.Main).launch {
                                    showSuccessBanner = true
                                    delay(3000)
                                    showSuccessBanner = false
                                }
                            }
                        },
                        enabled = canEdit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            disabledContainerColor = Color.Gray.copy(alpha = 0.5f),
                            contentColor = Color.White,
                            disabledContentColor = Color.White.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_parameters_button")
                    ) {
                        Icon(
                            imageVector = if (canEdit) Icons.Default.Save else Icons.Default.Lock,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (canEdit) "WRITE REGISTER REGULATORS" else "🔒 WRITE ACCESS RESTRICTED",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ParamInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isDark: Boolean,
    borderColor: Color,
    textColor: Color,
    subTextColor: Color,
    testTag: String,
    enabled: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = subTextColor,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonBlue,
                unfocusedBorderColor = borderColor,
                disabledBorderColor = borderColor.copy(alpha = 0.5f),
                focusedTextColor = textColor,
                unfocusedTextColor = textColor,
                disabledTextColor = textColor.copy(alpha = 0.7f),
                disabledLabelColor = subTextColor.copy(alpha = 0.5f)
            )
        )
    }
}
