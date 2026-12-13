package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.animals.ChibiCatalog
import com.example.animals.CharacterMood
import com.example.core.SoundEffectManager
import com.example.progress.AgeGroup
import com.example.progress.LevelSpec
import com.example.progress.ProgressCatalog
import com.example.progress.SupportMode
import com.example.storage.ActiveGameEntity
import com.example.storage.ChiBiRepository
import com.example.storage.UserProgressSnapshot
import com.example.storage.toBooleanArrayCsv
import com.example.storage.toCsv
import com.example.storage.toIntArrayCsv
import com.example.sudoku.DifficultyTier
import com.example.sudoku.GridSpec
import com.example.sudoku.HintReason
import com.example.sudoku.SudokuEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class VictorySummary(
    val levelSpec: LevelSpec,
    val starsEarned: Int,
    val pointsEarned: Int,
    val elapsedSeconds: Int,
    val hintsUsed: Int,
    val praiseLine: String
)

data class GameUiState(
    val isLoading: Boolean = true,
    val levelSpec: LevelSpec = ProgressCatalog.curatedLevels.first(),
    val board: List<Int> = emptyList(),
    val initialPuzzle: List<Int> = emptyList(),
    val solution: List<Int> = emptyList(),
    val fixedMask: List<Boolean> = emptyList(),
    val selectedCellIndex: Int? = null,
    val activeSymbolBrush: Int? = null,
    val isNumberMode: Boolean = false,
    val supportMode: SupportMode = SupportMode.EASY,
    val companionId: Int = 1,
    val companionMood: CharacterMood = CharacterMood.HAPPY,
    val companionMessage: String = "Bé chọn một ô trống rồi đặt bạn nhỏ vào nhé!",
    val conflictIndices: Set<Int> = emptySet(),
    val hintedCellIndex: Int? = null,
    val hintsUsed: Int = 0,
    val maxHints: Int = 5,
    val mistakesCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val canUndo: Boolean = false,
    val effectsEnabled: Boolean = true,
    val victorySummary: VictorySummary? = null
) {
    val filledCount: Int get() = board.count { it != 0 }
    val totalCells: Int get() = levelSpec.gridSpec.totalCells
    val progressFraction: Float
        get() = if (totalCells == 0) 0f else filledCount.toFloat() / totalCells.toFloat()
}

class MainAppViewModel(
    private val repository: ChiBiRepository,
    private val soundManager: SoundEffectManager
) : ViewModel() {

    val snapshot: StateFlow<UserProgressSnapshot> = repository.snapshotFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProgressSnapshot()
        )

    private val _lastVictory = MutableStateFlow<VictorySummary?>(null)
    val lastVictory: StateFlow<VictorySummary?> = _lastVictory.asStateFlow()

    init {
        viewModelScope.launch {
            snapshot.collect { snap ->
                soundManager.isEnabled = snap.settings.soundEnabled
            }
        }
    }

    fun publishVictory(summary: VictorySummary) {
        _lastVictory.value = summary
    }

    fun toggleNumberMode(isNumber: Boolean) {
        soundManager.playTap()
        viewModelScope.launch { repository.setNumberMode(isNumber) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setEffectsEnabled(enabled) }
    }

    fun setSupportMode(mode: SupportMode) {
        soundManager.playTap()
        viewModelScope.launch { repository.setSupportMode(mode) }
    }

    fun selectCompanion(characterId: Int) {
        soundManager.playCorrect()
        viewModelScope.launch { repository.setActiveCompanionId(characterId) }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _lastVictory.value = null
        }
    }

    fun unlockAllLevelsForParent() {
        viewModelScope.launch {
            repository.unlockAllLevelsForTestingOrParent()
        }
    }

    class Factory(
        private val repository: ChiBiRepository,
        private val soundManager: SoundEffectManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainAppViewModel(repository, soundManager) as T
        }
    }
}

class GameViewModel(
    private val repository: ChiBiRepository,
    private val soundManager: SoundEffectManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<IntArray>()
    private var timerJob: Job? = null
    private var sessionStarted = false

    init {
        viewModelScope.launch {
            repository.snapshotFlow.collect { snap ->
                soundManager.isEnabled = snap.settings.soundEnabled
                _uiState.update { cur ->
                    val newSupport = snap.settings.supportMode
                    val conflicts = if (!cur.isLoading && cur.board.size == cur.levelSpec.gridSpec.totalCells) {
                        computeVisibleConflicts(cur.board.toIntArray(), cur.levelSpec.gridSpec, newSupport)
                    } else cur.conflictIndices
                    cur.copy(
                        isNumberMode = snap.settings.isNumberMode,
                        supportMode = newSupport,
                        companionId = snap.settings.activeCompanionId,
                        effectsEnabled = snap.settings.effectsEnabled,
                        conflictIndices = conflicts
                    )
                }
            }
        }
    }

    fun startOrResumeGame(
        levelId: Int,
        continueSaved: Boolean,
        customGroupCode: String,
        customTierName: String
    ) {
        if (sessionStarted && !_uiState.value.isLoading && _uiState.value.victorySummary == null) {
            return
        }
        sessionStarted = true
        undoStack.clear()
        _uiState.update { it.copy(isLoading = true, victorySummary = null) }

        viewModelScope.launch {
            val saved = if (continueSaved) repository.getActiveGame() else null
            if (saved != null) {
                restoreSavedGame(saved)
            } else {
                val spec = resolveLevelSpec(levelId, customGroupCode, customTierName)
                startFreshPuzzle(spec)
            }
            startTimer()
        }
    }

    fun startNewPuzzleDirectly(spec: LevelSpec) {
        sessionStarted = true
        undoStack.clear()
        _uiState.update { it.copy(isLoading = true, victorySummary = null) }
        viewModelScope.launch {
            startFreshPuzzle(spec)
            startTimer()
        }
    }

    private fun resolveLevelSpec(levelId: Int, customGroupCode: String, customTierName: String): LevelSpec {
        ProgressCatalog.levelById(levelId)?.let { return it }
        val group = runCatching { AgeGroup.valueOf(customGroupCode) }.getOrDefault(AgeGroup.EXPLORER)
        val tier = runCatching { DifficultyTier.valueOf(customTierName) }.getOrDefault(DifficultyTier.EASY)
        return ProgressCatalog.createEndlessLevel(group, tier, playIndex = (levelId - 10000).coerceAtLeast(1))
    }

    private suspend fun restoreSavedGame(saved: ActiveGameEntity) {
        val gridSpec = GridSpec.fromSize(saved.gridSize)
        val ageGroup = runCatching { AgeGroup.valueOf(saved.ageGroupCode) }.getOrDefault(AgeGroup.BEGINNER)
        val tier = runCatching { DifficultyTier.valueOf(saved.difficultyName) }.getOrDefault(DifficultyTier.EASY)
        val baseSpec = ProgressCatalog.levelById(saved.levelId) ?: LevelSpec(
            id = saved.levelId,
            ageGroup = ageGroup,
            levelNumberInGroup = (saved.levelId - 10000).coerceAtLeast(1),
            titleVi = saved.levelTitle,
            gridSpec = gridSpec,
            targetClues = saved.fixedCsv.toBooleanArrayCsv().count { it },
            difficultyTier = tier,
            maxHints = saved.maxHintsAllowed,
            rewardPoints = 100,
            isEndlessGenerated = saved.isEndlessGenerated
        )
        val boardArr = saved.boardCsv.toIntArrayCsv()
        val puzzleArr = saved.puzzleCsv.toIntArrayCsv()
        val solArr = saved.solutionCsv.toIntArrayCsv()
        val fixedArr = saved.fixedCsv.toBooleanArrayCsv()
        val currentSupport = _uiState.value.supportMode

        _uiState.update {
            it.copy(
                isLoading = false,
                levelSpec = baseSpec,
                board = boardArr.toList(),
                initialPuzzle = puzzleArr.toList(),
                solution = solArr.toList(),
                fixedMask = fixedArr.toList(),
                selectedCellIndex = saved.selectedIndex.takeIf { idx -> idx in boardArr.indices },
                activeSymbolBrush = null,
                hintsUsed = saved.hintsUsed,
                maxHints = saved.maxHintsAllowed,
                mistakesCount = saved.mistakesCount,
                elapsedSeconds = saved.elapsedSeconds,
                canUndo = false,
                hintedCellIndex = null,
                conflictIndices = computeVisibleConflicts(boardArr, gridSpec, currentSupport),
                companionMood = CharacterMood.HAPPY,
                companionMessage = "Chào mừng bé quay lại! Cùng chơi tiếp nhé!"
            )
        }
    }

    private suspend fun startFreshPuzzle(spec: LevelSpec) {
        val generated = withContext(Dispatchers.Default) {
            SudokuEngine.generatePuzzle(
                spec = spec.gridSpec,
                targetClues = spec.targetClues,
                preferredTier = spec.difficultyTier
            )
        }
        val fixed = BooleanArray(spec.gridSpec.totalCells) { i -> generated.puzzle[i] != 0 }

        _uiState.update {
            it.copy(
                isLoading = false,
                levelSpec = spec,
                board = generated.puzzle.toList(),
                initialPuzzle = generated.puzzle.toList(),
                solution = generated.solution.toList(),
                fixedMask = fixed.toList(),
                selectedCellIndex = null,
                activeSymbolBrush = null,
                hintsUsed = 0,
                maxHints = spec.maxHints,
                mistakesCount = 0,
                elapsedSeconds = 0,
                canUndo = false,
                hintedCellIndex = null,
                conflictIndices = emptySet(),
                companionMood = CharacterMood.CHEERING,
                companionMessage = initialIntroMessage(spec)
            )
        }
        persistActiveGame()
    }

    private fun initialIntroMessage(spec: LevelSpec): String = when (spec.gridSpec) {
        GridSpec.GRID_2X2 -> "Bảng 2×2 thật dễ! Mỗi hàng và cột có đủ 2 người bạn nhé!"
        GridSpec.GRID_3X3 -> "Bảng 3×3: Mỗi hàng ngang và cột dọc không có bạn nào giống nhau!"
        GridSpec.GRID_4X4 -> "Bảng 4×4: Hãy để ý cả hàng, cột và mỗi ô vuông 2×2 nhé!"
        GridSpec.GRID_6X6 -> "Bảng 6×6: Đủ 6 người bạn trong mỗi hàng, cột và vùng 2×3!"
        GridSpec.GRID_9X9 -> "Siêu trí tuệ 9×9! Bé thật bản lĩnh khi thử sức bảng lớn!"
    }

    fun selectCell(index: Int) {
        val state = _uiState.value
        if (state.isLoading || state.victorySummary != null) return
        if (index !in state.board.indices) return
        soundManager.playTap()

        val n = state.levelSpec.gridSpec.size
        val row = index / n + 1
        val col = index % n + 1

        val guideMsg = if (state.fixedMask[index]) {
            val symbolName = symbolDisplayName(state.board[index], state.isNumberMode)
            "Ô Hàng $row, Cột $col có sẵn $symbolName rồi, bé hãy chạm ô trống khác nhé!"
        } else if (state.supportMode == SupportMode.EASY) {
            buildCellObservationHint(state.board.toIntArray(), state.levelSpec.gridSpec, index, state.isNumberMode)
        } else {
            "Đang chọn ô Hàng $row, Cột $col. Bé chọn đáp án bên dưới nhé!"
        }

        _uiState.update {
            it.copy(
                selectedCellIndex = index,
                activeSymbolBrush = null,
                hintedCellIndex = null,
                companionMood = CharacterMood.HAPPY,
                companionMessage = guideMsg
            )
        }
        persistAsync()
    }

    fun selectSymbolFromPalette(value: Int) {
        val state = _uiState.value
        if (state.isLoading || state.victorySummary != null) return
        if (value !in 1..state.levelSpec.gridSpec.size) return

        val selected = state.selectedCellIndex
        if (selected == null) {
            soundManager.playGentleOops()
            _uiState.update {
                it.copy(
                    activeSymbolBrush = null,
                    companionMood = CharacterMood.HAPPY,
                    companionMessage = "Bé hãy chạm vào một ô trống trên bảng trước rồi chọn đáp án nhé!"
                )
            }
            return
        }

        if (state.fixedMask[selected]) {
            soundManager.playGentleOops()
            _uiState.update {
                it.copy(
                    activeSymbolBrush = null,
                    companionMood = CharacterMood.HAPPY,
                    companionMessage = "Ô này là gợi ý có sẵn nên không đổi được, bé chọn ô trống khác nhé!"
                )
            }
            return
        }

        placeValueAt(selected, value)
    }

    private fun placeValueAt(index: Int, value: Int) {
        val state = _uiState.value
        if (state.fixedMask[index]) return
        val currentArr = state.board.toIntArray()
        if (currentArr[index] == value) return

        undoStack.addLast(currentArr.copyOf())
        if (undoStack.size > 60) undoStack.removeFirst()

        currentArr[index] = value
        val spec = state.levelSpec.gridSpec
        val n = spec.size
        val row = index / n
        val col = index % n

        val allConflicts = SudokuEngine.findConflicts(currentArr, spec)
        val hasDirectConflict = index in allConflicts
        val visibleConflicts = computeVisibleConflicts(currentArr, spec, state.supportMode)

        var mistakes = state.mistakesCount
        var mood = CharacterMood.HAPPY
        var message: String
        var keepCellSelected = false

        if (hasDirectConflict && state.supportMode != SupportMode.CHALLENGE) {
            mistakes++
            keepCellSelected = true
            soundManager.playGentleOops()
            mood = CharacterMood.SAD_MILD
            message = buildGentleConflictExplanation(currentArr, spec, row, col, value, state.isNumberMode)
        } else if (!hasDirectConflict && state.supportMode == SupportMode.EASY &&
            value != state.solution[index] && SudokuEngine.solve(currentArr, spec) == null
        ) {
            mistakes++
            keepCellSelected = true
            soundManager.playGentleOops()
            mood = CharacterMood.SURPRISED
            val name = symbolDisplayName(value, state.isNumberMode)
            message = "Ôi! Đặt $name ở đây sẽ làm ô khác bị kẹt đó, bé thử đổi bạn khác xem!"
        } else {
            soundManager.playPlace()
            mood = CharacterMood.CHEERING
            val cheeringFriend = ChibiCatalog.byId(state.companionId)
            message = cheeringFriend?.cheerLineVi ?: "Bé giỏi quá, thử tiếp nào!"
        }

        val isComplete = SudokuEngine.isPuzzleCompleteAndValid(currentArr, spec)
        _uiState.update {
            it.copy(
                board = currentArr.toList(),
                selectedCellIndex = if (keepCellSelected && !isComplete) index else null,
                activeSymbolBrush = null,
                conflictIndices = visibleConflicts,
                mistakesCount = mistakes,
                canUndo = undoStack.isNotEmpty(),
                hintedCellIndex = null,
                companionMood = if (isComplete) CharacterMood.VICTORY else mood,
                companionMessage = if (isComplete) "Tuyệt vời! Bé đã hoàn thành bảng Sudoku!" else message
            )
        }

        if (isComplete) {
            completeLevel()
        } else {
            persistAsync()
        }
    }

    fun clearSelectedCell() {
        val state = _uiState.value
        val idx = state.selectedCellIndex ?: return
        if (state.isLoading || state.victorySummary != null || state.fixedMask[idx]) return
        if (state.board[idx] == 0) return

        soundManager.playTap()
        val arr = state.board.toIntArray()
        undoStack.addLast(arr.copyOf())
        arr[idx] = 0
        val visibleConflicts = computeVisibleConflicts(arr, state.levelSpec.gridSpec, state.supportMode)
        _uiState.update {
            it.copy(
                board = arr.toList(),
                conflictIndices = visibleConflicts,
                canUndo = undoStack.isNotEmpty(),
                hintedCellIndex = null,
                companionMood = CharacterMood.HAPPY,
                companionMessage = "Đã xóa nhẹ nhàng! Bé chọn lại người bạn phù hợp nhé!"
            )
        }
        persistAsync()
    }

    fun undo() {
        val state = _uiState.value
        if (state.isLoading || state.victorySummary != null || undoStack.isEmpty()) return
        soundManager.playTap()
        val previous = undoStack.removeLast()
        val visibleConflicts = computeVisibleConflicts(previous, state.levelSpec.gridSpec, state.supportMode)
        _uiState.update {
            it.copy(
                board = previous.toList(),
                conflictIndices = visibleConflicts,
                canUndo = undoStack.isNotEmpty(),
                hintedCellIndex = null,
                companionMood = CharacterMood.HAPPY,
                companionMessage = "Đã quay lại bước trước đó cho bé rồi nè!"
            )
        }
        persistAsync()
    }

    fun requestHint() {
        val state = _uiState.value
        if (state.isLoading || state.victorySummary != null) return
        if (state.hintsUsed >= state.maxHints) {
            soundManager.playGentleOops()
            _uiState.update {
                it.copy(
                    companionMood = CharacterMood.SURPRISED,
                    companionMessage = "Màn này hết lượt gợi ý rồi, bé thử tự suy nghĩ thêm chút nhé!"
                )
            }
            return
        }

        val spec = state.levelSpec.gridSpec
        val n = spec.size
        val arr = state.board.toIntArray()
        val fixed = state.fixedMask.toBooleanArray()
        val selRow = state.selectedCellIndex?.let { it / n }
        val selCol = state.selectedCellIndex?.let { it % n }

        val hint = SudokuEngine.getSmartHint(arr, fixed, spec, selRow, selCol)
        if (hint == null) {
            _uiState.update {
                it.copy(
                    companionMood = CharacterMood.HAPPY,
                    companionMessage = "Bảng sắp hoàn thành rồi, bé thử kiểm tra lại nhé!"
                )
            }
            return
        }

        val targetIdx = hint.index(n)
        undoStack.addLast(arr.copyOf())
        arr[targetIdx] = hint.suggestedValue
        soundManager.playCorrect()

        val symbolName = symbolDisplayName(hint.suggestedValue, state.isNumberMode)
        val hintText = when (hint.reason) {
            HintReason.FIX_CONFLICT ->
                "Mình sửa lại ô hàng ${hint.row + 1}, cột ${hint.col + 1} thành $symbolName nhé!"
            HintReason.NAKED_SINGLE ->
                "Ở hàng ${hint.row + 1}, cột ${hint.col + 1} chỉ có duy nhất $symbolName phù hợp thôi!"
            HintReason.HIDDEN_SINGLE ->
                "Trong vùng này, $symbolName chỉ có thể đứng ở ô hàng ${hint.row + 1}, cột ${hint.col + 1}!"
            HintReason.BACKTRACK_GUIDE ->
                "Gợi ý nè: Bé đặt $symbolName vào hàng ${hint.row + 1}, cột ${hint.col + 1} nha!"
        }

        val visibleConflicts = computeVisibleConflicts(arr, spec, state.supportMode)
        val isComplete = SudokuEngine.isPuzzleCompleteAndValid(arr, spec)

        _uiState.update {
            it.copy(
                board = arr.toList(),
                selectedCellIndex = null,
                hintedCellIndex = targetIdx,
                hintsUsed = it.hintsUsed + 1,
                canUndo = undoStack.isNotEmpty(),
                conflictIndices = visibleConflicts,
                companionMood = if (isComplete) CharacterMood.VICTORY else CharacterMood.CHEERING,
                companionMessage = hintText
            )
        }

        if (isComplete) {
            completeLevel()
        } else {
            persistAsync()
        }
    }

    fun checkBoardManually() {
        val state = _uiState.value
        if (state.isLoading || state.victorySummary != null) return
        val spec = state.levelSpec.gridSpec
        val arr = state.board.toIntArray()
        val conflicts = SudokuEngine.findConflicts(arr, spec)

        if (conflicts.isNotEmpty()) {
            soundManager.playGentleOops()
            _uiState.update {
                it.copy(
                    conflictIndices = conflicts,
                    companionMood = CharacterMood.SAD_MILD,
                    companionMessage = "Có ${conflicts.size} ô đang bị trùng trong hàng, cột hoặc vùng. Bé xem các ô viền hồng nhé!"
                )
            }
            return
        }

        val solvable = SudokuEngine.solve(arr, spec) != null
        if (!solvable) {
            soundManager.playGentleOops()
            _uiState.update {
                it.copy(
                    companionMood = CharacterMood.SURPRISED,
                    companionMessage = "Chưa có ô trùng, nhưng có vài bạn đứng nhầm chỗ khiến ô sau bị kẹt đó!"
                )
            }
            return
        }

        if (SudokuEngine.isPuzzleCompleteAndValid(arr, spec)) {
            completeLevel()
        } else {
            soundManager.playCorrect()
            val emptyLeft = arr.count { it == 0 }
            _uiState.update {
                it.copy(
                    conflictIndices = emptySet(),
                    companionMood = CharacterMood.CHEERING,
                    companionMessage = "Tất cả đều đúng hết rồi! Chỉ còn $emptyLeft ô nữa thôi, cố lên bé ơi!"
                )
            }
        }
    }

    /**
     * Switches between Animal Mode and Number Mode instantaneously WITHOUT altering puzzle,
     * user entries, selected cell, difficulty, or progress.
     */
    fun toggleMode(isNumberMode: Boolean) {
        soundManager.playTap()
        viewModelScope.launch {
            repository.setNumberMode(isNumberMode)
        }
    }

    private fun completeLevel() {
        timerJob?.cancel()
        soundManager.playVictory()
        val state = _uiState.value
        val stars = when {
            state.hintsUsed == 0 && state.mistakesCount <= 1 -> 3
            state.hintsUsed <= 2 && state.mistakesCount <= 4 -> 2
            else -> 1
        }
        val bonus = (stars * 25) + if (state.hintsUsed == 0) 20 else 0
        val totalScore = state.levelSpec.rewardPoints + bonus
        val praise = listOf(
            "Giỏi quá! Bé đã hoàn thành nhiệm vụ!",
            "Wow! Bé thật thông minh!",
            "Chúc mừng bé đã tìm được tất cả các bạn!"
        ).random()

        val summary = VictorySummary(
            levelSpec = state.levelSpec,
            starsEarned = stars,
            pointsEarned = totalScore,
            elapsedSeconds = state.elapsedSeconds,
            hintsUsed = state.hintsUsed,
            praiseLine = praise
        )

        _uiState.update {
            it.copy(
                victorySummary = summary,
                companionMood = CharacterMood.VICTORY,
                companionMessage = praise
            )
        }

        viewModelScope.launch {
            repository.recordLevelCompletion(
                levelId = state.levelSpec.id,
                starsEarned = stars,
                scoreEarned = totalScore,
                usedNumberMode = state.isNumberMode,
                usedNoHints = state.hintsUsed == 0,
                isEndless = state.levelSpec.isEndlessGenerated
            )
        }
    }

    private fun computeVisibleConflicts(
        board: IntArray,
        spec: GridSpec,
        supportMode: SupportMode
    ): Set<Int> {
        return if (supportMode == SupportMode.CHALLENGE) {
            emptySet()
        } else {
            SudokuEngine.findConflicts(board, spec)
        }
    }

    private fun buildCellObservationHint(
        board: IntArray,
        spec: GridSpec,
        index: Int,
        isNumberMode: Boolean
    ): String {
        val n = spec.size
        val r = index / n
        val c = index % n
        val cands = SudokuEngine.candidatesForCell(board, spec, r, c)
        return when {
            cands.size == 1 -> {
                val name = symbolDisplayName(cands[0], isNumberMode)
                "Ô này chỉ còn thiếu đúng $name thôi đó, bé đặt vào nha!"
            }
            cands.size in 2..3 -> {
                val names = cands.joinToString(" hoặc ") { symbolDisplayName(it, isNumberMode) }
                "Ở ô này bé thử nghĩ xem $names phù hợp nhé!"
            }
            else -> "Trong hàng ${r + 1} đang thiếu vài bạn nhỏ, bé quan sát cùng ChiBi nhé!"
        }
    }

    private fun buildGentleConflictExplanation(
        board: IntArray,
        spec: GridSpec,
        row: Int,
        col: Int,
        value: Int,
        isNumberMode: Boolean
    ): String {
        val n = spec.size
        val name = symbolDisplayName(value, isNumberMode)
        val inRow = (0 until n).any { c -> c != col && board[row * n + c] == value }
        if (inRow) return "$name đã có mặt trong hàng ${row + 1} rồi, bé chọn bạn khác nhé!"
        val inCol = (0 until n).any { r -> r != row && board[r * n + col] == value }
        if (inCol) return "$name đã xuất hiện trong cột ${col + 1} rồi, bé thử đổi nhé!"
        return "$name đã có trong vùng này rồi nè, bé chọn ô hoặc bạn khác nha!"
    }

    private fun symbolDisplayName(value: Int, isNumberMode: Boolean): String {
        return if (isNumberMode) {
            "số $value"
        } else {
            val ch = ChibiCatalog.byId(value)
            if (ch != null) "bạn ${ch.nameVi}" else "số $value"
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (!state.isLoading && state.victorySummary == null) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                    if ((state.elapsedSeconds + 1) % 5 == 0) {
                        persistActiveGame()
                    }
                }
            }
        }
    }

    private fun persistAsync() {
        viewModelScope.launch { persistActiveGame() }
    }

    private suspend fun persistActiveGame() {
        val state = _uiState.value
        if (state.isLoading || state.victorySummary != null || state.board.isEmpty()) return
        repository.saveActiveGame(
            ActiveGameEntity(
                id = 1,
                levelId = state.levelSpec.id,
                levelTitle = state.levelSpec.titleVi,
                gridSize = state.levelSpec.gridSpec.size,
                ageGroupCode = state.levelSpec.ageGroup.code,
                difficultyName = state.levelSpec.difficultyTier.name,
                puzzleCsv = state.initialPuzzle.toIntArray().toCsv(),
                boardCsv = state.board.toIntArray().toCsv(),
                solutionCsv = state.solution.toIntArray().toCsv(),
                fixedCsv = state.fixedMask.toBooleanArray().toCsv(),
                hintsUsed = state.hintsUsed,
                mistakesCount = state.mistakesCount,
                maxHintsAllowed = state.maxHints,
                elapsedSeconds = state.elapsedSeconds,
                selectedIndex = state.selectedCellIndex ?: -1,
                isEndlessGenerated = state.levelSpec.isEndlessGenerated
            )
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: ChiBiRepository,
        private val soundManager: SoundEffectManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, soundManager) as T
        }
    }
}
