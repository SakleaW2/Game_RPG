data class Position(val x: Int, val y: Int) {
    fun move(dx: Int, dy: Int): Position = Position(x + dx, y + dy)
}