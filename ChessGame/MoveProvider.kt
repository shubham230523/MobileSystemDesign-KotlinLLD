interface MoveProvider {
    fun nextMove(board: Board, color: Color): Move
}

class HumanPlayer(private val inputSource: () -> Move): MoveProvider {
    override fun nextMove(board: Board, color: Color): Move = inputSource()
}

class SimpleAIPlayer: MoveProvider {
    override fun nextMove(board: Board, color: Color): Move {
        // AI logic: For now, just pick a random valid move 
        return StandardMove(Position(1, 0), Position(2, 0))
    }
}