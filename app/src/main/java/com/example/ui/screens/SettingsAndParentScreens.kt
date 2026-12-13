package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.progress.ProgressCatalog
import com.example.progress.SupportMode
import com.example.storage.UserProgressSnapshot
import com.example.ui.components.KawaiiTopBar
import com.example.ui.components.ModeToggleSwitch
import com.example.ui.components.SoftPastelBackground
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.PastelRoseSurface
import com.example.ui.theme.SkyElephantBlue
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickSoft
import kotlin.random.Random

@Composable
fun SettingsScreen(
    snapshot: UserProgressSnapshot,
    onSetSound: (Boolean) -> Unit,
    onSetEffects: (Boolean) -> Unit,
    onSetNumberMode: (Boolean) -> Unit,
    onSetSupportMode: (SupportMode) -> Unit,
    onOpenParentArea: () -> Unit,
    onBack: () -> Unit
) {
    val settings = snapshot.settings

    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .testTag("settings_screen")
        ) {
            KawaiiTopBar(title = "Cài Đặt", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SettingsToggleCard(
                    title = "Âm thanh trò chơi",
                    subtitle = "Tiếng nhạc nhẹ nhàng khi chạm ô và chiến thắng",
                    icon = Icons.Rounded.VolumeUp,
                    checked = settings.soundEnabled,
                    testTag = "settings_sound_switch",
                    onCheckedChange = onSetSound
                )

                SettingsToggleCard(
                    title = "Hiệu ứng ngôi sao & pháo giấy",
                    subtitle = "Tắt đi nếu bé thích giao diện thật yên tĩnh",
                    icon = Icons.Rounded.AutoAwesome,
                    checked = settings.effectsEnabled,
                    testTag = "settings_effects_switch",
                    onCheckedChange = onSetEffects
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Chế độ hiển thị mặc định",
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk
                        )
                        ModeToggleSwitch(
                            isNumberMode = settings.isNumberMode,
                            onSelectMode = onSetNumberMode
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Chế độ hỗ trợ cho bé",
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk
                        )
                        SupportMode.entries.forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSetSupportMode(mode) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.supportMode == mode,
                                    onClick = { onSetSupportMode(mode) }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = mode.titleVi,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CocoaInk
                                    )
                                    Text(
                                        text = mode.descVi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CocoaMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onOpenParentArea,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyElephantBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("settings_parent_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Khu Vực Dành Cho Phụ Huynh",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = StrawberryCoral)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
fun ParentAreaScreen(
    snapshot: UserProgressSnapshot,
    onSetSupportMode: (SupportMode) -> Unit,
    onUnlockAllLevels: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val a = remember { Random.nextInt(12, 24) }
    val b = remember { Random.nextInt(5, 15) }
    var gateInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }
    var unlockedGate by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .testTag("parent_area_screen")
        ) {
            KawaiiTopBar(title = "Khu Vực Phụ Huynh", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!unlockedGate) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, SkyElephantBlue.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = SkyElephantBlue)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cổng Xác Nhận Phụ Huynh",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk
                                )
                            }
                            Text(
                                text = "Vui lòng trả lời phép tính nhỏ để vào cài đặt nâng cao:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted
                            )
                            Text(
                                text = "$a + $b = ?",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = StrawberryCoral
                            )
                            OutlinedTextField(
                                value = gateInput,
                                onValueChange = {
                                    gateInput = it.filter { ch -> ch.isDigit() }
                                    gateError = false
                                },
                                label = { Text("Nhập kết quả") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = gateError,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_gate_input")
                            )
                            if (gateError) {
                                Text(
                                    text = "Kết quả chưa đúng, phụ huynh vui lòng thử lại!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StrawberryCoral
                                )
                            }
                            Button(
                                onClick = {
                                    if (gateInput.toIntOrNull() == a + b) {
                                        unlockedGate = true
                                    } else {
                                        gateError = true
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MintMeadow),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("parent_gate_submit")
                            ) {
                                Text("Mở Cổng Phụ Huynh", color = Color.White)
                            }
                        }
                    }
                } else {
                    // Safety & Offline Guarantee Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PastelMintSurface,
                        border = BorderStroke(1.5.dp, MintMeadow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = MintMeadow)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Cam kết An Toàn Cho Trẻ Em",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk
                                )
                                Text(
                                    text = "• Hoàn toàn Offline (không Internet).\n• Không quảng cáo, không mua hàng trong ứng dụng.\n• Không thu thập dữ liệu cá nhân hay yêu cầu đăng nhập.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CocoaInk
                                )
                            }
                        }
                    }

                    // Educational Summary
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SunnyChickSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Thống Kê Học Tập Của Bé",
                                style = MaterialTheme.typography.titleLarge,
                                color = CocoaInk
                            )
                            Text(
                                text = "Đã hoàn thành ${snapshot.completedLevelsCount}/${ProgressCatalog.curatedLevels.size} màn • Tổng ${snapshot.totalStars} sao • ${snapshot.settings.totalPoints} điểm thưởng • ${snapshot.unlockedCharacterIds.size}/9 thú cưng.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaInk
                            )
                        }
                    }

                    // Support mode override
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Mức độ gợi ý & kiểm tra lỗi",
                                style = MaterialTheme.typography.titleLarge,
                                color = CocoaInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            SupportMode.entries.forEach { mode ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSetSupportMode(mode) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = snapshot.settings.supportMode == mode,
                                        onClick = { onSetSupportMode(mode) }
                                    )
                                    Text(text = mode.titleVi, color = CocoaInk)
                                }
                            }
                        }
                    }

                    if (statusMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PastelRoseSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage!!,
                                style = MaterialTheme.typography.titleMedium,
                                color = CocoaInk,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onUnlockAllLevels()
                            statusMessage = "Đã mở khóa toàn bộ ${ProgressCatalog.curatedLevels.size} màn chơi để bé trải nghiệm!"
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyElephantBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("parent_unlock_all_button")
                    ) {
                        Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mở Khóa Tất Cả ${ProgressCatalog.curatedLevels.size} Màn", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, StrawberryCoral),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("parent_reset_button")
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = StrawberryCoral)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Đặt Lại Toàn Bộ Tiến Trình", color = StrawberryCoral)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Xác nhận đặt lại?") },
            text = { Text("Tất cả sao, điểm thưởng và màn chơi đã lưu của bé sẽ được đưa về ban đầu.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                        statusMessage = "Đã đặt lại tiến trình về ban đầu!"
                    }
                ) {
                    Text("Đặt lại", color = StrawberryCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}
