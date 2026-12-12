package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.animals.ChibiCatalog
import com.example.game.GameUiState
import com.example.game.VictorySummary
import com.example.sudoku.GridSpec
import com.example.ui.components.ChibiAvatarWithMood
import com.example.ui.components.ModeToggleSwitch
import com.example.ui.components.SoftPastelBackground
import com.example.ui.theme.BoldBoxBorder
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.EmptyCellBg
import com.example.ui.theme.FixedCellBg
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GentleErrorBg
import com.example.ui.theme.GentleErrorBorder
import com.example.ui.theme.HintGlowBg
import com.example.ui.theme.MintMeadow
import com.example.ui.theme.PastelMintSurface
import com.example.ui.theme.RelatedCellBg
import com.example.ui.theme.SameValueCellBg
import com.example.ui.theme.SelectedCellBg
import com.example.ui.theme.SkyElephantBlue
import com.example.ui.theme.SoftGridBorder
import com.example.ui.theme.StrawberryCoral
import com.example.ui.theme.SunnyChickYellow

@Composable
fun GameScreen(
    uiState: GameUiState,
    onSelectCell: (Int) -> Unit,
    onSelectSymbol: (Int) -> Unit,
    onUndo: () -> Unit,
    onErase: () -> Unit,
    onHint: () -> Unit,
    onCheck: () -> Unit,
    onToggleMode: (Boolean) -> Unit,
    onBack: () -> Unit,
    onVictory: (VictorySummary) -> Unit
) {
    LaunchedEffect(uiState.victorySummary) {
        val summary = uiState.victorySummary
        if (summary != null) {
            onVictory(summary)
        }
    }

    SoftPastelBackground {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = StrawberryCoral)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "ChiBi đang xếp bảng câu đố cho bé...",
                        style = MaterialTheme.typography.titleMedium,
                        color = CocoaInk
                    )
                }
            }
            return@SoftPastelBackground
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .testTag("game_screen"),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // 1. Compact Header Row: Back + Level info + Timer + Progress
            GameHeaderBar(uiState = uiState, onBack = onBack)

            // 2. ChiBi Companion Guidance Bubble
            CompanionBubbleCard(uiState = uiState)

            // 3. Center Adaptive Sudoku Grid
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                SudokuGridBoard(
                    uiState = uiState,
                    onSelectCell = onSelectCell
                )
            }

            // 4. Instant Mode Toggle [ Animal ] [ Number 123 ]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                ModeToggleSwitch(
                    isNumberMode = uiState.isNumberMode,
                    onSelectMode = onToggleMode
                )
            }

            val editableSelected = uiState.selectedCellIndex?.let { idx ->
                idx in uiState.fixedMask.indices && !uiState.fixedMask[idx]
            } == true

            InputTargetBanner(
                gridSize = uiState.levelSpec.gridSpec.size,
                selectedIndex = uiState.selectedCellIndex,
                isEditableSelected = editableSelected
            )

            // 5. Symbol / Number Touch Palette (no system keyboard)
            SymbolTouchPalette(
                gridSize = uiState.levelSpec.gridSpec.size,
                isNumberMode = uiState.isNumberMode,
                isInputReady = editableSelected,
                board = uiState.board,
                onSelectSymbol = onSelectSymbol
            )

            val selectedIdx = uiState.selectedCellIndex
            val canEraseSelected = editableSelected &&
                selectedIdx != null &&
                uiState.board.getOrElse(selectedIdx) { 0 } != 0

            // 6. Action Row: Undo, Erase, Hint, Check
            GameActionRow(
                canUndo = uiState.canUndo,
                canErase = canEraseSelected,
                hintsRemaining = (uiState.maxHints - uiState.hintsUsed).coerceAtLeast(0),
                unlimitedHints = uiState.maxHints >= 50,
                onUndo = onUndo,
                onErase = onErase,
                onHint = onHint,
                onCheck = onCheck
            )
        }
    }
}

@Composable
private fun GameHeaderBar(
    uiState: GameUiState,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
                border = BorderStroke(1.5.dp, SoftGridBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("game_back_button")
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = CocoaInk
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = uiState.levelSpec.titleVi,
                    style = MaterialTheme.typography.titleLarge,
                    color = CocoaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${uiState.levelSpec.ageGroup.titleVi} • ${uiState.levelSpec.gridSpec.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CocoaMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, SoftGridBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = SkyElephantBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = formatElapsedTime(uiState.elapsedSeconds),
                        style = MaterialTheme.typography.labelLarge,
                        color = CocoaInk
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinearProgressIndicator(
                progress = { uiState.progressFraction.coerceIn(0f, 1f) },
                color = MintMeadow,
                trackColor = Color.White,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Text(
                text = "${uiState.filledCount}/${uiState.totalCells}",
                style = MaterialTheme.typography.labelMedium,
                color = CocoaMuted
            )
        }
    }
}

@Composable
private fun CompanionBubbleCard(uiState: GameUiState) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.95f),
        border = BorderStroke(1.5.dp, SunnyChickYellow.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChibiAvatarWithMood(
                characterId = uiState.companionId,
                mood = uiState.companionMood,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = uiState.companionMessage,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = CocoaInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .testTag("companion_message")
            )
        }
    }
}

@Composable
private fun SudokuGridBoard(
    uiState: GameUiState,
    onSelectCell: (Int) -> Unit
) {
    val spec = uiState.levelSpec.gridSpec
    val n = spec.size
    val selectedIdx = uiState.selectedCellIndex
    val selectedRow = selectedIdx?.let { it / n }
    val selectedCol = selectedIdx?.let { it % n }
    val selectedVal = selectedIdx?.let { uiState.board.getOrNull(it) ?: 0 } ?: 0

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val boardSide = min(maxWidth, maxHeight).coerceAtMost(420.dp)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 6.dp,
            border = BorderStroke(3.dp, BoldBoxBorder),
            modifier = Modifier
                .size(boardSide)
                .testTag("sudoku_board")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0 until n) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (c in 0 until n) {
                            val idx = r * n + c
                            val value = uiState.board.getOrElse(idx) { 0 }
                            val isFixed = uiState.fixedMask.getOrElse(idx) { false }
                            val isSelected = idx == selectedIdx
                            val isHinted = idx == uiState.hintedCellIndex
                            val isConflict = idx in uiState.conflictIndices
                            val isSameValue = selectedVal != 0 && value == selectedVal && !isSelected
                            val isRelated = isRelatedCell(spec, r, c, selectedRow, selectedCol)

                            val targetBg = when {
                                isConflict -> GentleErrorBg
                                isSelected -> SelectedCellBg
                                isHinted -> HintGlowBg
                                isSameValue -> SameValueCellBg
                                isFixed -> FixedCellBg
                                isRelated -> RelatedCellBg
                                else -> EmptyCellBg
                            }
                            val cellBg by animateColorAsState(targetValue = targetBg, label = "cell_bg")

                            val rightThick = spec.hasRegionRule && (c + 1) % spec.boxCols == 0 && c < n - 1
                            val bottomThick = spec.hasRegionRule && (r + 1) % spec.boxRows == 0 && r < n - 1

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(cellBg)
                                    .drawBehind {
                                        val w = size.width
                                        val h = size.height
                                        // Right border
                                        if (c < n - 1) {
                                            drawLine(
                                                color = if (rightThick) BoldBoxBorder else SoftGridBorder,
                                                start = Offset(w, 0f),
                                                end = Offset(w, h),
                                                strokeWidth = if (rightThick) 5f else 2f
                                            )
                                        }
                                        // Bottom border
                                        if (r < n - 1) {
                                            drawLine(
                                                color = if (bottomThick) BoldBoxBorder else SoftGridBorder,
                                                start = Offset(0f, h),
                                                end = Offset(w, h),
                                                strokeWidth = if (bottomThick) 5f else 2f
                                            )
                                        }
                                    }
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.5.dp, StrawberryCoral)
                                        } else if (isConflict) {
                                            Modifier.border(2.dp, GentleErrorBorder)
                                        } else Modifier
                                    )
                                    .clickable { onSelectCell(idx) }
                                    .testTag("sudoku_cell_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (value != 0) {
                                    if (uiState.isNumberMode) {
                                        val fontSizeSp = when (n) {
                                            2, 3 -> 30.sp
                                            4 -> 24.sp
                                            6 -> 20.sp
                                            else -> 17.sp
                                        }
                                        Text(
                                            text = value.toString(),
                                            fontFamily = FredokaFontFamily,
                                            fontWeight = if (isFixed) FontWeight.Bold else FontWeight.SemiBold,
                                            fontSize = fontSizeSp,
                                            color = when {
                                                isConflict -> GentleErrorBorder
                                                isFixed -> CocoaInk
                                                else -> SkyElephantBlue
                                            },
                                            textAlign = TextAlign.Center
                                        )
                                    } else {
                                        val character = ChibiCatalog.byId(value)
                                        if (character != null) {
                                            Image(
                                                painter = painterResource(id = character.drawableRes),
                                                contentDescription = character.nameVi,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(if (n >= 9) 2.dp else 4.dp)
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

private fun isRelatedCell(
    spec: GridSpec,
    r: Int,
    c: Int,
    selR: Int?,
    selC: Int?
): Boolean {
    if (selR == null || selC == null) return false
    if (r == selR || c == selC) return true
    if (!spec.hasRegionRule) return false
    return (r / spec.boxRows == selR / spec.boxRows) && (c / spec.boxCols == selC / spec.boxCols)
}

@Composable
private fun InputTargetBanner(
    gridSize: Int,
    selectedIndex: Int?,
    isEditableSelected: Boolean
) {
    val label = if (selectedIndex != null && isEditableSelected) {
        val row = selectedIndex / gridSize + 1
        val col = selectedIndex % gridSize + 1
        "Đang chọn ô: Hàng $row, Cột $col — Chạm đáp án bên dưới"
    } else {
        "Bước 1: Chạm một ô trống trên bảng để chọn vị trí"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isEditableSelected) SelectedCellBg else Color.White.copy(alpha = 0.85f),
        border = BorderStroke(
            1.5.dp,
            if (isEditableSelected) StrawberryCoral else SoftGridBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_target_banner")
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = CocoaInk,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SymbolTouchPalette(
    gridSize: Int,
    isNumberMode: Boolean,
    isInputReady: Boolean,
    board: List<Int>,
    onSelectSymbol: (Int) -> Unit
) {
    val values = (1..gridSize).toList()
    val rows = if (gridSize <= 6) listOf(values) else listOf(values.take(5), values.drop(5))

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        rows.forEach { rowValues ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                rowValues.forEach { value ->
                    val countPlaced = board.count { it == value }
                    val isCompletedSymbol = countPlaced >= gridSize
                    val character = ChibiCatalog.byId(value)
                    val accent = if (character != null) Color(character.accentColorHex) else SkyElephantBlue
                    val scale by animateFloatAsState(
                        targetValue = if (isInputReady && !isCompletedSymbol) 1f else 0.96f,
                        animationSpec = spring(),
                        label = "palette_scale"
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            !isInputReady -> Color(0xFFF6F1EA)
                            isCompletedSymbol -> Color(0xFFF1EDE7)
                            else -> Color.White
                        },
                        border = BorderStroke(
                            width = if (isInputReady && !isCompletedSymbol) 2.dp else 1.5.dp,
                            color = if (isInputReady && !isCompletedSymbol) accent.copy(alpha = 0.7f) else SoftGridBorder
                        ),
                        shadowElevation = if (isInputReady) 3.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f, fill = gridSize <= 6)
                            .widthIn(min = 48.dp, max = 66.dp)
                            .height(48.dp)
                            .scale(scale)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectSymbol(value) }
                            .testTag("palette_symbol_$value")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isNumberMode) {
                                Text(
                                    text = value.toString(),
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = if (isInputReady && !isCompletedSymbol) CocoaInk else CocoaMuted
                                )
                            } else if (character != null) {
                                Image(
                                    painter = painterResource(id = character.drawableRes),
                                    contentDescription = character.nameVi,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .padding(2.dp),
                                    alpha = when {
                                        !isInputReady -> 0.65f
                                        isCompletedSymbol -> 0.5f
                                        else -> 1f
                                    }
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
private fun GameActionRow(
    canUndo: Boolean,
    canErase: Boolean,
    hintsRemaining: Int,
    unlimitedHints: Boolean,
    onUndo: () -> Unit,
    onErase: () -> Unit,
    onHint: () -> Unit,
    onCheck: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionPillButton(
            label = "Hoàn tác",
            icon = Icons.AutoMirrored.Rounded.Undo,
            tint = CocoaInk,
            enabled = canUndo,
            testTag = "undo_button",
            modifier = Modifier.weight(1f),
            onClick = onUndo
        )
        ActionPillButton(
            label = "Xóa ô",
            icon = Icons.AutoMirrored.Rounded.Backspace,
            tint = StrawberryCoral,
            enabled = canErase,
            testTag = "erase_button",
            modifier = Modifier.weight(1f),
            onClick = onErase
        )
        ActionPillButton(
            label = if (unlimitedHints) "Gợi ý" else "Gợi ý ($hintsRemaining)",
            icon = Icons.Rounded.Lightbulb,
            tint = SunnyChickYellow,
            enabled = true,
            testTag = "hint_button",
            modifier = Modifier.weight(1f),
            onClick = onHint
        )
        ActionPillButton(
            label = "Kiểm tra",
            icon = Icons.Rounded.CheckCircle,
            tint = MintMeadow,
            enabled = true,
            testTag = "check_button",
            modifier = Modifier.weight(1f),
            onClick = onCheck
        )
    }
}

@Composable
private fun ActionPillButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) Color.White else Color(0xFFF3EFEA),
        border = BorderStroke(1.5.dp, if (enabled) SoftGridBorder else Color(0xFFE6DDD4)),
        shadowElevation = if (enabled) 2.dp else 0.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else CocoaMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) CocoaInk else CocoaMuted.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatElapsedTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
