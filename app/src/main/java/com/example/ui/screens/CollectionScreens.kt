package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.animals.CharacterMood
import com.example.animals.ChibiCatalog
import com.example.animals.ChibiCharacter
import com.example.progress.ProgressCatalog
import com.example.storage.UserProgressSnapshot
import com.example.ui.components.ChibiAvatarWithMood
import com.example.ui.components.KawaiiTopBar
import com.example.ui.components.SoftPastelBackground
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickYellow

@Composable
fun AnimalCollectionScreen(
    snapshot: UserProgressSnapshot,
    onSelectCompanion: (Int) -> Unit,
    onBack: () -> Unit
) {
    val unlockedIds = snapshot.unlockedCharacterIds
    var previewCharacter by remember {
        mutableStateOf(
            ChibiCatalog.byId(snapshot.settings.activeCompanionId) ?: ChibiCatalog.allCharacters.first()
        )
    }
    var previewMood by remember { mutableStateOf(CharacterMood.HAPPY) }

    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .widthIn(max = 650.dp)
                .align(Alignment.TopCenter)
                .testTag("animal_collection_screen")
        ) {
            KawaiiTopBar(title = "Bộ Sưu Tập Thú Cưng", onBack = onBack)

            // Featured character spotlight with 5 expressions preview
            val isPreviewUnlocked = previewCharacter.id in unlockedIds
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                border = BorderStroke(2.dp, Color(previewCharacter.accentColorHex).copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChibiAvatarWithMood(
                            characterId = previewCharacter.id,
                            mood = previewMood,
                            size = 84.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewCharacter.titleVi,
                                style = MaterialTheme.typography.titleLarge,
                                color = CocoaInk
                            )
                            Text(
                                text = previewCharacter.bioVi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (isPreviewUnlocked) {
                                val isActive = snapshot.settings.activeCompanionId == previewCharacter.id
                                Button(
                                    onClick = { onSelectCompanion(previewCharacter.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isActive) MintMeadow else StrawberryCoral
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("set_companion_button")
                                ) {
                                    Text(
                                        text = if (isActive) "Đang đồng hành" else "Chọn đồng hành",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Text(
                                    text = "Cần ${previewCharacter.unlockStarsRequired} sao để mở khóa",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StrawberryCoral
                                )
                            }
                        }
                    }

                    // 5 Expression switcher pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CharacterMood.entries.forEach { mood ->
                            val selected = mood == previewMood
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) Color(previewCharacter.accentColorHex) else Color(previewCharacter.softBgHex),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { previewMood = mood }
                            ) {
                                Text(
                                    text = mood.labelVi,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else CocoaInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(ChibiCatalog.allCharacters, key = { it.id }) { ch ->
                    val unlocked = ch.id in unlockedIds
                    val isActive = snapshot.settings.activeCompanionId == ch.id
                    CharacterGridCard(
                        character = ch,
                        unlocked = unlocked,
                        isActive = isActive,
                        isSelectedPreview = previewCharacter.id == ch.id,
                        onClick = { previewCharacter = ch }
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterGridCard(
    character: ChibiCharacter,
    unlocked: Boolean,
    isActive: Boolean,
    isSelectedPreview: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) Color(character.softBgHex) else Color(0xFFF3EDE4),
        border = BorderStroke(
            width = if (isSelectedPreview) 2.5.dp else 1.5.dp,
            color = if (isSelectedPreview) Color(character.accentColorHex) else Color(0xFFE6D9C9)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("animal_card_${character.id}")
    ) {
        Box(modifier = Modifier.padding(10.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Image(
                    painter = painterResource(id = character.drawableRes),
                    contentDescription = character.nameVi,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(64.dp)
                        .alpha(if (unlocked) 1f else 0.35f)
                )
                Text(
                    text = character.nameVi,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) CocoaInk else CocoaMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!unlocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Chưa mở",
                            tint = CocoaMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${character.unlockStarsRequired}⭐",
                            style = MaterialTheme.typography.labelMedium,
                            color = CocoaMuted
                        )
                    }
                }
            }
            if (isActive) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Đang chọn",
                    tint = MintMeadow,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                )
            }
        }
    }
}

@Composable
fun StickerCollectionScreen(
    snapshot: UserProgressSnapshot,
    onBack: () -> Unit
) {
    val unlocked = snapshot.unlockedStickerIds

    SoftPastelBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .widthIn(max = 650.dp)
                .align(Alignment.TopCenter)
                .testTag("sticker_collection_screen")
        ) {
            KawaiiTopBar(
                title = "Bộ Sưu Tập Sticker",
                onBack = onBack,
                trailingContent = {
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                        Text(
                            text = "${unlocked.size}/${ProgressCatalog.stickers.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = StrawberryCoral,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(ProgressCatalog.stickers, key = { it.id }) { sticker ->
                    val isUnlocked = sticker.id in unlocked
                    val mascot = ChibiCatalog.byId(sticker.mascotId) ?: ChibiCatalog.allCharacters.first()
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (isUnlocked) Color.White else Color(0xFFF3EDE4),
                        border = BorderStroke(
                            2.dp,
                            if (isUnlocked) Color(sticker.badgeColorHex) else Color(0xFFE0D4C4)
                        ),
                        shadowElevation = if (isUnlocked) 3.dp else 0.dp,
                        modifier = Modifier.testTag("sticker_card_${sticker.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(sticker.badgeColorHex).copy(alpha = if (isUnlocked) 0.35f else 0.15f),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(id = mascot.drawableRes),
                                        contentDescription = sticker.titleVi,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .alpha(if (isUnlocked) 1f else 0.25f)
                                    )
                                    if (!isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Chưa mở khóa",
                                            tint = CocoaMuted,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = SunnyChickYellow,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(20.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = sticker.titleVi,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isUnlocked) CocoaInk else CocoaMuted,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = sticker.unlockConditionVi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CocoaMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
