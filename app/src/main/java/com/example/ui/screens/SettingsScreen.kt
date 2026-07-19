package com.example.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.ui.components.UserAuthGate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BmsViewModel
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.CyberRed
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TechDarkBg
import com.example.ui.theme.TechDarkSurface
import com.example.ui.theme.TechLightBg
import com.example.ui.theme.TechLightSurface

@Composable
fun SettingsScreen(
    viewModel: BmsViewModel,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val userEditAccessGranted by viewModel.userEditAccessGranted.collectAsState()

    val screenBg = if (isDark) TechDarkBg else TechLightBg
    val cardBg = if (isDark) TechDarkSurface else TechLightSurface
    val textColor = if (isDark) Color.White else Color(0xFF111827)
    val subTextColor = if (isDark) Color.LightGray else Color(0xFF4B5563)
    val borderColor = if (isDark) Color(0xFF1D2636) else Color(0xFFE5E7EB)

    var jbdEnabled by remember { mutableStateOf(true) }
    var jkEnabled by remember { mutableStateOf(true) }
    var dalyEnabled by remember { mutableStateOf(true) }
    var scaleCelsius by remember { mutableStateOf(true) }
    var logsActive by remember { mutableStateOf(false) }

    var masterEmail by remember { mutableStateOf("") }
    var masterPassword by remember { mutableStateOf("") }
    var masterPasswordVisible by remember { mutableStateOf(false) }
    val loginError by viewModel.loginError.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "DREAM GEARS PREFERENCES",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = ElectricBlue,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )
        Text(
            text = "Configure connectivity drivers, diagnostic variables and physical CAN integrations.",
            fontSize = 11.sp,
            color = subTextColor,
            modifier = Modifier.padding(bottom = 16.dp, start = 4.dp)
        )

        // AUTHORIZATION STATE CARD (Master Mode)
        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (isLoggedIn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(CyberGreen.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = CyberGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Master ID Active",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = "Master Mode Authorized",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("logout_master_button")
                        ) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "LOGOUT", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(borderColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Grant Edit Access to User",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = if (isUserLoggedIn) {
                                        "Authorize logged-in user ($userEmail) to edit parameter values."
                                    } else {
                                        "No user account currently logged in to receive permission."
                                    },
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    lineHeight = 13.sp
                                )
                            }
                            Switch(
                                checked = userEditAccessGranted,
                                onCheckedChange = { viewModel.setUserEditAccessGranted(it) },
                                enabled = isUserLoggedIn,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = ElectricBlue,
                                    uncheckedThumbColor = Color.Gray,
                                    uncheckedTrackColor = Color.LightGray.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.testTag("grant_user_edit_switch")
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.DarkGray.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Master ID Operator Portal",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = "Unlock smart parameter programming capabilities",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Master Email Input
                    OutlinedTextField(
                        value = masterEmail,
                        onValueChange = { masterEmail = it },
                        label = { Text("Master Email ID", fontSize = 11.sp) },
                        placeholder = { Text("dgbms@official.com") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("master_email_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = borderColor,
                            focusedLabelColor = NeonBlue,
                            unfocusedLabelColor = Color.Gray,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Master Password Input
                    OutlinedTextField(
                        value = masterPassword,
                        onValueChange = { masterPassword = it },
                        label = { Text("Master Password", fontSize = 11.sp) },
                        placeholder = { Text("••••••••") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Password",
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            val icon = if (masterPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { masterPasswordVisible = !masterPasswordVisible }) {
                                Icon(imageVector = icon, contentDescription = "Toggle password visibility", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        },
                        visualTransformation = if (masterPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("master_password_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = borderColor,
                            focusedLabelColor = NeonBlue,
                            unfocusedLabelColor = Color.Gray,
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        )
                    )

                    if (loginError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = loginError ?: "",
                            color = CyberRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.attemptLogin(masterEmail, masterPassword)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("authorize_master_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "AUTHORIZE MASTER MODE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }

        // USER ACCOUNT & SIGN-UP / SIGN-IN PROFILE CARD
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (isUserLoggedIn) ElectricBlue.copy(alpha = 0.15f) else Color.DarkGray.copy(alpha = 0.2f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isUserLoggedIn) Icons.Default.VerifiedUser else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = if (isUserLoggedIn) ElectricBlue else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (isUserLoggedIn) "User Account Active" else "No User Account Active",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = if (isUserLoggedIn) "Email: $userEmail" else "Sign up or sign in to authorize parameters",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    if (isUserLoggedIn) {
                        Button(
                            onClick = { viewModel.logOutUser() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("logout_user_button")
                        ) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "LOGOUT", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (isUserLoggedIn) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (userEditAccessGranted) CyberGreen.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.05f),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (userEditAccessGranted) CyberGreen.copy(alpha = 0.3f) else borderColor,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (userEditAccessGranted) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (userEditAccessGranted) CyberGreen else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (userEditAccessGranted) {
                                    "PARAMETER EDIT ACCESS: GRANTED BY MASTER"
                                } else {
                                    "PARAMETER EDIT ACCESS: RESTRICTED"
                                },
                                color = if (userEditAccessGranted) CyberGreen else Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                    UserAuthGate(
                        viewModel = viewModel,
                        title = "SIGN IN OR SIGN UP",
                        description = "Create or access your operator profile directly from this preference panel."
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // INTEGRATIONS CARDS
        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BMS DRIVER PROTOCOLS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // JBD Toggle
                PreferenceSwitchRow(
                    label = "JBD Drivers (12S - 24S)",
                    description = "Allow pairing of standard JBD bluetooth modules",
                    checked = jbdEnabled,
                    onCheckedChange = { jbdEnabled = it },
                    testTag = "toggle_jbd"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // JK Toggle
                PreferenceSwitchRow(
                    label = "JK Active Balance Drivers",
                    description = "Include JK bluetooth BLE pairing profile support",
                    checked = jkEnabled,
                    onCheckedChange = { jkEnabled = it },
                    testTag = "toggle_jk"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // DALY Toggle
                PreferenceSwitchRow(
                    label = "DALY Smart Drivers",
                    description = "Pair standard and high current DALY RS485 systems",
                    checked = dalyEnabled,
                    onCheckedChange = { dalyEnabled = it },
                    testTag = "toggle_daly"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SYSTEM DISPLAY CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DISPLAY & TELEMETRY SCALING",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Celsius vs Fahrenheit
                PreferenceSwitchRow(
                    label = "Celsius Temperature Units (°C)",
                    description = "Disable to read temperatures in Fahrenheit (°F)",
                    checked = scaleCelsius,
                    onCheckedChange = { scaleCelsius = it },
                    testTag = "toggle_units"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Global Theme Toggle
                val forcedDarkTheme by viewModel.forcedDarkTheme.collectAsState()
                PreferenceSwitchRow(
                    label = "Automotive Dark Theme Mode",
                    description = "Force dark tech appearance independently of Android system settings",
                    checked = forcedDarkTheme ?: isDark,
                    onCheckedChange = { viewModel.toggleTheme(isDark) },
                    testTag = "toggle_theme_mode"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Developer Logs
                PreferenceSwitchRow(
                    label = "Active Developer Debugger logs",
                    description = "Render low-level Bluetooth GATT characteristics streams",
                    checked = logsActive,
                    onCheckedChange = { logsActive = it },
                    testTag = "toggle_debug_logs"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // PHYSICAL CAN PINOUTS GUIDE CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CAN-BUS & RS485 PINOUT SCHEMES",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "For serial wiring integrations with inverters (Deye, Victron, Growatt etc.), connect the CAN H/L or RS485 pins as configured:",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color(0xFF1D2636) else Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "• RJ45 PIN 4: CAN_H (Electric Blue line)\n• RJ45 PIN 5: CAN_L (Neon Blue line)\n• RJ45 PIN 1: RS485_A\n• RJ45 PIN 2: RS485_B\n• RJ45 PIN 8: Common Ground (GND)",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricBlue,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // FOOTER DETAILS
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Dream Gears • Smart BMS Connectivity App",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = "Build Concept version 3.5.2 • All Rights Reserved",
                fontSize = 9.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun PreferenceSwitchRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val isDark = isSystemInDarkTheme()
    val textColor = if (isDark) Color.White else Color(0xFF111827)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = description,
                fontSize = 10.sp,
                color = Color.Gray,
                lineHeight = 14.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color.LightGray.copy(alpha = 0.3f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
