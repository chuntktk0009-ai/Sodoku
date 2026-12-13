package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.example.animals.ChibiCatalog
import com.example.core.SoundEffectManager
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.progress.ProgressCatalog
import com.example.storage.ChiBiDatabase
import com.example.storage.ChiBiRepository
import com.example.storage.PreferencesRepository
import com.example.ui.screens.GameScreen
import com.example.ui.theme.ChiBiSudokuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChiBiSudokuRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `all 9 chibi characters and 120 levels (30 per age group) exist`() {
        assertEquals(9, ChibiCatalog.allCharacters.size)
        assertEquals(120, ProgressCatalog.curatedLevels.size)
        com.example.progress.AgeGroup.entries.forEach { group ->
            assertEquals(30, ProgressCatalog.curatedLevels.count { it.ageGroup == group })
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        ChibiCatalog.allCharacters.forEach { ch ->
            assertNotNull(context.resources.getDrawable(ch.drawableRes, null))
        }
    }

    @Test
    fun `switching animal mode and number mode preserves board and selection`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = ChiBiDatabase.getInstance(context)
        val repo = ChiBiRepository(db.chiBiDao(), PreferencesRepository(context))
        val sound = SoundEffectManager().apply { isEnabled = false }
        val store = ViewModelStore()
        val vm = ViewModelProvider(
            store,
            GameViewModel.Factory(repo, sound)
        )[GameViewModel::class.java]

        val level = ProgressCatalog.levelById(31)!! // 4x4 Explorer level 1
        vm.startNewPuzzleDirectly(level)

        // Pump main looper & wait for background puzzle generator + Room save
        var tries = 0
        while (vm.uiState.value.isLoading && tries < 100) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(25)
            tries++
        }
        shadowOf(Looper.getMainLooper()).idle()

        val initial = vm.uiState.value
        assertTrue("Expected puzzle to finish loading", !initial.isLoading)
        val emptyIndices = initial.board.mapIndexedNotNull { i, v -> if (v == 0) i else null }
        assertTrue(emptyIndices.size >= 2)
        val emptyIdx1 = emptyIndices[0]
        val emptyIdx2 = emptyIndices[1]

        // 1. Tapping palette without selecting a cell must NOT fill anything
        vm.selectSymbolFromPalette(1)
        assertEquals(initial.board, vm.uiState.value.board)

        // 2. Select cell 1 -> place valid answer -> auto-releases selection so next cell tap cannot overwrite
        vm.selectCell(emptyIdx1)
        val expectedVal1 = initial.solution[emptyIdx1]
        vm.selectSymbolFromPalette(expectedVal1)
        shadowOf(Looper.getMainLooper()).idle()

        val afterPlace = vm.uiState.value
        assertEquals(expectedVal1, afterPlace.board[emptyIdx1])
        assertEquals(null, afterPlace.selectedCellIndex)

        // 3. Tapping cell 2 ONLY selects cell 2 (never spills expectedVal1 into cell 2!)
        vm.selectCell(emptyIdx2)
        assertEquals(0, vm.uiState.value.board[emptyIdx2])
        assertEquals(emptyIdx2, vm.uiState.value.selectedCellIndex)

        // 4. Switch to Number Mode preserves board & selection
        vm.toggleMode(true)
        Thread.sleep(80)
        shadowOf(Looper.getMainLooper()).idle()

        val inNumberMode = vm.uiState.value
        assertEquals(afterPlace.board, inNumberMode.board)
        assertEquals(afterPlace.initialPuzzle, inNumberMode.initialPuzzle)
        assertEquals(emptyIdx2, inNumberMode.selectedCellIndex)

        // 5. Undo & Erase verification
        vm.undo()
        assertEquals(0, vm.uiState.value.board[emptyIdx1])
        vm.selectCell(emptyIdx1)
        vm.selectSymbolFromPalette(expectedVal1)
        assertEquals(expectedVal1, vm.uiState.value.board[emptyIdx1])
        vm.selectCell(emptyIdx1)
        vm.clearSelectedCell()
        assertEquals(0, vm.uiState.value.board[emptyIdx1])

        // 6. Request hint fills a cell
        val filledBeforeHint = vm.uiState.value.filledCount
        vm.requestHint()
        assertNotEquals(filledBeforeHint, vm.uiState.value.filledCount)

        store.clear()
    }

    @Test
    fun `game screen renders animal mode and switches to number mode cleanly`() {
        var isNum = false
        val state = GameUiState(
            isLoading = false,
            levelSpec = ProgressCatalog.levelById(1)!!, // 2x2
            board = listOf(1, 0, 2, 1),
            initialPuzzle = listOf(1, 0, 2, 1),
            solution = listOf(1, 2, 2, 1),
            fixedMask = listOf(true, false, true, true),
            selectedCellIndex = 1,
            isNumberMode = false
        )

        composeRule.setContent {
            ChiBiSudokuTheme {
                GameScreen(
                    uiState = state.copy(isNumberMode = isNum),
                    onSelectCell = {},
                    onSelectSymbol = {},
                    onUndo = {},
                    onErase = {},
                    onHint = {},
                    onCheck = {},
                    onToggleMode = { isNum = it },
                    onBack = {},
                    onVictory = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sudoku_board").assertIsDisplayed()
        composeRule.onNodeWithTag("mode_toggle_number").performClick()
        composeRule.waitForIdle()
        assertTrue(isNum)
    }
}
