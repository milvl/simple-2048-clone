package cz.zcu.mvlach.simple2048clone.game.logic

import java.lang.Exception
import kotlin.math.ln

/**
 * Enum with game states
 */
enum class GameSessionState {
    GAME_SESSION_IDLE, GAME_SESSION_END, GAME_SESSION_WIN
}

/**
 * Enum with possible directions
 */
enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

/**
 * Class representing the 2048 game.
 *
 * @param targetScore Target score to hit, on invalid value reverts to 2048
 */
class Game2048Session(targetScore: Int?, board: Array<Array<Int>>?) {
    companion object {
        const val SCORE_CAP: Int = 131072      // on 4x4 board, 131072 is the maximum score
        const val DEFAULT_TARGET_SCORE: Int = 2048
        const val EPSILON: Double = 1E-10
    }

    private val gameBoard: Array<Array<Int>>
    private val maxFilledCount: Int
    private val targetScore: Int
    private var gameStarted: Boolean = false
    private val isCustomGame: Boolean = (board != null)
    data class MoveResult(val prevI: Int, val prevJ: Int, val newI: Int, val newJ: Int)
    data class NewlyFormedTile(val i: Int, val j: Int, val value: Int)

    /**
     * Calcs log2().
     *
     * @param v Value
     * @return log2 of the value
     */
    private fun log2(v: Double): Double {
        return (ln(v) / ln(2.0))
    }

    /**
     * Checks if the target score is possible to score.
     *
     * @param targetScore Target score
     * @return True/False
     */
    private fun isPossibleTargetScore(targetScore: Int?): Boolean {
        if (targetScore == null)
            return false
        if (targetScore < 0)
            return false
        if (targetScore > SCORE_CAP)
            return false
        return log2(targetScore.toDouble()) % 1.0 < EPSILON
    }

    /**
     * Constructor
     */
    init {
        this.targetScore =
            if (isPossibleTargetScore(targetScore))
                targetScore!!
            else
                DEFAULT_TARGET_SCORE

        val defaultBoard = Array(4) { Array(4) { 0 } }      // fill 4x4 board with zeros
        gameBoard = board ?: defaultBoard       // if board is null, use default board
        maxFilledCount = gameBoard.size * gameBoard[0].size
    }

    /**
     * Returns a board deep copy
     *
     * @return The board copy
     */
    fun getGameCopy(): Game2048Session {
        val boardCopy: Array<Array<Int>> = Array(gameBoard.size) { Array(gameBoard[0].size) { 0 } }
        for (i in gameBoard.indices) {
            for (j in gameBoard[0].indices) {
                boardCopy[i][j] = gameBoard[i][j]
            }
        }

        val gameCopy: Game2048Session = Game2048Session(targetScore, boardCopy)
        gameCopy.startGame()

        return gameCopy
    }

    /**
     * Checks if the game is still playable when filled.
     *
     * @return True/False
     */
    private fun newMovePossible(): Boolean {
        val gameCopy = getGameCopy()

        if (gameCopy.newMove(Direction.UP).first.isNotEmpty()) {
            return true
        }
        if (gameCopy.newMove(Direction.DOWN).first.isNotEmpty()) {
            return true
        }
        if (gameCopy.newMove(Direction.LEFT).first.isNotEmpty()) {
            return true
        }
        if (gameCopy.newMove(Direction.RIGHT).first.isNotEmpty()) {
            return true
        }

        return false
    }

    /**
     * Formats a value of a node.
     *
     * @property value the value of a node.
     * @return Formated node with value
     */
    private fun formatToNode(value: Int): String {
        if (value == 0)
            return "    "
        else {
            val valueStr: String = value.toString()
            when (valueStr.length) {
                1 -> return "  %d ".format(value)
                2 -> return " %d ".format(value)
                3 -> return " %d".format(value)
                4 -> return valueStr
            }
            return "NULL"
        }
    }

    /**
     * Checks the game status.
     *
     * @return GameState state of the game
     */
    fun checkBoard(): GameSessionState {
        if (!gameStarted)
            throw Exception("Game have not started.")
        var filledCount = 0
        for (row in gameBoard) {
            for (nodeVal in row) {
                if (nodeVal != 0)
                    filledCount++
                if (nodeVal == targetScore) {
                    return GameSessionState.GAME_SESSION_WIN
                }
            }
        }

        // possible game end
        if (maxFilledCount == filledCount) {
            return if (newMovePossible()) GameSessionState.GAME_SESSION_IDLE else GameSessionState.GAME_SESSION_END
        } else {
            return GameSessionState.GAME_SESSION_IDLE
        }
    }

    /**
     * Checks if indices are inbounds
     *
     * @param i Index x
     * @param j index y
     * @return True/False
     */
    private fun isInBounds(i: Int, j: Int): Boolean {
        return i >= 0 && i < gameBoard.size && j >= 0 && j < gameBoard[i].size
    }

    /**
     * Checks if node is empty
     *
     * @param i i
     * @param j j
     * @return True/False
     */
    private fun isTileEmpty(i: Int, j: Int): Boolean {
        return (gameBoard[i][j] == 0)
    }

    /**
     * Adds a random tile (2 or 4) to an empty spot on the board.
     * Returns the new tile if added, null otherwise.
     */
    private fun addRandomTile(): NewlyFormedTile? {
        var newTile: NewlyFormedTile? = null
        val emptyPositions = mutableListOf<Pair<Int, Int>>()

        for (i in gameBoard.indices) {
            for (j in gameBoard[i].indices) {
                if (isTileEmpty(i, j)) {
                    emptyPositions.add(i to j)
                }
            }
        }

        if (emptyPositions.isNotEmpty()) {
            val (i, j) = emptyPositions.random()
            gameBoard[i][j] = if ((0..10).random() < 9) 2 else 4 // 90% chance of 2, 10% chance of 4
            newTile = NewlyFormedTile(i, j, gameBoard[i][j])
        }

        return newTile
    }

    /**
     * Updates a tile in the specified direction.
     * Starts at [i] and [j] and moves in the direction of [iInc] and [jInc].
     * If there can be a cascade of moves and merges, this method will perform them.
     * (e.g. 2 2 2 2 -> 0 0 0 8)
     * Returns a list of move results and a list of new merged tiles.
     */
    private fun updateTile(i: Int, j: Int, iInc: Int, jInc: Int): Pair<MutableList<MoveResult>, MutableList<NewlyFormedTile>> {
        var lastFoundNumI: Int = i
        var lastFoundNumJ: Int = j
        var nextI: Int = i - iInc
        var nextJ: Int = j - jInc
        var moved: Boolean = false
        var merged: Boolean = false
        val moveResults: MutableList<MoveResult> = mutableListOf()
        val mergedTiles: MutableList<NewlyFormedTile> = mutableListOf()
        val tilesToMove: MutableList<Pair<Int, Int>> = mutableListOf()

        while (isInBounds(nextI, nextJ)) {
            // only moving it to the next tile
            if (isTileEmpty(nextI, nextJ)) {
                gameBoard[nextI][nextJ] = gameBoard[lastFoundNumI][lastFoundNumJ]
                gameBoard[lastFoundNumI][lastFoundNumJ] = 0
                lastFoundNumI = nextI
                lastFoundNumJ = nextJ
                moved = true
            }
            // possible collision
            else {
                // same number values, handle merge and try to cascade it further
                if (gameBoard[nextI][nextJ] == gameBoard[lastFoundNumI][lastFoundNumJ]) {
                    gameBoard[lastFoundNumI][lastFoundNumJ] = 0
                    gameBoard[nextI][nextJ] *= 2
                    lastFoundNumI = nextI
                    lastFoundNumJ = nextJ
                    moved = true
                    merged = true
                    tilesToMove.add(Pair(nextI, nextJ))
                }
                // different number values
                else {
                    break
                }
            }

            nextI -= iInc
            nextJ -= jInc
        }

        if (moved) {
            if (merged) {
                for (tile in tilesToMove) {
                    if (tile.first != lastFoundNumI || tile.second != lastFoundNumJ) {
                        moveResults.add(
                            MoveResult(
                                tile.first,
                                tile.second,
                                lastFoundNumI,
                                lastFoundNumJ
                            )
                        )
                    }
                }
                mergedTiles.add(NewlyFormedTile(lastFoundNumI, lastFoundNumJ, gameBoard[lastFoundNumI][lastFoundNumJ]))
            }

            moveResults.add(
                MoveResult(
                    i,
                    j,
                    lastFoundNumI,
                    lastFoundNumJ
                )
            )
        }

        return Pair(moveResults, mergedTiles)
    }

    /**
     * Processes intermediate move results to generate the final results of a move.
     * This method maps the original and final positions of tiles after a move has been made,
     * considering all intermediate steps and merging. Some tiles may have been moved/merged to a
     * different position and then moved/merged again, so this method ensures that the information
     * about the initial position of tiles and their final position after all moves and merges are
     * captured correctly.
     *
     * @param moveResults Mutable list of move results capturing intermediate movements of tiles.
     * @param newlyFormedTiles Mutable list of newly formed tiles capturing any new tiles formed from merges.
     * @return Pair of lists containing the final move results and newly formed tiles after processing.
     */
    private fun extractResults(moveResults: MutableList<MoveResult>, newlyFormedTiles: MutableList<NewlyFormedTile>): Pair<List<MoveResult>, List<NewlyFormedTile>> {
        // map to keep track of the original and latest positions of tiles
        val moveResultsLookupMap = mutableMapOf<Pair<Int, Int>, Pair<Int, Int>>()
        // populate the lookup map with initial positions of the tiles
        for (moveResult in moveResults) {
            moveResultsLookupMap[Pair(moveResult.prevI, moveResult.prevJ)] = Pair(moveResult.prevI, moveResult.prevJ)
        }

        // map to hold the final movements and positions of tiles after all possible merges and moves
        val moveResultsMap = mutableMapOf<Pair<Int, Int>, Pair<Int, Int>>()
        // map to hold the final positions and values of newly merged tiles
        val newlyFormedTilesMap = mutableMapOf<Pair<Int, Int>, Int>()

        // process each move result to update the map with the final position of tiles
        for (moveResult in moveResults) {
            val currentTile = moveResultsLookupMap[Pair(moveResult.prevI, moveResult.prevJ)]!!
            val newTile = Pair(moveResult.newI, moveResult.newJ)
            moveResultsMap[currentTile] = newTile
            // update the lookup map so that new position maps back to the original tile
            moveResultsLookupMap[newTile] = currentTile
        }

        // process newly formed tiles to update the map with their final values
        for (newlyFormedTile in newlyFormedTiles) {
            newlyFormedTilesMap[Pair(newlyFormedTile.i, newlyFormedTile.j)] = newlyFormedTile.value
        }

        // create lists to store the processed results
        val newMoveResults = mutableListOf<MoveResult>()
        val newNewlyFormedTiles = mutableListOf<NewlyFormedTile>()

        // populate the final results lists using the updated maps
        for (moveResult in moveResultsMap) {
            newMoveResults.add(MoveResult(moveResult.key.first, moveResult.key.second, moveResult.value.first, moveResult.value.second))
        }

        for (newlyFormedTile in newlyFormedTilesMap) {
            newNewlyFormedTiles.add(NewlyFormedTile(newlyFormedTile.key.first, newlyFormedTile.key.second, newlyFormedTile.value))
        }

        // return the final lists containing the move results and newly formed tiles
        return Pair(newMoveResults, newNewlyFormedTiles)
    }

    /**
     * Attempts to make a move in the [d] direction.
     * Returns a list of move results and a list of newly formed tiles.
     */
    fun newMove(d: Direction): Pair<List<MoveResult>, List<NewlyFormedTile>> {
        if (!gameStarted)
            throw Exception("Game has not started.")

        var iInc = 0
        var jInc = 0
        var rowIndex = 0
        var colIndex = 0
        var rowInc = 0
        var colInc = 0
        var boardChanged = false
        val moveResults = mutableListOf<MoveResult>()
        val newlyFormedTiles = mutableListOf<NewlyFormedTile>()

        // always start from the first possible movable tile in the direction
        // try to move it in the direction, then move to the next tile
        // this ensures correct merging of tiles
        when (d) {
            Direction.UP -> {
                iInc = 1
                colInc = 1
            }
            Direction.DOWN -> {
                iInc = -1
                rowIndex = gameBoard.size - 1
                colInc = 1
            }
            Direction.LEFT -> {
                jInc = 1
                rowInc = 1
            }
            Direction.RIGHT -> {
                jInc = -1
                colIndex = gameBoard[0].size - 1
                rowInc = 1
            }
        }

        while (isInBounds(rowIndex, colIndex)) {
            var iterI = rowIndex
            var iterJ = colIndex
            while (isInBounds(iterI, iterJ)) {
                if (!isTileEmpty(iterI, iterJ)) {
                    val (moveRes, mergedTile) = updateTile(iterI, iterJ, iInc, jInc)
                    if (moveRes.isNotEmpty()) {
                        boardChanged = true
                        moveResults.addAll(moveRes)
                    }
                    if (mergedTile.isNotEmpty()) {
                        newlyFormedTiles.addAll(mergedTile)
                    }
                }
                iterI += iInc
                iterJ += jInc
            }
            rowIndex += rowInc
            colIndex += colInc
        }

        // add a random tile if the board has changed (player made a correct move)
        val newTile = if (boardChanged) addRandomTile() else null
        newTile?.let { newlyFormedTiles.add(it) }

        return extractResults(moveResults, newlyFormedTiles)
    }

    /**
     * Starts the game (adds first two tiles)
     *
     * @return List of newly formed tiles
     */
    fun startGame(): NewlyFormedTile? {
        var newTile: NewlyFormedTile? = null
        if (!isCustomGame)
            for (i in 0..1) {
                newTile = addRandomTile()
                if (newTile == null) {
                    throw Exception("Game board is full.")
                }
            }
        gameStarted = true

        return newTile
    }

    /**
     * Returns the game board.
     *
     * @return The game board
     */
    fun getGameBoard(): Array<Array<Int>> {
        return gameBoard
    }

    /**
     * Prints the board.
     */
    fun debugPrintBoard(): String {
        var res: String = ""
        for (row in gameBoard) {
            res = res.plus("|")
            for (value in row) {
                var node: String = "|"
                val nodeVal: String = formatToNode(value)
                node += nodeVal
                node += "|"
                res = res.plus(node)
            }
            res = res.plus("|")
            res = res.plus("\n")
            res = res.plus("\n")
        }
        println(res)

        return res
    }
}