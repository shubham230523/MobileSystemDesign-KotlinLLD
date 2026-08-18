interface GameState {
    fun handleMove(move: Move, engine: GameEngine)
}

class ActiveTurn(val color: Color): GameState {
    override fun handleMove(move: Move, engine: GameEngine) {
        if(move.piece.color!=color){
            println("Its not your turn")
            return
        }
        if(engine.validateMove(move)){
            engine.executeMove(move)
            // Transition to the other colors turn
            engine.currentState = ActiveTurn(if(color == Color.WHITE) Color.BLACK else Color.WHITE)
        }
    }
}