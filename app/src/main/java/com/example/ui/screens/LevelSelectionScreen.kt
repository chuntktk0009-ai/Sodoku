package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import com.example.progress.AgeGroup
import com.example.progress.LevelSpec
import com.example.progress.ProgressCatalog
import com.example.storage.UserProgressSnapshot
import com.example.sudoku.DifficultyTier
import com.example.ui.components.KawaiiTopBar
import com.example.ui.components.SoftPastelBackground
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.SkyElephantBlue
import com.example.ui.theme.StrawberryCoral

@Composable
fun LevelSelectionScreen(
    snapshot: UserProgressSnapshot,
    initialAgeGroup: AgeGroup = AgeGroup.BEGINNER,
    onSelectLevel: (LevelSpec) -> Unit,
    onGenerateEndless: (AgeGroup, DifficultyTier) -> Unit,
    onBack: () -> Unit
) {
    var selectedGroup by remember { mutableStateOf(initialAgeGroup) }
    val levelsInGroup = remember(selectedGroup) {
        ProgressCatalog.curatedLevels.filter { it.ageGroup == selectedGroup }
    }

    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .widthIn(max = 650.dp)
                .align(Alignment.TopCenter)
                .testTag("level_selection_screen")
        ) {
            KawaiiTopBar(title = "Chọn Cấp Độ", onBack = onBack)

            // Age group horizontal pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgeGroup.entries.forEach { group ->
                    val isSelected = group == selectedGroup
                    val accent = Color(group.badgeColorHex)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (isSelected) accent else Color.White,
                        border = BorderStroke(2.dp, accent),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { selectedGroup = group }
                            .testTag("age_group_tab_${group.code}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = group.ageRangeVi,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected && group != AgeGroup.BEGINNER) Color.White else CocoaInk
                            )
                            Text(
                                text = group.titleVi.substringAfter(": "),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected && group != AgeGroup.BEGINNER) Color.White.copy(alpha = 0.9f) else CocoaMuted
                            )
                        }
                    }
                }
            }

            val groupCompleted = levelsInGroup.count { (snapshot.recordsByLevel[it.id]?.stars ?: 0) > 0 }
            // Group description banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(selectedGroup.badgeColorHex).copy(alpha = 0.22f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedGroup.titleVi} (${selectedGroup.ageRangeVi})",
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$groupCompleted/${levelsInGroup.size} màn",
                            style = MaterialTheme.typography.labelLarge,
                            color = StrawberryCoral
                        )
                    }
                    Text(
                        text = selectedGroup.subtitleVi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CocoaMuted
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(levelsInGroup, key = { it.id }) { level ->
                    val unlocked = snapshot.isLevelUnlocked(level.id)
                    val record = snapshot.recordsByLevel[level.id]
                    LevelCard(
                        level = level,
                        stars = record?.stars ?: 0,
                        isUnlocked = unlocked,
                        onClick = { if (unlocked) onSelectLevel(level) }
                    )
                }

                // Procedural endless puzzle generator card
                item {
                    EndlessGeneratorCard(
                        ageGroup = selectedGroup,
                        onGenerate = { tier -> onGenerateEndless(selectedGroup, tier) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: LevelSpec,
    stars: Int,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val accent = Color(level.ageGroup.badgeColorHex)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isUnlocked) Color.White else Color(0xFFF6EFE6),
        border = BorderStroke(2.dp, if (isUnlocked) accent.copy(alpha = 0.55f) else Color(0xFFE0D3C5)),
        shadowElevation = if (isUnlocked) 3.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("level_card_${level.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isUnlocked) accent else Color(0xFFD8CBBF),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isUnlocked) {
                        Text(
                            text = "${level.levelNumberInGroup}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (level.ageGroup == AgeGroup.BEGINNER) CocoaInk else Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Chưa mở khóa",
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = level.titleVi,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isUnlocked) CocoaInk else CocoaMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PastelMintSurface
                    ) {
                        Text(
                            text = level.gridSpec.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = CocoaInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = level.difficultyTier.labelVi,
                        style = MaterialTheme.typography.labelMedium,
                        color = CocoaMuted
                    )
                }
            }

            if (isUnlocked) {
                Column(horizontalAlignment = Alignment.End) {
                    StarRatingRow(stars = stars, starSize = 18.dp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Chơi màn ${level.id}",
                        tint = StrawberryCoral,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EndlessGeneratorCard(
    ageGroup: AgeGroup,
    onGenerate: (DifficultyTier) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = PastelMintSurface,
        border = BorderStroke(2.dp, MintMeadow.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MintMeadow,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tạo Đề Tự Động Mới (${ageGroup.ageRangeVi})",
                    style = MaterialTheme.typography.titleLarge,
                    color = CocoaInk
                )
            }
            Text(
                text = "Máy tự sinh đề Sudoku mới hoàn toàn có lời giải chuẩn xác để bé luyện tập thêm!",
                style = MaterialTheme.typography.bodyMedium,
                color = CocoaMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DifficultyTier.entries.forEach { tier ->
                    val btnColor = when (tier) {
                        DifficultyTier.EASY -> MintMeadow
                        DifficultyTier.MEDIUM -> SkyElephantBlue
                        DifficultyTier.HARD -> StrawberryCoral
                    }
                    Button(
                        onClick = { onGenerate(tier) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("endless_btn_${tier.name}")
                    ) {
                        Text(
                            text = tier.labelVi,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
