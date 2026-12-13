package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.animals.ChibiCatalog
import com.example.progress.AgeGroup
import com.example.progress.ProgressCatalog
import com.example.storage.UserProgressSnapshot
import com.example.ui.components.KawaiiTopBar
import com.example.ui.components.SoftPastelBackground
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.SkyElephantBlue
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickSoft
import com.example.ui.theme.SunnyChickYellow

@Composable
fun ProgressScreen(
    snapshot: UserProgressSnapshot,
    onExploreZone: (AgeGroup) -> Unit,
    onBack: () -> Unit
) {
    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .widthIn(max = 650.dp)
                .align(Alignment.TopCenter)
                .testTag("progress_screen")
        ) {
            KawaiiTopBar(title = "Bản Đồ & Tiến Trình", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Summary Hero Card
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        border = BorderStroke(2.dp, Color(0xFFF3E2CE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_chibi_world_banner),
                                contentDescription = "Bản đồ thế giới ChiBi",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProgressStatItem("Tổng Sao", "${snapshot.totalStars} ⭐", SunnyChickSoft)
                                ProgressStatItem("Điểm Thưởng", "${snapshot.settings.totalPoints}", Color(0xFFFFEFE2))
                                ProgressStatItem("Màn Đã Thắng", "${snapshot.completedLevelsCount}/${ProgressCatalog.curatedLevels.size}", PastelMintSurface)
                            }
                        }
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = SkyElephantBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bản Đồ Thế Giới ChiBi",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CocoaInk
                        )
                    }
                }

                items(ProgressCatalog.worldZones, key = { it.id }) { zone ->
                    val unlocked = snapshot.totalStars >= zone.requiredStars
                    val mascot = ChibiCatalog.byId(zone.mascotId) ?: ChibiCatalog.allCharacters.first()
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (unlocked) Color(zone.colorHex) else Color(0xFFF2ECE4),
                        border = BorderStroke(
                            2.dp,
                            if (unlocked) Color(mascot.accentColorHex).copy(alpha = 0.5f) else Color(0xFFDDD1C2)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(enabled = unlocked) { onExploreZone(zone.ageGroup) }
                            .testTag("world_zone_${zone.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = mascot.drawableRes),
                                contentDescription = zone.nameVi,
                                modifier = Modifier.size(60.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = zone.nameVi,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk
                                )
                                Text(
                                    text = zone.descriptionVi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CocoaMuted
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                if (unlocked) {
                                    Text(
                                        text = "Đã mở khóa • Chạm để khám phá!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MintMeadow
                                    )
                                } else {
                                    Text(
                                        text = "Cần ${zone.requiredStars} sao để mở khóa",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StrawberryCoral
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) MintMeadow else CocoaMuted
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunnyChickYellow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Huy Hiệu Thành Tích",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CocoaInk
                        )
                    }
                }

                items(ProgressCatalog.badges, key = { it.id }) { badge ->
                    val current = snapshot.badgeProgress(badge.id).coerceAtMost(badge.targetValue)
                    val achieved = current >= badge.targetValue
                    val accent = Color(badge.colorHex)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.5.dp, if (achieved) accent else Color(0xFFEADBC8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (achieved) accent else Color(0xFFEDE4D8),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = badge.titleVi,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CocoaInk
                                    )
                                    Text(
                                        text = "$current/${badge.targetValue}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (achieved) MintMeadow else CocoaMuted
                                    )
                                }
                                Text(
                                    text = badge.descriptionVi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CocoaMuted
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { current.toFloat() / badge.targetValue.toFloat() },
                                    color = accent,
                                    trackColor = Color(0xFFF3ECE2),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStatItem(
    label: String,
    value: String,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = CocoaInk
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = CocoaMuted
            )
        }
    }
}
