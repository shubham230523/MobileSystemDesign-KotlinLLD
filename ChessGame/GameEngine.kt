class GameEngine(
    val board: Board, 
    private val whitePlayer: MoveProvider, 
    private val blackPlayer: MoveProvider
){
    private val observers = mutableListOf<GameObserver>()

    fun addObserver(observer: GameObserver){
        observers.add(observer)
    }

    fun removeObserver(observer: GameObserver){
        observers.remove(observer)
    }

    private fun notifyBoardChanged() {
        observers.forEach { it.onBoardChanged(board) }
    }

    val turn: Color = Color.WHITE

    fun playTurn() {
        val currentPlayer = if(turn == Color.WHITE) whitePlayer else blackPlayer
        val move = currentPlayer.nextMove(board, turn)

        if(isValidMove(move)) {
            board = move.execute(board)
            turn = if(turn == Color.WHITE) Color.BLACK else Color.WHITE
        }
    }

    var currentState: GameState = ActiveTurn(Color.WHITE)
    private val moveHistory = mutableListOf<Move>()

    fun validateMove(move: Move): Boolean  {
        // 1. check pseudo-legal moves from Piece logic 
        // 2. Simulate board to ensure king isn't in check
        return true
    }

    fun executeMove(move: Move){
        board = move.execute(board)
        moveHistory.add(move)
    }
}