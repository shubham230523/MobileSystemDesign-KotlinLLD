data class Position(val row: Int, val col: Int) {
    fun isValid(): Boolean = row in 0..7 && col in 0..7
}

class Board(
    private val pieces: Map<Position, Piece>
    val state: BoardState = BoardState()
){
    fun getPieceAt(position: Position): Piece? = pieces[position]

    // Returns a new board instance with the piece moved 
    fun movePiece(from: Position, to: Position){
        val updatedMap = pieces.toMutableMap()
        val piece = updatedMap.remove(from) ?: return this
        updatedMap[to] = piece
        return Board(updatedMap)
    }
}

data class BoardState(
    val whiteCanCastleKingside: Boolean = true, 
    val whiteCanCastleQueenside: Boolean = true, 
    val blackCanCastleKingside: Boolean = true, 
    val blackCanCastleQueenside: Boolean = true, 
    val enPassantTarget: Position? = null
)