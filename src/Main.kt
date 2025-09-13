var currentLevel = 1

fun main() {
    println("=== ИГРА: ПОИСК ВЫХОДА ===")
    println("Создаем поле 50x10...")

    val player = Player(100, 10.0, 1, 0.0)
    var gameWon = false

    while (currentLevel <= 5 && player.hp > 0) {
        println("Статистика игрока перед уровнем:")
        player.showStatus()
        println()

        val game = GameField(50, 10, currentLevel, player)
        val bossDefeated = game.startGame()

        if (player.hp <= 0) {
            println("Итог: Уровень ${player.level}, Золото: ${player.gold}, Очки: ${player.score}")
            break
        }

        if (bossDefeated) {
            gameWon = true
            println("ПОЗДРАВЛЯЕМ! Вы победили босса и прошли все 5 уровней!")
            println("ФИНАЛЬНЫЙ СЧЕТ: ${player.score} очков!")
            println("Золото: ${player.gold} | Уровень: ${player.level}")
            break
        }

        if (currentLevel < 5) {
            println("Переходим на следующий уровень...")
            println("Текущая статистика:")
            player.showStatus()
            Thread.sleep(2000)
        }

        currentLevel++
    }

    if (!gameWon && currentLevel > 5) {
        println("Поздравляем! Вы прошли все 5 уровней!")
        println("ФИНАЛЬНЫЙ СЧЕТ: ${player.score} очков!")
        println("Уровень: ${player.level}")
    }
    println("Спасибо за игру!")
}