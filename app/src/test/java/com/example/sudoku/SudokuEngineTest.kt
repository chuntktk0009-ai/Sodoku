package com.example.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SudokuEngineTest {

    @Test
    fun `generate and verify 2x2 puzzle`() {
        val generated = SudokuEngine.generatePuzzle(GridSpec.GRID_2X2, targetClues = 2, random = Random(11))
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(generated.solution, GridSpec.GRID_2X2))
        assertTrue(SudokuEngine.isBoardValidSoFar(generated.puzzle, GridSpec.GRID_2X2))
        assertNotNull(SudokuEngine.solve(generated.puzzle, GridSpec.GRID_2X2))
    }

    @Test
    fun `generate and verify 3x3 latin square puzzle`() {
        val generated = SudokuEngine.generatePuzzle(GridSpec.GRID_3X3, targetClues = 4, random = Random(22))
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(generated.solution, GridSpec.GRID_3X3))
        assertTrue(SudokuEngine.isBoardValidSoFar(generated.puzzle, GridSpec.GRID_3X3))
        val solved = SudokuEngine.solve(generated.puzzle, GridSpec.GRID_3X3)
        assertNotNull(solved)
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(solved!!, GridSpec.GRID_3X3))
    }

    @Test
    fun `generate unique 4x4 puzzle and verify region rules`() {
        val generated = SudokuEngine.generatePuzzle(GridSpec.GRID_4X4, targetClues = 7, random = Random(33))
        assertTrue(generated.isUniqueSolution)
        assertEquals(1, SudokuEngine.countSolutions(generated.puzzle, GridSpec.GRID_4X4, 2))
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(generated.solution, GridSpec.GRID_4X4))
    }

    @Test
    fun `generate unique 6x6 puzzle with 2x3 regions`() {
        val generated = SudokuEngine.generatePuzzle(GridSpec.GRID_6X6, targetClues = 16, random = Random(44))
        assertTrue(generated.isUniqueSolution)
        assertEquals(1, SudokuEngine.countSolutions(generated.puzzle, GridSpec.GRID_6X6, 2))
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(generated.solution, GridSpec.GRID_6X6))
    }

    @Test
    fun `generate unique 9x9 puzzle with 3x3 regions`() {
        val generated = SudokuEngine.generatePuzzle(GridSpec.GRID_9X9, targetClues = 34, random = Random(55))
        assertTrue(generated.isUniqueSolution)
        assertEquals(1, SudokuEngine.countSolutions(generated.puzzle, GridSpec.GRID_9X9, 2))
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(generated.solution, GridSpec.GRID_9X9))
    }

    @Test
    fun `detect row column and region conflicts accurately`() {
        val board4x4 = intArrayOf(
            1, 1, 0, 0, // row conflict at (0,0) and (0,1) + box conflict
            0, 0, 0, 0,
            1, 0, 0, 0, // col conflict with (0,0)
            0, 0, 0, 0
        )
        val conflicts = SudokuEngine.findConflicts(board4x4, GridSpec.GRID_4X4)
        assertTrue(0 in conflicts)
        assertTrue(1 in conflicts)
        assertTrue(8 in conflicts)
        assertFalse(SudokuEngine.isBoardValidSoFar(board4x4, GridSpec.GRID_4X4))
        assertNull(SudokuEngine.solve(board4x4, GridSpec.GRID_4X4))
    }

    @Test
    fun `detect unsolvable puzzle with no direct conflict`() {
        // Row 0 has 1, 2, 3 missing 4 at (0,3), while col 3 already has 4 -> valid placement?
        // Actually put 1, 2, 3 in row 0 and 4 in col 3 -> (0,3) has 0 candidates -> unsolvable!
        val unsolvable = intArrayOf(
            1, 2, 3, 0,
            0, 0, 0, 4,
            0, 0, 0, 0,
            0, 0, 0, 0
        )
        assertTrue(SudokuEngine.isBoardValidSoFar(unsolvable, GridSpec.GRID_4X4))
        assertEquals(0, SudokuEngine.countSolutions(unsolvable, GridSpec.GRID_4X4, 2))
        assertNull(SudokuEngine.solve(unsolvable, GridSpec.GRID_4X4))
    }

    @Test
    fun `smart hints solve generated puzzle completely`() {
        val generated = SudokuEngine.generatePuzzle(GridSpec.GRID_4X4, targetClues = 6, random = Random(77))
        val working = generated.puzzle.copyOf()
        val fixed = BooleanArray(working.size) { working[it] != 0 }

        var steps = 0
        while (!SudokuEngine.isPuzzleCompleteAndValid(working, GridSpec.GRID_4X4) && steps < 20) {
            val hint = SudokuEngine.getSmartHint(working, fixed, GridSpec.GRID_4X4)
            assertNotNull(hint)
            working[hint!!.index(4)] = hint.suggestedValue
            steps++
        }
        assertTrue(SudokuEngine.isPuzzleCompleteAndValid(working, GridSpec.GRID_4X4))
    }
}
