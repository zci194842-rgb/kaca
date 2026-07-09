package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.graphics.graphicsLayer
import com.example.data.SelfiePhoto
import com.example.ui.theme.GreySlate
import com.example.ui.theme.PinkAccent
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkSecondary
import java.io.File
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat

@Composable
fun SomiCameraApp(viewModel: CameraViewModel) {
    val context = LocalContext.current
    
    // Core VM states
    val filter by viewModel.selectedFilter.collectAsState()
    val skinSmooth by viewModel.skinSmoothLevel.collectAsState()
    val eyeEnlarge by viewModel.eyeEnlargeLevel.collectAsState()
    val faceThin by viewModel.faceThinLevel.collectAsState()
    val fillLightMode by viewModel.fillLightMode.collectAsState()
    val fillLightBrightness by viewModel.fillLightBrightness.collectAsState()
    val isSimulatorMode by viewModel.isSimulatorMode.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    
    // UI Local states
    var activeImageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: 美颜, 1: 滤镜, 2: 补光灯
    var isGalleryOpen by remember { mutableStateOf(false) }
    val capturedPhoto by viewModel.capturedPhoto.collectAsState()
    val showShareSheet by viewModel.showShareSheet.collectAsState()
    val photosList by viewModel.takenPhotos.collectAsState()

    // Floating animation offset for 3D panels
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    val floatingOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatingY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF8D7DA), // Pale pink/rose
                        Color(0xFFE2E3E5), // Warm neutral grey
                        Color(0xFFF1F3F5)  // Light cool slate
                    )
                )
            )
    ) {
        // Floating Minimal Accent 1: left glowing blurred pink circle
        Box(
            modifier = Modifier
                .offset(x = (-30).dp, y = 200.dp)
                .size(width = 120.dp, height = 240.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFB3C1).copy(alpha = 0.25f))
                .blur(45.dp)
        )

        // Floating Minimal Accent 2: right glowing blurred grey-blue circle
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 50.dp, y = (-200).dp)
                .size(180.dp)
                .clip(CircleShape)
                .background(Color(0xFF8E8E93).copy(alpha = 0.2f))
                .blur(55.dp)
        )

        // ----------------- camera view area & soft light ring (Bento Rounded Form) -----------------
        val viewfinderPadding = if (fillLightMode != FillLightMode.OFF) 24.dp else 0.dp
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 114.dp, bottom = 416.dp, start = 16.dp, end = 16.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(Color.White.copy(alpha = 0.15f))
                .border(
                    width = if (fillLightMode != FillLightMode.OFF) 6.dp else 2.dp,
                    color = if (fillLightMode != FillLightMode.OFF) fillLightMode.color else Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(36.dp)
                )
                .shadow(
                    elevation = if (fillLightMode != FillLightMode.OFF) 16.dp else 4.dp,
                    shape = RoundedCornerShape(36.dp),
                    clip = false
                )
        ) {
            CameraViewfinder(
                filter = filter,
                skinSmooth = skinSmooth,
                eyeEnlarge = eyeEnlarge,
                faceThin = faceThin,
                fillLightMode = fillLightMode,
                fillLightBrightness = fillLightBrightness,
                isSimulatorMode = isSimulatorMode,
                onToggleMode = { viewModel.setSimulatorMode(it) },
                onImageCaptureCreated = { activeImageCapture = it },
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic Beauty Label Overlay at bottom-right corner (Bento visual style)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 14.dp, end = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.65f))
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Active face preset",
                        tint = PinkAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (filter != SelfieFilter.ORIGINAL) {
                            "${filter.displayName} | 磨皮 ${skinSmooth}%"
                        } else {
                            "磨皮 ${skinSmooth}%"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreySlate.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // ----------------- Top Title Bar (Frosted Bento Glass Header) -----------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 54.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Somi Cam",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GreySlate,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "소米캠 • K-Glow",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = PinkAccent,
                    letterSpacing = 1.2.sp
                )
            }

            // Soft light status info pill (HTML Header layout)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.4f))
                        .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        .clickable {
                            Toast.makeText(context, "柔光微风：九宫格柔光人像自拍", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Soft light",
                        tint = if (fillLightMode != FillLightMode.OFF) PinkAccent else GreySlate.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (fillLightMode != FillLightMode.OFF) {
                            "柔光: ${fillLightMode.displayName} ${(fillLightBrightness * 100).toInt()}%"
                        } else {
                            "柔光: 已关闭"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreySlate.copy(alpha = 0.8f),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // ----------------- Floating Bento Grid Panel (美颜 / 滤镜 / 补光灯) -----------------
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 138.dp)
                .fillMaxWidth()
                .offset(y = floatingOffset.dp) // breathing motion
                .padding(horizontal = 20.dp)
        ) {
            // Elegant Bento Modular Card with White/45% opacity background
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White.copy(alpha = 0.45f))
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(18.dp)
                    .testTag("floating_control_card")
            ) {
                // Category Tabs (HTML inspired list with bottom active indicator)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    val tabs = listOf("美颜 (Beauty)", "滤镜 (Filters)", "柔光 (Soft Light)")
                    tabs.forEachIndexed { index, title ->
                        Column(
                            modifier = Modifier
                                .clickable { activeTab = index }
                                .padding(bottom = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (activeTab == index) GreySlate else GreySlate.copy(alpha = 0.5f)
                            )
                            if (activeTab == index) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .height(2.dp)
                                        .width(28.dp)
                                        .background(PinkAccent, RoundedCornerShape(1.dp))
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Tab Contents rendered in asymmetrical, beautiful Bento grids
                when (activeTab) {
                    0 -> { // Beauty Bento Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Row 1: Smooth Slider + Smooth Info Tile
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Slider Tile (2/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(2f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                                        Text(
                                            text = "磨皮美白",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreySlate.copy(alpha = 0.7f)
                                        )
                                        Slider(
                                            value = skinSmooth.toFloat(),
                                            onValueChange = { viewModel.setSkinSmoothLevel(it.toInt()) },
                                            valueRange = 0f..100f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = PinkAccent,
                                                activeTrackColor = PinkPrimary,
                                                inactiveTrackColor = GreySlate.copy(alpha = 0.1f)
                                            ),
                                            modifier = Modifier.testTag("smooth_slider")
                                        )
                                    }
                                }
                                // Stat Tile (1/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (skinSmooth > 0) Color(0xFFFFF0F2) else Color.White.copy(alpha = 0.6f))
                                        .border(
                                            width = 1.dp,
                                            color = if (skinSmooth > 0) PinkPrimary else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { viewModel.setSkinSmoothLevel(if (skinSmooth > 0) 0 else 50) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Face,
                                            contentDescription = null,
                                            tint = if (skinSmooth > 0) PinkAccent else GreySlate.copy(alpha = 0.5f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "磨皮: $skinSmooth%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (skinSmooth > 0) PinkAccent else GreySlate
                                        )
                                    }
                                }
                            }

                            // Row 2: Eyes Info Tile + Eyes Slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Stat Tile (1/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (eyeEnlarge > 0) Color(0xFFFFF0F2) else Color.White.copy(alpha = 0.6f))
                                        .border(
                                            width = 1.dp,
                                            color = if (eyeEnlarge > 0) PinkPrimary else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { viewModel.setEyeEnlargeLevel(if (eyeEnlarge > 0) 0 else 50) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = null,
                                            tint = if (eyeEnlarge > 0) PinkAccent else GreySlate.copy(alpha = 0.5f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "大眼: $eyeEnlarge%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (eyeEnlarge > 0) PinkAccent else GreySlate
                                        )
                                    }
                                }
                                // Slider Tile (2/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(2f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                                        Text(
                                            text = "元气大眼",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreySlate.copy(alpha = 0.7f)
                                        )
                                        Slider(
                                            value = eyeEnlarge.toFloat(),
                                            onValueChange = { viewModel.setEyeEnlargeLevel(it.toInt()) },
                                            valueRange = 0f..100f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = PinkAccent,
                                                activeTrackColor = PinkPrimary,
                                                inactiveTrackColor = GreySlate.copy(alpha = 0.1f)
                                            ),
                                            modifier = Modifier.testTag("eyes_slider")
                                        )
                                    }
                                }
                            }

                            // Row 3: Slim Slider + Slim Info Tile
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Slider Tile (2/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(2f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                                        Text(
                                            text = "韩式瘦脸",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GreySlate.copy(alpha = 0.7f)
                                        )
                                        Slider(
                                            value = faceThin.toFloat(),
                                            onValueChange = { viewModel.setFaceThinLevel(it.toInt()) },
                                            valueRange = 0f..100f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = PinkAccent,
                                                activeTrackColor = PinkPrimary,
                                                inactiveTrackColor = GreySlate.copy(alpha = 0.1f)
                                            ),
                                            modifier = Modifier.testTag("face_slider")
                                        )
                                    }
                                }
                                // Stat Tile (1/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (faceThin > 0) Color(0xFFFFF0F2) else Color.White.copy(alpha = 0.6f))
                                        .border(
                                            width = 1.dp,
                                            color = if (faceThin > 0) PinkPrimary else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { viewModel.setFaceThinLevel(if (faceThin > 0) 0 else 50) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = if (faceThin > 0) PinkAccent else GreySlate.copy(alpha = 0.5f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "瘦脸: $faceThin%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (faceThin > 0) PinkAccent else GreySlate
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> { // Filters Bento Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Top header tile of filter selection
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.5f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "当前推荐滤镜",
                                            fontSize = 9.sp,
                                            color = GreySlate.copy(alpha = 0.5f),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = filter.displayName + " • " + filter.description,
                                            fontSize = 12.sp,
                                            color = GreySlate,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(PinkAccent, CircleShape)
                                    )
                                }
                            }

                            // Grid of 6 Filters (3 columns)
                            val filters = SelfieFilter.values()
                            val chunkedFilters = filters.toList().chunked(3)
                            chunkedFilters.forEach { rowFilters ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowFilters.forEach { item ->
                                        val isSelected = filter == item
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1.02f)
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(if (isSelected) Color(0xFFFFF0F2) else Color.White.copy(alpha = 0.6f))
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) PinkAccent else Color.White.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(18.dp)
                                                )
                                                .clickable { viewModel.selectFilter(item) }
                                                .padding(6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                // Dynamic Swatch Indicator representing filter tone
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            brush = Brush.radialGradient(
                                                                colors = when (item) {
                                                                    SelfieFilter.ORIGINAL -> listOf(Color(0xFFE2E3E5), Color(0xFF7D7D82))
                                                                    SelfieFilter.ROMANTIC_PINK -> listOf(Color(0xFFFFB3C1), Color(0xFFF95B7E))
                                                                    SelfieFilter.ELEGANT_GREY -> listOf(Color(0xFF7D7D82), Color(0xFF2C2C30))
                                                                    SelfieFilter.WARM_HONEY -> listOf(Color(0xFFFFD194), Color(0xFFFFA6B9))
                                                                    SelfieFilter.FRESH_SODA -> listOf(Color(0xFFA1C4FD), Color(0xFFC2E9FB))
                                                                    SelfieFilter.RETRO_FILM -> listOf(Color(0xFFF6D365), Color(0xFFFDA085))
                                                                }
                                                            )
                                                        )
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = item.displayName,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) PinkAccent else GreySlate
                                                )
                                                Text(
                                                    text = item.description,
                                                    fontSize = 8.sp,
                                                    color = GreySlate.copy(alpha = 0.5f),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> { // Soft Light Bento Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Brightness Slider & Bulb State Bento Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Brightness (2/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(2f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.6f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "柔光补光亮度",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GreySlate.copy(alpha = 0.7f)
                                            )
                                            Text(
                                                text = "${(fillLightBrightness * 100).toInt()}%",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PinkAccent
                                            )
                                        }
                                        Slider(
                                            value = fillLightBrightness,
                                            onValueChange = { viewModel.setFillLightBrightness(it) },
                                            valueRange = 0.2f..1.0f,
                                            colors = SliderDefaults.colors(
                                                thumbColor = PinkAccent,
                                                activeTrackColor = PinkPrimary,
                                                inactiveTrackColor = GreySlate.copy(alpha = 0.1f)
                                            ),
                                            enabled = fillLightMode != FillLightMode.OFF
                                        )
                                    }
                                }

                                // Glow state bulb (1/3 width)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (fillLightMode != FillLightMode.OFF) fillLightMode.color.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.6f))
                                        .border(
                                            width = 1.dp,
                                            color = if (fillLightMode != FillLightMode.OFF) fillLightMode.color else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(20.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.FlashOn,
                                            contentDescription = null,
                                            tint = if (fillLightMode != FillLightMode.OFF) fillLightMode.color else GreySlate.copy(alpha = 0.4f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (fillLightMode != FillLightMode.OFF) "已开启" else "已关闭",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (fillLightMode != FillLightMode.OFF) GreySlate else GreySlate.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }

                            // Mode Preset Grid (4 Options - 2x2)
                            val lightModes = FillLightMode.values()
                            val chunkedModes = lightModes.toList().chunked(2)
                            chunkedModes.forEach { rowModes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowModes.forEach { mode ->
                                        val isSelected = fillLightMode == mode
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(64.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (isSelected) Color(0xFFFFF0F2) else Color.White.copy(alpha = 0.6f))
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) PinkAccent else Color.White.copy(alpha = 0.25f),
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clickable { viewModel.setFillLightMode(mode) }
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                // Soft color bulb indicator
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .background(
                                                            if (mode == FillLightMode.OFF) Color.Gray else mode.color,
                                                            CircleShape
                                                        )
                                                        .border(0.5.dp, Color.White, CircleShape)
                                                )
                                                Column {
                                                    Text(
                                                        text = mode.displayName,
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) PinkAccent else GreySlate
                                                    )
                                                    Text(
                                                        text = when(mode) {
                                                            FillLightMode.OFF -> "无边缘补光"
                                                            FillLightMode.COOL_WHITE -> "冷色清爽白"
                                                            FillLightMode.WARM_CANDLE -> "暖色怀旧黄"
                                                            FillLightMode.ROSE_GLOW -> "甜美元气粉"
                                                        },
                                                        fontSize = 8.sp,
                                                        color = GreySlate.copy(alpha = 0.4f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ----------------- Shutter / Snapshot control Panel (HTML Bento Row Match) -----------------
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 36.dp, start = 30.dp, end = 30.dp)
        ) {
            // Left: Social Quick Share Pill (HTML Match)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x1F2C2C30)) // Slate/10% opacity grey
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .clickable { viewModel.setShowShareSheet(true) }
                        .testTag("quick_share_bubble"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Quick Share",
                        tint = Color(0xFF1DA1F2), // Accent brand blue matching HTML share icon
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Center: Premium Korean Shutter Button (HTML Double-Outlined Match)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(76.dp)
                    .clip(CircleShape)
                    .border(4.dp, Color(0x262C2C30), CircleShape) // 15% charcoal border
                    .clickable {
                        if (!isSaving) {
                            if (isSimulatorMode) {
                                viewModel.saveCapturedSelfie(context)
                            } else {
                                val imageCapture = activeImageCapture
                                if (imageCapture != null) {
                                    viewModel.setIsSaving(true)
                                    val tempFile = File(context.cacheDir, "temp_capture_${System.currentTimeMillis()}.jpg")
                                    val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
                                    val mainExecutor = ContextCompat.getMainExecutor(context)
                                    
                                    imageCapture.takePicture(
                                        outputOptions,
                                        mainExecutor,
                                        object : ImageCapture.OnImageSavedCallback {
                                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                                viewModel.saveCapturedSelfie(context, realPhotoFile = tempFile)
                                            }
                                            override fun onError(exception: ImageCaptureException) {
                                                viewModel.setIsSaving(false)
                                                Toast.makeText(
                                                    context,
                                                    "拍照失败: ${exception.message}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    )
                                } else {
                                    Toast.makeText(context, "相机未准备就绪", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                    .testTag("shutter_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .shadow(1.dp, CircleShape, clip = false),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            color = PinkAccent,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFFB3C1), Color(0xFFFF758F))
                                    )
                                )
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
            }

            // Right: Gallery View (Tilted rotate-3 as in HTML)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .graphicsLayer(rotationZ = 3f) // Rotate 3 degrees
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFDCDDE1))
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp))
                    .shadow(2.dp, RoundedCornerShape(12.dp))
                    .clickable { isGalleryOpen = true }
                    .testTag("gallery_icon_button"),
                contentAlignment = Alignment.Center
            ) {
                if (photosList.isNotEmpty()) {
                    val lastPhoto = photosList.first()
                    Image(
                        painter = rememberAsyncImagePainter(model = File(lastPhoto.filePath)),
                        contentDescription = "最后一张自拍照",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF7D7D82), Color(0xFF2C2C30))
                                )
                            )
                    )
                }
            }
        }

        // ----------------- Fullscreen Gallery Sheet Overlay -----------------
        AnimatedVisibility(
            visible = isGalleryOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xE62C2C30)) // Dim dark backdrop
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 54.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "我的自拍记录 (${photosList.size})",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { isGalleryOpen = false },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "关闭",
                                tint = Color.White
                            )
                        }
                    }

                    if (photosList.isEmpty()) {
                        // Empty state helper tip (Design Guideline mandate!)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = "没有照片",
                                tint = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "还没有自拍哦，快去拍一张美美的照片吧！",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        // Selfie Grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("gallery_grid")
                        ) {
                            items(photosList) { photo ->
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(0.75f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                        .clickable { viewModel.setReviewPhoto(photo) }
                                ) {
                                    Image(
                                        painter = rememberAsyncImagePainter(model = File(photo.filePath)),
                                        contentDescription = "自拍图片",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Info tag overlay
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(Color(0x99000000))
                                            .padding(vertical = 4.dp, horizontal = 6.dp)
                                    ) {
                                        Text(
                                            text = photo.filterName,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ----------------- Photo Review & Share Dialog (Frosted 3D glass) -----------------
        capturedPhoto?.let { photo ->
            Dialog(
                onDismissRequest = { viewModel.setReviewPhoto(null) },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xF01C1B1F)) // Elegant soft dark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 54.dp, bottom = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top controller row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "照片预览",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { viewModel.setReviewPhoto(null) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0x33FFFFFF))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "关闭",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Large photo preview
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.75f)
                                .padding(horizontal = 24.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(model = File(photo.filePath)),
                                contentDescription = "自拍全尺寸预览",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Action Buttons Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 30.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Delete Button
                            Button(
                                onClick = { viewModel.deleteSelfie(photo) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFF1F3)),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .border(1.dp, Color(0x33FFB3C1), RoundedCornerShape(20.dp))
                                    .testTag("delete_selfie_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "删除",
                                    tint = Color(0xFFFF758F)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "删除", color = Color(0xFFFF758F))
                            }

                            // Share Button (Triggers custom Korean share sheet)
                            Button(
                                onClick = { viewModel.setShowShareSheet(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = PinkAccent)
                                    .testTag("share_selfie_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "一键分享",
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "一键分享", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // ----------------- Glassmorphic Social Share Sheet Modal -----------------
        if (showShareSheet) {
            Dialog(
                onDismissRequest = { viewModel.setShowShareSheet(false) }
            ) {
                // Glassmorphism Card Style
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.92f),
                                    Color(0xFFFFF0F2).copy(alpha = 0.95f)
                                )
                            )
                        )
                        .border(1.5.dp, Color.White, RoundedCornerShape(32.dp))
                        .padding(24.dp)
                        .testTag("social_share_sheet"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "一键分享至社交平台",
                        color = GreySlate,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Somi Cam 精选适配高清晰大图分享",
                        color = PinkAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Sharing Options Grid
                    val sharePlatforms = listOf(
                        ShareOption("小红书", Color(0xFFFF2442), "RED"),
                        ShareOption("微信好友", Color(0xFF07C160), "WeChat"),
                        ShareOption("朋友圈", Color(0xFF10B981), "Moment"),
                        ShareOption("Instagram", Color(0xFFE1306C), "Insta"),
                        ShareOption("抖音", Color(0xFF1C1B1F), "TikTok")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        sharePlatforms.take(3).forEach { option ->
                            ShareIconPill(option = option) {
                                mockSharePhotoFlow(context, option.name) {
                                    viewModel.setShowShareSheet(false)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        sharePlatforms.drop(3).forEach { option ->
                            ShareIconPill(option = option) {
                                mockSharePhotoFlow(context, option.name) {
                                    viewModel.setShowShareSheet(false)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Cancel
                    Text(
                        text = "取消分享",
                        color = GreySlate.copy(alpha = 0.5f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable { viewModel.setShowShareSheet(false) }
                            .padding(10.dp)
                    )
                }
            }
        }
    }
}

// Subcomponent: Beauty Slider
@Composable
fun BeautySliderItem(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = PinkAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = GreySlate
                )
            }
            Text(
                text = "$value%",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PinkAccent
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = PinkAccent,
                activeTrackColor = PinkPrimary,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

data class ShareOption(val name: String, val brandColor: Color, val id: String)

@Composable
fun ShareIconPill(option: ShareOption, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(option.brandColor)
                .shadow(4.dp, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Elegant single initial typography representing standard logo
            Text(
                text = option.id.take(1),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = option.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = GreySlate
        )
    }
}

// Handle share with Native Intent + Toast alert
private fun mockSharePhotoFlow(context: Context, platformName: String, onFinished: () -> Unit) {
    Toast.makeText(context, "正在一键打包大图分享至 $platformName...", Toast.LENGTH_SHORT).show()
    
    // Launch Standard Native Share Sheet so it actually works on user devices!
    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "使用韩系 Somi Cam 自拍拍出的绝美照片！快来一起试试实时美颜滤镜吧！✨")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "分享自拍到...")
    try {
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
    
    onFinished()
}
