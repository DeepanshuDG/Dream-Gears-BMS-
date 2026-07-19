package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BmsBrand
import com.example.ui.BmsDevice
import com.example.ui.BmsViewModel
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TechDarkBg
import com.example.ui.theme.TechDarkSurface
import com.example.ui.theme.TechLightBg
import com.example.ui.theme.TechLightSurface
import com.example.ui.components.UserAuthGate

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ConnectionScreen(
    viewModel: BmsViewModel,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val isScanning by viewModel.isScanning.collectAsState()
    val availableDevices by viewModel.availableDevices.collectAsState()
    val connectedDevice by viewModel.connectedDevice.collectAsState()
    val qrActive by viewModel.qrScannerActive.collectAsState()
    val wifiSetupDevice by viewModel.wifiSetupDevice.collectAsState()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()

    @OptIn(ExperimentalPermissionsApi::class)
    val btLocationPermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            android.Manifest.permission.BLUETOOTH_SCAN,
            android.Manifest.permission.BLUETOOTH_CONNECT,
            android.Manifest.permission.BLUETOOTH_ADVERTISE,
            android.Manifest.permission.ACCESS_WIFI_STATE,
            android.Manifest.permission.CHANGE_WIFI_STATE,
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        )
    )

    val screenBg = if (isDark) TechDarkBg else TechLightBg
    val cardBg = if (isDark) TechDarkSurface else TechLightSurface
    val textColor = if (isDark) Color.White else Color(0xFF111827)
    val subTextColor = if (isDark) Color.LightGray else Color(0xFF4B5563)
    val borderColor = if (isDark) Color(0xFF1D2636) else Color(0xFFE5E7EB)

    // Animation for spinner
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        if (qrActive) {
            // Simulated Camera QR Code Scanner Overlay
            SimulatedQrScannerOverlay(
                onClose = { viewModel.setQrScannerActive(false) },
                onScanSuccess = {
                    viewModel.setQrScannerActive(false)
                    // Auto-pair with DGBMS Pro Edge upon scanning
                    val dgbms = availableDevices.firstOrNull { it.id == "bms4" } ?: availableDevices.first()
                    viewModel.connectDevice(dgbms)
                },
                isDark = isDark
            )
        } else {
            // Main Connection Panel
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Device Scan Header Control Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "SMART BMS PAIRING HUB",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ElectricBlue,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Locate, connect and program JBD, JK, DALY and brand-specific battery management modules.",
                            fontSize = 11.sp,
                            color = subTextColor,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        // Permissions status badges for connecting real smart bms
                        val context = LocalContext.current
                        val hasBluetooth = ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) == android.content.pm.PackageManager.PERMISSION_GRANTED &&
                                ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        val hasLocation = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        val hasWifi = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_WIFI_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        val hasCamera = ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        val hasStorage = ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "HARDWARE TELEMETRY ACCESS STATUS:",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF4B5563),
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple("Bluetooth", hasBluetooth, Icons.Default.Bluetooth),
                                Triple("WiFi", hasWifi, Icons.Default.Wifi),
                                Triple("Location", hasLocation, Icons.Default.LocationOn),
                                Triple("Camera", hasCamera, Icons.Default.CameraAlt),
                                Triple("Storage", hasStorage, Icons.Default.Folder)
                            ).forEach { (label, granted, icon) ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            color = if (granted) Color(0x1F10B981) else Color(0x1FEF4444),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (granted) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFEF4444).copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable {
                                            if (!granted) {
                                                btLocationPermissionsState.launchMultiplePermissionRequest()
                                            }
                                        }
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (granted) Color(0xFF10B981) else Color(0xFFEF4444),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = label,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (granted) Color(0xFF10B981) else Color(0xFFEF4444)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (btLocationPermissionsState.allPermissionsGranted) {
                                        viewModel.startScanning()
                                    } else {
                                        btLocationPermissionsState.launchMultiplePermissionRequest()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(10.dp),
                                enabled = !isScanning,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("scan_bt_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .rotate(if (isScanning) rotation else 0f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isScanning) "SCANNING..." else "DISCOVER BT",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = { viewModel.setQrScannerActive(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF1E2638) else Color(0xFFE5E7EB)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("scan_qr_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = if (isDark) Color.White else Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SCAN QR CODE",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color.Black
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Connection Tips / Wifi Banner
                if (connectedDevice != null && !connectedDevice!!.isWifiConnected) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDark) Color(0xFF132030) else Color(0xFFEBF3FF),
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                ElectricBlue.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = ElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "WiFi Cloud Sync Available",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = "Configure Wi-Fi on ${connectedDevice!!.name} below to start remote monitoring from anywhere.",
                                    fontSize = 10.sp,
                                    color = subTextColor,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Scan / Active Devices List Header
                Text(
                    text = if (isScanning) "SCANNING FREQUENCIES (RSSI LIMITS)..." else "BMS MODULES DETECTED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )

                if (isScanning && availableDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ElectricBlue)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(availableDevices) { device ->
                            DeviceListItem(
                                device = device,
                                isDark = isDark,
                                cardBg = cardBg,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                borderColor = borderColor,
                                onConnectClick = { viewModel.connectDevice(device) },
                                onWifiClick = { viewModel.setWifiSetupDevice(device) }
                            )
                        }
                    }
                }
            }
        }

        // WiFi Configuration Dialog
        if (wifiSetupDevice != null) {
            WifiConfigDialog(
                device = wifiSetupDevice!!,
                onDismiss = { viewModel.setWifiSetupDevice(null) },
                onConfirm = { ssid, _ ->
                    viewModel.connectDeviceToWifi(wifiSetupDevice!!, ssid)
                },
                isDark = isDark
            )
        }
    }
}

@Composable
fun DeviceListItem(
    device: BmsDevice,
    isDark: Boolean,
    cardBg: Color,
    textColor: Color,
    subTextColor: Color,
    borderColor: Color,
    onConnectClick: () -> Unit,
    onWifiClick: () -> Unit
) {
    val brandTagColor = when (device.brand) {
        BmsBrand.JBD -> Color(0xFF2196F3)
        BmsBrand.JK -> Color(0xFFE91E63)
        BmsBrand.DALY -> Color(0xFFF44336)
        BmsBrand.SMART_BMS -> ElectricBlue
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (device.isConnected) ElectricBlue else borderColor,
                RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Device Brand Tag and RSSI indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(brandTagColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = device.brand.name,
                            color = brandTagColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RSSI: ${device.rssi} dBm",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Name
                Text(
                    text = device.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                // MAC Address & Supports WiFi section
                Text(
                    text = device.macAddress,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Icons block (Bluetooth and WiFi)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth Connected Capability",
                        tint = ElectricBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Bluetooth",
                        fontSize = 9.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(end = 12.dp)
                    )

                    if (device.supportsWifi) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Wi-Fi Connectivity Supported",
                            tint = NeonBlue,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (device.isWifiConnected) "Wi-Fi (Linked to ${device.wifiSsid})" else "Wi-Fi Ready",
                            fontSize = 9.sp,
                            color = if (device.isWifiConnected) CyberGreen else Color.Gray,
                            fontWeight = if (device.isWifiConnected) FontWeight.Bold else FontWeight.Normal
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.WifiOff,
                            contentDescription = "No Wi-Fi Capability",
                            tint = Color.Gray,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "No Wi-Fi Support",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Connection Action Buttons Column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Connect BT
                Button(
                    onClick = onConnectClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (device.isConnected) CyberOrange else ElectricBlue
                    ),
                    modifier = Modifier
                        .width(96.dp)
                        .height(32.dp)
                ) {
                    Text(
                        text = if (device.isConnected) "DISCONNECT" else "CONNECT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Connect WiFi if supported and BT is connected
                if (device.supportsWifi && device.isConnected) {
                    Button(
                        onClick = onWifiClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (device.isWifiConnected) CyberGreen else Color(0xFF1E2638)
                        ),
                        modifier = Modifier
                            .width(96.dp)
                            .height(32.dp)
                    ) {
                        Text(
                            text = if (device.isWifiConnected) "WIFI LINKED" else "LINK WIFI",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SimulatedQrScannerOverlay(
    onClose: () -> Unit,
    onScanSuccess: () -> Unit,
    isDark: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    DisposableEffect(Unit) {
        onDispose {
            try {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                if (cameraProviderFuture.isDone) {
                    cameraProviderFuture.get().unbindAll()
                } else {
                    cameraProviderFuture.addListener({
                        try {
                            cameraProviderFuture.get().unbindAll()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(context))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserY by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserY"
    )

    // Simulation of scanning target detection once camera feed is active
    LaunchedEffect(cameraPermissionState.status.isGranted) {
        if (cameraPermissionState.status.isGranted) {
            delay(4000)
            onScanSuccess()
        }
    }

    if (!cameraPermissionState.status.isGranted) {
        // Request Permission View
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "CAMERA PERMISSION REQUIRED",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Authorize camera access to scan QR codes on your smart BMS box to instantly identify, pair and configuration connection.",
                fontSize = 12.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { cameraPermissionState.launchPermissionRequest() },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).fillMaxWidth(0.8f)
            ) {
                Text("ALLOW CAMERA ACCESS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onClose) {
                Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    } else {
        // CameraX live preview with scanning overlay UI
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview
                            )
                        } catch (e: Exception) {
                            // Graceful fallback on virtual devices/emulators with no camera hardware
                            e.printStackTrace()
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Scanning Finder Mask Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                // Close Button
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Scanner",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Viewfinder Frame and Text
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ALIGN QR CODE ON BMS BOX",
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                    
                    Text(
                        text = "Align inside viewfinder to pair automatically",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
                    )

                    // Scanning Box Viewfinder
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .border(3.dp, Color.White, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = this.size.width
                                val h = this.size.height

                                // Corner blocks
                                drawRect(Color.White.copy(alpha = 0.8f), Offset(20f, 20f), Size(50f, 50f))
                                drawRect(Color.White.copy(alpha = 0.8f), Offset(w - 70f, 20f), Size(50f, 50f))
                                drawRect(Color.White.copy(alpha = 0.8f), Offset(20f, h - 70f), Size(50f, 50f))
                            }

                            // Scanning Laser Sweep Line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.015f)
                                    .align(Alignment.TopCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(NeonBlue, Color.Transparent)
                                        )
                                    )
                                    .padding(top = 240.dp * laserY) // animated
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    Button(
                        onClick = onScanSuccess,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "SIMULATE DISCOVER SUCCESS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun WifiConfigDialog(
    device: BmsDevice,
    onDismiss: () -> Unit,
    onConfirm: (ssid: String, pass: String) -> Unit,
    isDark: Boolean
) {
    var ssid by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val dialogBg = if (isDark) TechDarkSurface else TechLightSurface
    val primaryText = if (isDark) Color.White else Color(0xFF1F2937)
    val secondaryText = if (isDark) Color.LightGray else Color(0xFF4B5563)
    val borderColor = if (isDark) Color(0xFF2E3B50) else Color(0xFFD1D5DB)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogBg,
        title = {
            Column {
                Text(
                    text = "BMS WI-FI CONNECTION",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricBlue
                )
                Text(
                    text = "Provide networks config for ${device.name}",
                    fontSize = 11.sp,
                    color = secondaryText,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = ssid,
                    onValueChange = { ssid = it },
                    label = { Text("WiFi Network SSID") },
                    placeholder = { Text("Home_Battery_Net") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wifi_ssid_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = borderColor,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Network Security Password") },
                    placeholder = { Text("••••••••") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wifi_password_input"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = borderColor,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (ssid.isNotBlank()) {
                        onConfirm(ssid, password)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "CONNECT WI-FI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "CANCEL", color = secondaryText, fontSize = 11.sp)
            }
        }
    )
}
