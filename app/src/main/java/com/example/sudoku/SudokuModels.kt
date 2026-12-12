package com.example.sudoku

enum class GridSpec(
    val size: Int,
    val boxRows: Int,
    val boxCols: Int,
    val displayName: String,
    val hasRegionRule: Boolean
) {
    GRID_2X2(size = 2, boxRows = 1, boxCols = 1, displayName = "2×2", hasRegionRule = false),
    GRID_3X3(size = 3, boxRows = 1, boxCols = 1, displayName = "3×3 Latin", hasRegionRule = false),
    GRID_4X4(size = 4, boxRows = 2, boxCols = 2, displayName = "4×4", hasRegionRule = true),
    GRID_6X6(size = 6, boxRows = 2, boxCols = 3, displayName = "6×6", hasRegionRule = true),
    GRID_9X9(size = 9, boxRows = 3, boxCols = 3, displayName = "9×9", hasRegionRule = true);

    val totalCells: Int get() = size * size

    companion object {
        fun fromSize(size: Int): GridSpec =
            entries.firstOrNull { it.size == size }
                ?: throw IllegalArgumentException("Unsupported grid size: $size")
    }
}

enum class DifficultyTier(val labelVi: String) {
    EASY("Dễ"),
    MEDIUM("Trung bình"),
    HARD("Thử thách")
}

data class GeneratedPuzzle(
    val spec: GridSpec,
    val puzzle: IntArray,
    val solution: IntArray,
    val clueCount: Int,
    val isUniqueSolution: Boolean,
    val difficultyScore: Int,
    val difficultyTier: DifficultyTier
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GeneratedPuzzle) return false
        return spec == other.spec &&
            puzzle.contentEquals(other.puzzle) &&
            solution.contentEquals(other.solution) &&
            clueCount == other.clueCount &&
            isUniqueSolution == other.isUniqueSolution &&
            difficultyScore == other.difficultyScore &&
            difficultyTier == other.difficultyTier
    }

    override fun hashCode(): Int {
        var result = spec.hashCode()
        result = 31 * result + puzzle.contentHashCode()
        result = 31 * result + solution.contentHashCode()
        result = 31 * result + clueCount
        result = 31 * result + isUniqueSolution.hashCode()
        result = 31 * result + difficultyScore
        result = 31 * result + difficultyTier.hashCode()
        return result
    }
}

enum class HintReason {
    FIX_CONFLICT,
    NAKED_SINGLE,
    HIDDEN_SINGLE,
    BACKTRACK_GUIDE
}

data class SudokuHint(
    val row: Int,
    val col: Int,
    val suggestedValue: Int,
    val reason: HintReason
) {
    fun index(size: Int): Int = row * size + col
}
