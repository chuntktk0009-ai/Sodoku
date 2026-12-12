package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animals.CharacterMood
import com.example.animals.ChibiCatalog
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamSkyBg
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.PastelRoseSurface
import com.example.ui.theme.SkyElephantBlue
import com.example.ui.theme.SoftPeachSurface
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickSoft
import com.example.ui.theme.SunnyChickYellow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SoftPastelBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CreamSkyBg,
                        SoftPeachSurface.copy(alpha = 0.6f),
                        PastelMintSurface.copy(alpha = 0.45f)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = SunnyChickSoft.copy(alpha = 0.45f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.1f, size.height * 0.08f)
            )
            drawCircle(
                color = PastelRoseSurface.copy(alpha = 0.5f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.92f, size.height * 0.22f)
            )
            drawCircle(
                color = Color(0xFFDFF3FF).copy(alpha = 0.45f),
                radius = size.width * 0.3f,
                center = Offset(size.width * 0.15f, size.height * 0.88f)
            )
        }
        content()
    }
}

@Composable
fun KawaiiTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    backTestTag: String = "back_button",
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, Color(0xFFEADBC8)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(backTestTag)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = CocoaInk
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = CocoaInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        }
    }
}

@Composable
fun ChibiAvatarWithMood(
    characterId: Int,
    mood: CharacterMood,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val character = remember(characterId) { ChibiCatalog.byId(characterId) ?: ChibiCatalog.allCharacters.first() }
    val infiniteTransition = rememberInfiniteTransition(label = "chibi_mood")

    val bounceY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = when (mood) {
            CharacterMood.VICTORY -> -10f
            CharacterMood.CHEERING -> -6f
            CharacterMood.SURPRISED -> -4f
            else -> -2f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == CharacterMood.VICTORY) 380 else 720,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    val tilt by animateFloatAsState(
        targetValue = when (mood) {
            CharacterMood.SAD_MILD -> -6f
            CharacterMood.SURPRISED -> 6f
            CharacterMood.VICTORY -> 4f
            else -> 0f
        },
        animationSpec = spring(),
        label = "tilt"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.92f)
                .clip(CircleShape)
                .background(Color(character.softBgHex))
                .border(2.dp, Color(character.accentColorHex).copy(alpha = 0.55f), CircleShape)
        )
        Image(
            painter = painterResource(id = character.drawableRes),
            contentDescription = "${character.nameVi} - ${mood.labelVi}",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.84f)
                .offset(y = bounceY.dp)
                .rotate(tilt)
        )

        // Expressive mood overlay badge
        when (mood) {
            CharacterMood.VICTORY -> {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Chiến thắng",
                    tint = SunnyChickYellow,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(size * 0.34f)
                )
            }
            CharacterMood.CHEERING -> {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Cổ vũ",
                    tint = StrawberryCoral,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(size * 0.28f)
                )
            }
            CharacterMood.SURPRISED -> {
                Surface(
                    shape = CircleShape,
                    color = SunnyChickYellow,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(size * 0.3f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = CocoaInk
                        )
                    }
                }
            }
            CharacterMood.SAD_MILD -> {
                Surface(
                    shape = CircleShape,
                    color = SkyElephantBlue,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(size * 0.26f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "~",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                }
            }
            CharacterMood.HAPPY -> {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Vui vẻ",
                    tint = SunnyChickYellow,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(size * 0.25f)
                )
            }
        }
    }
}

@Composable
fun ModeToggleSwitch(
    isNumberMode: Boolean,
    onSelectMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color(0xFFEADBC8)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModePillOption(
                selected = !isNumberMode,
                label = "Thú cưng",
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                selectedColor = StrawberryCoral,
                testTag = "mode_toggle_animal",
                onClick = { onSelectMode(false) }
            )
            ModePillOption(
                selected = isNumberMode,
                label = "Số 1 2 3",
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Dialpad,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                selectedColor = SkyElephantBlue,
                testTag = "mode_toggle_number",
                onClick = { onSelectMode(true) }
            )
        }
    }
}

@Composable
private fun ModePillOption(
    selected: Boolean,
    label: String,
    icon: @Composable () -> Unit,
    selectedColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.96f,
        animationSpec = spring(),
        label = "pill_scale"
    )
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) selectedColor else Color.Transparent,
        contentColor = if (selected) Color.White else CocoaInk,
        modifier = Modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else CocoaInk
            )
        }
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (i in 1..maxStars) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = if (i <= stars) "Sao đạt được" else "Chưa đạt sao",
                tint = if (i <= stars) SunnyChickYellow else Color(0xFFE5DACB),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

private data class ConfettiPiece(
    val xFrac: Float,
    val speed: Float,
    val phase: Float,
    val sizeDp: Float,
    val color: Color,
    val angleSpeed: Float
)

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible, modifier = modifier) {
        val pieces = remember {
            val palette = listOf(
                StrawberryCoral,
                SunnyChickYellow,
                MintMeadow,
                SkyElephantBlue,
                Color(0xFFA07BFF),
                Color(0xFFFF9654)
            )
            List(36) { idx ->
                val rnd = Random(idx + 17)
                ConfettiPiece(
                    xFrac = rnd.nextFloat(),
                    speed = 0.6f + rnd.nextFloat() * 0.8f,
                    phase = rnd.nextFloat(),
                    sizeDp = 7f + rnd.nextFloat() * 7f,
                    color = palette[idx % palette.size],
                    angleSpeed = 2f + rnd.nextFloat() * 4f
                )
            }
        }
        val inf = rememberInfiniteTransition(label = "confetti")
        val progress by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600),
                repeatMode = RepeatMode.Restart
            ),
            label = "confetti_t"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            pieces.forEach { p ->
                val t = (progress * p.speed + p.phase) % 1f
                val x = size.width * p.xFrac + sin(t * 6.28f * p.angleSpeed) * 28f
                val y = size.height * t
                drawCircle(
                    color = p.color.copy(alpha = 0.88f),
                    radius = p.sizeDp,
                    center = Offset(x, y)
                )
            }
        }
    }
}
