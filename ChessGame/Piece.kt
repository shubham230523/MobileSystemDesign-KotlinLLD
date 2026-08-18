sealed class Piece(val color: Color, val type: PieceType) {
    // Returns a list of potential coordinates 
    // assuming an empty board
    abstract fun getPotentialMoves(position: Position): List<Position>
}

enum class Color { WHITE, BLACK }
enum class PieceType { PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING }