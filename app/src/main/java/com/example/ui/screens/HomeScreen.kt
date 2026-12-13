package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.animals.CharacterMood
import com.example.animals.ChibiCatalog
import com.example.progress.ProgressCatalog
import com.example.storage.UserProgressSnapshot
import com.example.ui.components.ChibiAvatarWithMood
import com.example.ui.components.ModeToggleSwitch
import com.example.ui.components.SoftPastelBackground
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.LavenderBerry
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelBlueSurface
import com.example.ui.theme.PastelLavenderSurface
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.PastelRoseSurface
import com.example.ui.theme.PeachFox
import com.example.ui.theme.SkyElephantBlue
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickSoft
import com.example.ui.theme.SunnyChickYellow

@Composable
fun HomeScreen(
    snapshot: UserProgressSnapshot,
    onPlayNow: (continueSaved: Boolean, levelId: Int) -> Unit,
    onOpenLevels: () -> Unit,
    onOpenAnimals: () -> Unit,
    onOpenStickers: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenParentArea: () -> Unit,
    onToggleNumberMode: (Boolean) -> Unit
) {
    val companion = ChibiCatalog.byId(snapshot.settings.activeCompanionId)
        ?: ChibiCatalog.allCharacters.first()
    val hasSavedGame = snapshot.activeGame != null

    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .testTag("home_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header stats row + Parent lock
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBadgePill(
                        icon = Icons.Rounded.Star,
                        iconTint = SunnyChickYellow,
                        bg = SunnyChickSoft,
                        valueText = "${snapshot.totalStars} Sao"
                    )
                    StatBadgePill(
                        icon = Icons.Rounded.EmojiEvents,
                        iconTint = PeachFox,
                        bg = Color(0xFFFFEFE2),
                        valueText = "${snapshot.settings.totalPoints} Điểm"
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_parent_button")
                    ) {
                        IconButton(onClick = onOpenParentArea) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Khu vực phụ huynh",
                                tint = CocoaMuted
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_settings_button")
                    ) {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Cài đặt",
                                tint = CocoaInk
                            )
                        }
                    }
                }
            }

            // Hero World Banner Card with Mascot
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, Color(0xFFF3E2CE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_chibi_world_banner),
                            contentDescription = "Thế giới ChiBi Sudoku",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "ChiBi Sudoku",
                                style = MaterialTheme.typography.headlineMedium,
                                color = StrawberryCoral,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChibiAvatarWithMood(
                            characterId = companion.id,
                            mood = CharacterMood.HAPPY,
                            size = 66.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Xin chào bé yêu!",
                                style = MaterialTheme.typography.titleLarge,
                                color = CocoaInk
                            )
                            Text(
                                text = "${companion.nameVi} đang chờ bé cùng giải đố vui nè!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted
                            )
                        }
                    }
                }
            }

            // Mode Switcher right on Home
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chế độ chơi:",
                    style = MaterialTheme.typography.titleMedium,
                    color = CocoaInk
                )
                ModeToggleSwitch(
                    isNumberMode = snapshot.settings.isNumberMode,
                    onSelectMode = onToggleNumberMode
                )
            }

            // Continue Saved Game button (if in progress)
            if (hasSavedGame) {
                val saved = snapshot.activeGame!!
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SunnyChickSoft,
                    border = BorderStroke(2.dp, SunnyChickYellow),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onPlayNow(true, saved.levelId) }
                        .testTag("home_continue_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = CocoaInk,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chơi tiếp màn đang dở!",
                                style = MaterialTheme.typography.titleLarge,
                                color = CocoaInk
                            )
                            Text(
                                text = "${saved.levelTitle} (${saved.gridSize}×${saved.gridSize})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted
                            )
                        }
                    }
                }
            }

            // Primary Play Now Button
            Button(
                onClick = { onPlayNow(false, snapshot.nextSuggestedLevelId) },
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StrawberryCoral,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("home_play_now_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasSavedGame) "Chơi Màn Mới" else "Chơi Ngay!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            // 2x2 Tile Menu Grid: Levels, Animal Collection, Stickers, Progress/World Map
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeMenuCard(
                    title = "Chọn Cấp Độ",
                    subtitle = "${snapshot.completedLevelsCount}/${ProgressCatalog.curatedLevels.size} màn",
                    icon = Icons.Rounded.GridView,
                    accent = MintMeadow,
                    bgColor = PastelMintSurface,
                    testTag = "home_levels_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenLevels
                )
                HomeMenuCard(
                    title = "Thú Cưng",
                    subtitle = "${snapshot.unlockedCharacterIds.size}/9 bạn nhỏ",
                    icon = Icons.Rounded.Pets,
                    accent = StrawberryCoral,
                    bgColor = PastelRoseSurface,
                    testTag = "home_animals_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAnimals
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeMenuCard(
                    title = "Sticker",
                    subtitle = "${snapshot.unlockedStickerIds.size}/12 nhãn dán",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = LavenderBerry,
                    bgColor = PastelLavenderSurface,
                    testTag = "home_stickers_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenStickers
                )
                HomeMenuCard(
                    title = "Tiến Trình",
                    subtitle = "Bản đồ & Huy hiệu",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = SkyElephantBlue,
                    bgColor = PastelBlueSurface,
                    testTag = "home_progress_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenProgress
                )
            }
        }
    }
}

@Composable
private fun StatBadgePill(
    icon: ImageVector,
    iconTint: Color,
    bg: Color,
    valueText: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.5.dp, iconTint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CocoaInk
            )
        }
    }
}

@Composable
private fun HomeMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    bgColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = CocoaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CocoaMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
