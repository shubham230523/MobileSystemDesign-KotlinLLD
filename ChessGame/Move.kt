interface Move {
    val from: Position, 
    val to: Position, 
    val execute(board: Board): Board
    val undo(board: Board): Board
}

class StandardMove(
    override val from: Position, 
    override val to: Position, 
    val piece: Piece 
): Move {
    override fun execute(board: Board): Board = board.movePiece(from, to)
    
    // for undo we would need to track if a piece was captured at "to"
    override fun undo(board: Board): Board {
        // Implementation logic to restore previous state
        return board
    }
}

class KingMove(
    override val from: Position, 
    override val to: Position
): Move {
    override fun execute(board: Board): Board {
        // when the king moves, we create a new state where castling is false
        val isWhite = board.getPieceAt(from)?.color == Color.WHITE
        val newState = if(!isWhite){
            board.state.copy(whiteCanCastleKingside = false, whiteCanCastleQueenside = false)
        } else {
            board.state.copy(blackCanCastleKingside = false, blackCanCastleQueenside = false)
        }
        return board.updateBoard(from, to, newState)
    }
}