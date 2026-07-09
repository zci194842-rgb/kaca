package com.example.ui

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraFront
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.camera.core.ImageCapture
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraViewfinder(
    filter: SelfieFilter,
    skinSmooth: Int,
    eyeEnlarge: Int,
    faceThin: Int,
    fillLightMode: FillLightMode,
    fillLightBrightness: Float,
    isSimulatorMode: Boolean,
    onToggleMode: (Boolean) -> Unit,
    onImageCaptureCreated: (ImageCapture) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Request camera permission on startup
    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("camera_viewfinder")
    ) {
        if (isSimulatorMode) {
            // Simulator Mode with interactive aesthetic face
            AestheticPortrait(
                filter = filter,
                skinSmooth = skinSmooth,
                eyeEnlarge = eyeEnlarge,
                faceThin = faceThin,
                fillLightMode = fillLightMode,
                fillLightBrightness = fillLightBrightness,
                modifier = Modifier.fillMaxSize()
            )
        } else if (!cameraPermissionState.status.isGranted) {
            // Camera permission prompt view when permission is not granted for real camera
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1F1F23)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraFront,
                        contentDescription = "需要相机权限",
                        tint = Color(0xFFFFB3C1),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.width(1.dp)) // Placeholder
                    Text(
                        text = "开启实景拍照",
                        fontSize = 16.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = "实景相机需要相机权限才能拍摄您的美丽瞬间",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Spacer(modifier = Modifier.width(1.dp))
                    androidx.compose.material3.Button(
                        onClick = { cameraPermissionState.launchPermissionRequest() },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF758F)
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("授权相机", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        } else {
            // Real Front-Camera Preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Apply live filter on the preview container dynamically
                        if (filter != SelfieFilter.ORIGINAL) {
                            val matrix = ColorMatrix(filter.colorMatrix)
                            drawRect(
                                color = Color.White,
                                size = size,
                                colorFilter = ColorFilter.colorMatrix(matrix),
                                blendMode = androidx.compose.ui.graphics.BlendMode.Color
                            )
                        }
                    }
            ) {
                RealCameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onImageCaptureCreated = onImageCaptureCreated
                )

                // Live Soft-Light tint on real camera preview
                if (fillLightMode != FillLightMode.OFF) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(fillLightMode.color.copy(alpha = fillLightBrightness * 0.35f))
                    )
                }
            }
        }

        // Floating Mode Selector Pill (Beautiful Korean Glassmorphic UI)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xCC2C2C30)) // 3D frosted dark
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Real Camera Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (!isSimulatorMode) Color(0x33FFFFFF) else Color.Transparent)
                    .clickable {
                        if (cameraPermissionState.status.isGranted) {
                            onToggleMode(false)
                        } else {
                            cameraPermissionState.launchPermissionRequest()
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CameraFront,
                    contentDescription = "实景相机",
                    tint = if (!isSimulatorMode) Color(0xFFFFB3C1) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "实景",
                    color = if (!isSimulatorMode) Color(0xFFFFB3C1) else Color.White,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // AI Simulator Button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSimulatorMode) Color(0x33FFFFFF) else Color.Transparent)
                    .clickable { onToggleMode(true) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI虚拟自拍",
                    tint = if (isSimulatorMode) Color(0xFFFFB3C1) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "模拟",
                    color = if (isSimulatorMode) Color(0xFFFFB3C1) else Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }
}
