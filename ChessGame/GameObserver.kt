interface GameObserver {
    fun onBoardChanged(newBoard: Board)
    fun onGameOver(result: GameResult)
}

enum class GameResult {
    WHITE_WINS, BLACK_WINS, DRAW, STALEMATE
}