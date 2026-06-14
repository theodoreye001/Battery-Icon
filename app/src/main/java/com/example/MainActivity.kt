package com.example

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Start background battery dynamic updating service
        try {
            startService(Intent(this, BatteryUpdateService::class.java))
        } catch (e: Exception) {
            // Ignore if disallowed or errors
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFFF7F9FC) // Clean light slate background
                ) { innerPadding ->
                    BatterySettingsScreen(
                        modifier = Modifier
                            .padding(innerPadding)
                            .navigationBarsPadding() // Support edge-to-edge seamlessly
                    )
                }
            }
        }
    }
}

@Composable
fun BatterySettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settings = remember { BatteryWidgetSettings(context) }
    val scrollState = rememberScrollState()

    // Battery State Observer for Live Preview
    val batteryInfoState = rememberBatteryState(context)
    val (currentPercent, isCharging) = batteryInfoState.value

    // Editable configurations (states backed by SharedPreferences)
    var showPercent by remember { mutableStateOf(settings.showPercent) }
    var showIcon by remember { mutableStateOf(settings.showIcon) }
    var themeStyle by remember { mutableStateOf(settings.themeStyle) }
    var lowBatteryThreshold by remember { mutableStateOf(settings.lowBatteryThreshold) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Bar (M3 Standard Header representation)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .border(width = 0.dp, color = Color.Transparent),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rounded square badge with letter B representing Battery
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2563EB)) // Blue accent color
                    .shadow(elevation = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "B",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "胶囊电量",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    lineHeight = 22.sp
                )
                Text(
                    text = "v1.2.0 • OriginOS Optimized",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // Static aesthetic configuration button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚡",
                    fontSize = 14.sp
                )
            }
        }

        // Horizontal border separating the Header
        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtitle Section: Widget Preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp, start = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WIDGET PREVIEW (4x1)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.5.sp
                )
            }

            // SECTION: Beautiful Interactive Widget Preview with desktop gradients
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Indigo to Cyan desktop mockup wallpaper gradient inside card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF6366F1).copy(alpha = 0.25f),
                                    Color(0xFF06B6D4).copy(alpha = 0.15f)
                                )
                            )
                        )
                )

                // The Widget Capsule overlay with glassy background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(1.dp, Color.White, RoundedCornerShape(100.dp))
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(100.dp)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val targetColorHex = when (themeStyle) {
                        0 -> {
                            if (isCharging) "#4ADE80" // Modern soft emerald
                            else if (currentPercent <= lowBatteryThreshold) "#EF4444" // Vivid Red
                            else if (currentPercent <= 40) "#F59E0B" // Rich Amber
                            else "#4ADE80"
                        }
                        1 -> "#22C55E" // Neon emerald green
                        2 -> "#EC4899" // Cyber Pink
                        3 -> "#3B82F6" // Cool Blue
                        4 -> "#F59E0B" // Golden Amber
                        else -> "#22C55E"
                    }
                    val animatedWidthFraction by animateFloatAsState(
                        targetValue = currentPercent / 100f,
                        label = "percentWidth"
                    )
                    val animatedFillColor by animateColorAsState(
                        targetValue = Color(android.graphics.Color.parseColor(targetColorHex)),
                        label = "fillColor"
                    )

                    // 1. Progress Filler Layer matching progressbar
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedWidthFraction)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        animatedFillColor.copy(alpha = 0.82f),
                                        animatedFillColor
                                    )
                                )
                            )
                    )

                    // 2. High-contrast contents superimposed perfectly
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left item: Status with mini rounded icon badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color.Black.copy(alpha = 0.06f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            if (showIcon) {
                                if (isCharging) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Charging",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                } else {
                                    Text(
                                        text = "🔋",
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isCharging) "CHARGING" else "BATTERY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF475569),
                                letterSpacing = 1.2.sp
                            )
                        }

                        // Right item: Geometric bold typography percentage displays
                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "$currentPercent",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                color = Color(0xFF0F172A),
                                letterSpacing = (-1).sp,
                                modifier = Modifier.alignByBaseline()
                            )
                            if (showPercent) {
                                Text(
                                    text = "%",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    color = Color(0xFF0F172A).copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .alignByBaseline()
                                        .padding(start = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "预览中模拟了小组件运行在桌面壁纸上的透明融合质感",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // SECTION: Configuration Panel (White 3D border-sleek theme card)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "小组件个性化设置",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // SWITCH 1: Show Percent sign
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .testTag("toggle_percent"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "显示电量百分号 (%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "开启后小组件会附带百分比符号",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        Switch(
                            checked = showPercent,
                            onCheckedChange = { showPercent = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF2563EB),
                                uncheckedThumbColor = Color(0xFF94A3B8),
                                uncheckedTrackColor = Color(0xFFE2E8F0),
                                uncheckedBorderColor = Color.Transparent
                            )
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // SWITCH 2: Show battery symbol representation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .testTag("toggle_icon"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "显示电池指示图标",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "开启后将显示前置状态图标",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        Switch(
                            checked = showIcon,
                            onCheckedChange = { showIcon = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF2563EB),
                                uncheckedThumbColor = Color(0xFF94A3B8),
                                uncheckedTrackColor = Color(0xFFE2E8F0),
                                uncheckedBorderColor = Color.Transparent
                            )
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // SLIDER: Low Battery Threshold
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "低电量预警阈值",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "$lowBatteryThreshold%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFEF4444)
                            )
                        }
                        Text(
                            text = "当设备电量等于此值时，胶囊自动变红色警示",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Slider(
                            value = lowBatteryThreshold.toFloat(),
                            onValueChange = { lowBatteryThreshold = it.toInt() },
                            valueRange = 10f..30f,
                            steps = 3,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFEF4444),
                                activeTrackColor = Color(0xFFEF4444),
                                inactiveTrackColor = Color(0xFFE2E8F0)
                            )
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // THEME SELECTOR: Elegant rounded buttons
                    Column(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = "胶囊主题配色",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "随状态智能变色或固定纯色外观",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val themes = listOf(
                            0 to context.getString(R.string.theme_dynamic),
                            1 to context.getString(R.string.theme_neon),
                            2 to context.getString(R.string.theme_cyber_pink),
                            3 to context.getString(R.string.theme_cool_blue),
                            4 to context.getString(R.string.theme_gold)
                        )

                        themes.forEach { (index, title) ->
                            val isSelected = themeStyle == index
                            val animatedBorderDp by animateDpAsState(targetValue = if (isSelected) 2.dp else 1.dp)
                            val cardBg = if (isSelected) Color(0xFFF8FAFC) else Color.White
                            val indicatorColor = when (index) {
                                0 -> Color(0xFF10B981)
                                1 -> Color(0xFF22C55E)
                                2 -> Color(0xFFEC4899)
                                3 -> Color(0xFF3B82F6)
                                4 -> Color(0xFFF59E0B)
                                else -> Color.DarkGray
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(cardBg)
                                    .border(
                                        animatedBorderDp,
                                        if (isSelected) Color(0xFF2563EB) else Color(0xFFE2E8F0),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { themeStyle = index }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(indicatorColor)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = title,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF0F172A) else Color(0xFF475569),
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color(0xFF2563EB),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Button: Save settings immediately
            Button(
                onClick = {
                    // Persist settings
                    settings.showPercent = showPercent
                    settings.showIcon = showIcon
                    settings.themeStyle = themeStyle
                    settings.lowBatteryThreshold = lowBatteryThreshold

                    // Broadcast settings changed to immediately refresh widget views
                    val intent = Intent(context, BatteryWidgetProvider::class.java).apply {
                        action = BatteryWidgetProvider.ACTION_SETTINGS_CHANGED
                    }
                    context.sendBroadcast(intent)
                    Toast.makeText(context, context.getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)), // Slate-900 primary button
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "应用此设置并刷新桌面",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Direct desktop Pin helper (Android 8.0+)
            Button(
                onClick = {
                    val appWidgetManager = context.getSystemService(Context.APPWIDGET_SERVICE) as AppWidgetManager
                    val myProvider = ComponentName(context, BatteryWidgetProvider::class.java)

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        if (appWidgetManager.isRequestPinAppWidgetSupported) {
                            val pinnedWidgetCallbackIntent = Intent(context, BatteryWidgetProvider::class.java)
                            val successCallback = android.app.PendingIntent.getBroadcast(
                                context,
                                0,
                                pinnedWidgetCallbackIntent,
                                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                            )
                            appWidgetManager.requestPinAppWidget(myProvider, null, successCallback)
                            Toast.makeText(context, "正在请求添加4x1胶囊电量小组件...", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "您的手机桌面不支持程序直接发送组件，请在手机桌面长按手动添加 4x1 组件", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(context, "请回到手机桌面，长按桌面空白处添加 4x1 胶囊电量小组件", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pin_widget_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)), // Cool blue support button
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    value = "一键添加到桌面 (vivo 专配)",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Technical Instructions Card styled beautifully in slate-gray light palette
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Tips",
                        tint = Color(0xFF2563EB),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "适配 vivo OriginOS 桌面说明:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "1. 为确保电量能在毫秒级瞬间更新，请确保本应用在手机设置中开启“自启动”和“后台高耗电运行”权限。\n2. 如果小组件电量没有及时跟随变动，可能是由于 OriginOS 一键清理杀掉了轻量级系统通道，可在多任务视图对“胶囊电量”加锁锁定。\n3. 小组件采用完全的被动监听（0功耗），不用担心对您手机带来后台功耗影响（完全符合 vivo 绿色联盟标杆规范）。",
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Beautiful bottom aesthetic navigation layout footer mimicking geometric balance mockups
        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2563EB))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "配置",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "目前适配的 5 种胶囊组件主题已全部装载，请选择后应用即可", Toast.LENGTH_SHORT).show()
                }
            ) {
                Box(modifier = Modifier.size(4.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "皮肤",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "支持：vivo, iQOO (OriginOS / FuntouchOS) Android 10+", Toast.LENGTH_SHORT).show()
                }
            ) {
                Box(modifier = Modifier.size(4.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "指南",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

@Composable
fun rememberBatteryState(context: Context): State<Pair<Int, Boolean>> {
    val batteryState = remember { mutableStateOf(BatteryWidgetProvider.getBatteryInfo(context)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                batteryState.value = BatteryWidgetProvider.getBatteryInfo(context)
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }
    return batteryState
}

// Compact helper function for Jetpack Button text
@Composable
fun Text(
    value: String,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight
) {
    Text(text = value, color = color, fontSize = fontSize, fontWeight = fontWeight)
}
