package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.animals.CharacterMood
import com.example.game.VictorySummary
import com.example.ui.components.ChibiAvatarWithMood
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.SoftPastelBackground
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickSoft

@Composable
fun VictoryScreen(
    summary: VictorySummary,
    companionId: Int,
    effectsEnabled: Boolean,
    hasNextLevel: Boolean,
    onNextLevel: () -> Unit,
    onBackHome: () -> Unit
) {
    var appeared by remember { mutableStateOf(false) }
    val cardScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.8f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "victory_scale"
    )
    LaunchedEffect(Unit) { appeared = true }

    SoftPastelBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            ConfettiOverlay(visible = effectsEnabled)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp)
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center)
                    .testTag("victory_screen"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                    border = BorderStroke(2.dp, Color(0xFFF3E2CE)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(cardScale)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ChibiAvatarWithMood(
                            characterId = companionId,
                            mood = CharacterMood.VICTORY,
                            size = 112.dp
                        )

                        Text(
                            text = summary.praiseLine,
                            style = MaterialTheme.typography.headlineMedium,
                            color = StrawberryCoral,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = summary.levelSpec.titleVi,
                            style = MaterialTheme.typography.titleMedium,
                            color = CocoaMuted
                        )

                        StarRatingRow(stars = summary.starsEarned, starSize = 40.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RewardChip(
                                label = "Điểm thưởng",
                                value = "+${summary.pointsEarned}",
                                bg = SunnyChickSoft,
                                modifier = Modifier.weight(1f)
                            )
                            RewardChip(
                                label = "Thời gian",
                                value = "${summary.elapsedSeconds}s",
                                bg = PastelMintSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (hasNextLevel) {
                            Button(
                                onClick = onNextLevel,
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MintMeadow),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .testTag("victory_next_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Chơi Tiếp Màn Sau",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onBackHome,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(2.dp, StrawberryCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("victory_home_button")
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = StrawberryCoral)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Về Trang Chủ",
                                style = MaterialTheme.typography.titleMedium,
                                color = StrawberryCoral
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardChip(
    label: String,
    value: String,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = CocoaMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = CocoaInk
            )
        }
    }
}
