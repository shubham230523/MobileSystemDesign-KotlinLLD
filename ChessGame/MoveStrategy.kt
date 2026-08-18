interface MoveStrategy {
    fun getValidMoves(position: Position, board: Board): List<Position>
}

class SlidingMoveStrategy(val directions: List<Pair<Int, Int>>): MoveStrategy {
    override fun getValidMoves(position: Position, board: Board): List<Position> {
        val validMoves = mutableListOf<Position>()
        for((dr, dc) in directions) {
            var current = Position(position.row + dr, position.col + dc)
            while(current.isValid()) {
                val targetPrice = board.getPieceAt(current)
                if(targetPrice == null){
                    validMoves.add(current)
                } else {
                    // if enemy, we can capture, if frient we stop before 
                    if(targetPrice.color != board.getPieceAt(position)?.color) {
                        validMoves.add(current)
                    }
                    break
                }
                current = Position(current.row+dr, current.col+dc)
            }
        }
        return validMoves
    }
}