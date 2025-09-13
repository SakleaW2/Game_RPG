enum class CellType(val symbol: Char) {
    EMPTY('░'),      // Пустая клетка
    WALL('♠'),       // Стена
    PLAYER('@'),     // Игрок
    ENEMY('#'),      // Враг
    TREASURE('$'),   // Сокровище
    EXIT('X'),       // Выход
    TRAP('░'),       // Ловушка
    HEAL('+'),       // Лечение
    BOSS('B')        // Босс
}