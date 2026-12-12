package com.example.sudoku

import kotlin.random.Random

/**
 * Pure Kotlin Sudoku & Latin-variant engine supporting 2x2, 3x3 (Latin), 4x4 (2x2 boxes),
 * 6x6 (2x3 boxes), and 9x9 (3x3 boxes).
 *
 * All operations use internal integer values 1..N (0 = empty), decoupled from Animal/Number UI modes.
 */
object SudokuEngine {

    fun isValidPlacement(board: IntArray, spec: GridSpec, row: Int, col: Int, value: Int): Boolean {
        if (value !in 1..spec.size) return false
        val n = spec.size

        for (c in 0 until n) {
            if (c != col && board[row * n + c] == value) return false
        }
        for (r in 0 until n) {
            if (r != row && board[r * n + col] == value) return false
        }
        if (spec.hasRegionRule) {
            val startR = (row / spec.boxRows) * spec.boxRows
            val startC = (col / spec.boxCols) * spec.boxCols
            for (r in startR until startR + spec.boxRows) {
                for (c in startC until startC + spec.boxCols) {
                    if ((r != row || c != col) && board[r * n + c] == value) {
                        return false
                    }
                }
            }
        }
        return true
    }

    fun findConflicts(board: IntArray, spec: GridSpec): Set<Int> {
        require(board.size == spec.totalCells)
        val n = spec.size
        val conflicts = mutableSetOf<Int>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                val idx = r * n + c
                val value = board[idx]
                if (value != 0 && !isValidPlacement(board, spec, r, c, value)) {
                    conflicts.add(idx)
                }
            }
        }
        return conflicts
    }

    fun isBoardValidSoFar(board: IntArray, spec: GridSpec): Boolean {
        if (board.size != spec.totalCells) return false
        val n = spec.size
        for (v in board) {
            if (v !in 0..n) return false
        }
        return findConflicts(board, spec).isEmpty()
    }

    fun isPuzzleCompleteAndValid(board: IntArray, spec: GridSpec): Boolean {
        if (board.size != spec.totalCells) return false
        if (board.any { it !in 1..spec.size }) return false
        return findConflicts(board, spec).isEmpty()
    }

    fun candidatesForCell(board: IntArray, spec: GridSpec, row: Int, col: Int): List<Int> {
        if (board[row * spec.size + col] != 0) return emptyList()
        val result = ArrayList<Int>(spec.size)
        for (v in 1..spec.size) {
            if (isValidPlacement(board, spec, row, col, v)) {
                result.add(v)
            }
        }
        return result
    }

    /**
     * Generates a fresh randomized complete valid solution for the given [spec].
     */
    fun generateFullSolution(spec: GridSpec, random: Random = Random.Default): IntArray {
        val board = IntArray(spec.totalCells)
        val solved = fillBacktrack(board, spec, random)
        check(solved) { "Failed to generate complete board for ${spec.displayName}" }
        return board
    }

    private fun fillBacktrack(board: IntArray, spec: GridSpec, random: Random): Boolean {
        val next = selectMostConstrainedEmptyCell(board, spec) ?: return true
        if (next.candidates.isEmpty()) return false
        val shuffled = next.candidates.shuffled(random)
        val idx = next.row * spec.size + next.col
        for (value in shuffled) {
            board[idx] = value
            if (fillBacktrack(board, spec, random)) {
                return true
            }
            board[idx] = 0
        }
        return false
    }

    /**
     * Solves a puzzle using MRV backtracking. Returns null if unsolvable or invalid.
     */
    fun solve(board: IntArray, spec: GridSpec): IntArray? {
        if (!isBoardValidSoFar(board, spec)) return null
        val working = board.copyOf()
        return if (solveBacktrack(working, spec)) working else null
    }

    private fun solveBacktrack(board: IntArray, spec: GridSpec): Boolean {
        val next = selectMostConstrainedEmptyCell(board, spec) ?: return true
        if (next.candidates.isEmpty()) return false
        val idx = next.row * spec.size + next.col
        for (value in next.candidates) {
            board[idx] = value
            if (solveBacktrack(board, spec)) {
                return true
            }
            board[idx] = 0
        }
        return false
    }

    /**
     * Counts valid solutions up to [limit] (default 2 to test uniqueness quickly).
     */
    fun countSolutions(board: IntArray, spec: GridSpec, limit: Int = 2): Int {
        if (!isBoardValidSoFar(board, spec)) return 0
        val working = board.copyOf()
        return countSolutionsInternal(working, spec, limit)
    }

    private fun countSolutionsInternal(board: IntArray, spec: GridSpec, limit: Int): Int {
        val next = selectMostConstrainedEmptyCell(board, spec) ?: return 1
        if (next.candidates.isEmpty()) return 0
        var total = 0
        val idx = next.row * spec.size + next.col
        for (value in next.candidates) {
            board[idx] = value
            total += countSolutionsInternal(board, spec, limit - total)
            board[idx] = 0
            if (total >= limit) return total
        }
        return total
    }

    fun hasUniqueSolution(board: IntArray, spec: GridSpec): Boolean =
        countSolutions(board, spec, limit = 2) == 1

    /**
     * Evaluates logical difficulty based on Naked Singles, Hidden Singles, and backtracking steps needed.
     */
    fun evaluateDifficulty(puzzle: IntArray, spec: GridSpec): Pair<Int, DifficultyTier> {
        val working = puzzle.copyOf()
        val n = spec.size
        var score = 0
        var emptyCount = working.count { it == 0 }

        var progress = true
        while (progress && emptyCount > 0) {
            progress = false
            // 1. Naked Singles
            for (r in 0 until n) {
                for (c in 0 until n) {
                    val idx = r * n + c
                    if (working[idx] == 0) {
                        val cands = candidatesForCell(working, spec, r, c)
                        if (cands.size == 1) {
                            working[idx] = cands[0]
                            emptyCount--
                            score += 1
                            progress = true
                        }
                    }
                }
            }
            if (progress) continue

            // 2. Hidden Singles in rows, cols, or regions
            val hidden = findHiddenSingle(working, spec)
            if (hidden != null) {
                working[hidden.first] = hidden.second
                emptyCount--
                score += 3
                progress = true
            }
        }

        // Remaining cells require deeper branching/trial
        if (emptyCount > 0) {
            score += emptyCount * 8
        }

        val tier = when (spec) {
            GridSpec.GRID_2X2, GridSpec.GRID_3X3 -> when {
                emptyCount > 0 || score >= 12 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.EASY
            }
            GridSpec.GRID_4X4 -> when {
                emptyCount > 0 || score >= 18 -> DifficultyTier.HARD
                score >= 9 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.EASY
            }
            GridSpec.GRID_6X6 -> when {
                emptyCount > 0 || score >= 45 -> DifficultyTier.HARD
                score >= 24 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.EASY
            }
            GridSpec.GRID_9X9 -> when {
                emptyCount > 0 || score >= 95 -> DifficultyTier.HARD
                score >= 58 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.EASY
            }
        }
        return score to tier
    }

    /**
     * Generates a guaranteed solvable puzzle (prioritizing unique-solution puzzles) with [targetClues] clues.
     */
    fun generatePuzzle(
        spec: GridSpec,
        targetClues: Int,
        preferredTier: DifficultyTier = DifficultyTier.EASY,
        random: Random = Random.Default
    ): GeneratedPuzzle {
        val clampedClues = targetClues.coerceIn(minCluesFor(spec), spec.totalCells - 1)
        var bestCandidate: GeneratedPuzzle? = null

        val attempts = if (spec == GridSpec.GRID_9X9) 4 else 6
        repeat(attempts) {
            val solution = generateFullSolution(spec, random)
            val puzzle = solution.copyOf()
            val indices = (0 until spec.totalCells).shuffled(random)
            var currentClues = spec.totalCells

            for (idx in indices) {
                if (currentClues <= clampedClues) break
                val backup = puzzle[idx]
                puzzle[idx] = 0
                if (hasUniqueSolution(puzzle, spec)) {
                    currentClues--
                } else {
                    puzzle[idx] = backup
                }
            }

            // If uniqueness prevented reaching targetClues on 2x2 or 3x3 Latin (where small grids need >=2 clues),
            // verify at least solvable; for 4x4/6x6/9x9 we already preserve uniqueness strictly!
            val solCount = countSolutions(puzzle, spec, 2)
            val (score, tier) = evaluateDifficulty(puzzle, spec)
            val generated = GeneratedPuzzle(
                spec = spec,
                puzzle = puzzle,
                solution = solution,
                clueCount = puzzle.count { it != 0 },
                isUniqueSolution = solCount == 1,
                difficultyScore = score,
                difficultyTier = tier
            )

            if (bestCandidate == null) {
                bestCandidate = generated
            } else {
                val curDiffDist = kotlin.math.abs(generated.clueCount - clampedClues) +
                    if (generated.difficultyTier == preferredTier) 0 else 4
                val bestDiffDist = kotlin.math.abs(bestCandidate!!.clueCount - clampedClues) +
                    if (bestCandidate!!.difficultyTier == preferredTier) 0 else 4
                if (generated.isUniqueSolution && (!bestCandidate!!.isUniqueSolution || curDiffDist < bestDiffDist)) {
                    bestCandidate = generated
                }
            }

            if (generated.isUniqueSolution && generated.clueCount <= clampedClues + 2 && generated.difficultyTier == preferredTier) {
                return generated
            }
        }

        return bestCandidate!!
    }

    /**
     * Provides an accurate hint from the current board state, prioritizing logical singles
     * and falling back to full backtracking solver. Never relies on hardcoded solutions.
     */
    fun getSmartHint(
        currentBoard: IntArray,
        fixedMask: BooleanArray,
        spec: GridSpec,
        preferredRow: Int? = null,
        preferredCol: Int? = null
    ): SudokuHint? {
        val n = spec.size
        // 1. Check direct rule conflicts on user-entered cells
        val conflicts = findConflicts(currentBoard, spec)
        for (idx in conflicts) {
            if (!fixedMask[idx]) {
                val r = idx / n
                val c = idx % n
                val fixedOnly = IntArray(currentBoard.size) { i ->
                    if (fixedMask[i]) currentBoard[i] else 0
                }
                val solved = solve(fixedOnly, spec) ?: return null
                return SudokuHint(
                    row = r,
                    col = c,
                    suggestedValue = solved[idx],
                    reason = HintReason.FIX_CONFLICT
                )
            }
        }

        // 2. Check if user's current board is solvable; if a user guess broke solvability, point out the offending cell
        val solvedFromCurrent = solve(currentBoard, spec)
        if (solvedFromCurrent == null) {
            val cleanFixed = IntArray(currentBoard.size) { i -> if (fixedMask[i]) currentBoard[i] else 0 }
            val trueSolution = solve(cleanFixed, spec) ?: return null
            for (i in currentBoard.indices) {
                if (!fixedMask[i] && currentBoard[i] != 0 && currentBoard[i] != trueSolution[i]) {
                    return SudokuHint(
                        row = i / n,
                        col = i % n,
                        suggestedValue = trueSolution[i],
                        reason = HintReason.FIX_CONFLICT
                    )
                }
            }
            return null
        }

        // 3. If preferred cell is empty, hint that specific cell
        if (preferredRow != null && preferredCol != null) {
            val pIdx = preferredRow * n + preferredCol
            if (pIdx in currentBoard.indices && currentBoard[pIdx] == 0) {
                val cands = candidatesForCell(currentBoard, spec, preferredRow, preferredCol)
                val reason = if (cands.size == 1) HintReason.NAKED_SINGLE else HintReason.BACKTRACK_GUIDE
                return SudokuHint(
                    row = preferredRow,
                    col = preferredCol,
                    suggestedValue = solvedFromCurrent[pIdx],
                    reason = reason
                )
            }
        }

        // 4. Naked single anywhere
        for (r in 0 until n) {
            for (c in 0 until n) {
                val idx = r * n + c
                if (currentBoard[idx] == 0) {
                    val cands = candidatesForCell(currentBoard, spec, r, c)
                    if (cands.size == 1) {
                        return SudokuHint(r, c, cands[0], HintReason.NAKED_SINGLE)
                    }
                }
            }
        }

        // 5. Hidden single anywhere
        val hidden = findHiddenSingle(currentBoard, spec)
        if (hidden != null) {
            return SudokuHint(hidden.first / n, hidden.first % n, hidden.second, HintReason.HIDDEN_SINGLE)
        }

        // 6. Fallback to first empty cell solved by backtracking
        val firstEmpty = currentBoard.indexOfFirst { it == 0 }
        if (firstEmpty >= 0) {
            return SudokuHint(
                row = firstEmpty / n,
                col = firstEmpty % n,
                suggestedValue = solvedFromCurrent[firstEmpty],
                reason = HintReason.BACKTRACK_GUIDE
            )
        }
        return null
    }

    private fun minCluesFor(spec: GridSpec): Int = when (spec) {
        GridSpec.GRID_2X2 -> 1
        GridSpec.GRID_3X3 -> 2
        GridSpec.GRID_4X4 -> 4
        GridSpec.GRID_6X6 -> 10
        GridSpec.GRID_9X9 -> 24
    }

    private data class CellChoice(val row: Int, val col: Int, val candidates: List<Int>)

    private fun selectMostConstrainedEmptyCell(board: IntArray, spec: GridSpec): CellChoice? {
        val n = spec.size
        var best: CellChoice? = null
        for (r in 0 until n) {
            for (c in 0 until n) {
                if (board[r * n + c] == 0) {
                    val cands = candidatesForCell(board, spec, r, c)
                    if (cands.isEmpty()) return CellChoice(r, c, emptyList())
                    if (best == null || cands.size < best.candidates.size) {
                        best = CellChoice(r, c, cands)
                        if (cands.size == 1) return best
                    }
                }
            }
        }
        return best
    }

    private fun findHiddenSingle(board: IntArray, spec: GridSpec): Pair<Int, Int>? {
        val n = spec.size
        // Check rows
        for (r in 0 until n) {
            for (v in 1..n) {
                if ((0 until n).any { c -> board[r * n + c] == v }) continue
                val possibleCols = (0 until n).filter { c ->
                    board[r * n + c] == 0 && isValidPlacement(board, spec, r, c, v)
                }
                if (possibleCols.size == 1) {
                    return (r * n + possibleCols[0]) to v
                }
            }
        }
        // Check cols
        for (c in 0 until n) {
            for (v in 1..n) {
                if ((0 until n).any { r -> board[r * n + c] == v }) continue
                val possibleRows = (0 until n).filter { r ->
                    board[r * n + c] == 0 && isValidPlacement(board, spec, r, c, v)
                }
                if (possibleRows.size == 1) {
                    return (possibleRows[0] * n + c) to v
                }
            }
        }
        // Check regions
        if (spec.hasRegionRule) {
            for (br in 0 until n step spec.boxRows) {
                for (bc in 0 until n step spec.boxCols) {
                    for (v in 1..n) {
                        var alreadyPresent = false
                        val possible = mutableListOf<Int>()
                        for (r in br until br + spec.boxRows) {
                            for (c in bc until bc + spec.boxCols) {
                                val idx = r * n + c
                                if (board[idx] == v) alreadyPresent = true
                                else if (board[idx] == 0 && isValidPlacement(board, spec, r, c, v)) {
                                    possible.add(idx)
                                }
                            }
                        }
                        if (!alreadyPresent && possible.size == 1) {
                            return possible[0] to v
                        }
                    }
                }
            }
        }
        return null
    }
}
