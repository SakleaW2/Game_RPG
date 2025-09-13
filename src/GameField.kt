import kotlin.random.Random

class GameField(val width: Int, val height: Int, val levelNumber: Int, val player: Player) {
    private val grid = Array(width) { Array(height) { CellType.EMPTY } }
    private var exitPosition: Position = Position(0, 0)
    private var bossPositions: List<Position> = emptyList()
    init {
        createField()
        placeExit()
        createPaths()
        placePlayer()

        if (levelNumber == 5) {
            placeBoss()
        }
    }
    fun createField() {
        for (y in 0 until height) {
            for (x in 0 until width) {
                val random = Random.nextInt(100)
                grid[x][y] = when {
                    random < 60 -> CellType.EMPTY    // 60% пустых клеток
                    random < 75 -> CellType.WALL     // 15% стен
                    random < 80 -> CellType.ENEMY    // 5% врагов
                    random < 85 -> CellType.TREASURE // 5% сокровищ
                    random < 90 -> CellType.TRAP     // 5% ловушек
                    random < 95 -> CellType.HEAL     // 5% лечения
                    else -> CellType.EMPTY
                }
            }
        }
    }

    private fun placeExit() {
        val x = Random.nextInt(2, width - 2)
        val y = Random.nextInt(2, height - 2)
        exitPosition = Position(x, y)
        grid[x][y] = CellType.EXIT
    }

    private fun placeBoss() {
        val bossX = Random.nextInt(2, width - 3)
        val bossY = Random.nextInt(2, height - 3)

        bossPositions = listOf(
            Position(bossX, bossY),
            Position(bossX + 1, bossY),
            Position(bossX, bossY + 1),
            Position(bossX + 1, bossY + 1)
        )

        bossPositions.forEach { pos ->
            if (pos.x in 0 until width && pos.y in 0 until height) {
                grid[pos.x][pos.y] = CellType.BOSS
            }
        }

        println("ВНИМАНИЕ: На этом уровне появился босс размером 2x2!")
        println("Победите босса, чтобы завершить игру!")
        Thread.sleep(3000)
    }

    private fun placePlayer() {
        var x: Int
        var y: Int

        do {
            x = Random.nextInt(2, width - 2)
            y = Random.nextInt(2, height - 2)
        } while (levelNumber == 5 && isBossPosition(Position(x, y)))

        player.position = Position(x, y)
        grid[x][y] = CellType.PLAYER
    }

    private fun isBossPosition(position: Position): Boolean {
        return bossPositions.any { it.x == position.x && it.y == position.y }
    }

    private fun createPaths() {
        val corners = listOf(
            Position(0, 0),
            Position(width - 1, 0),
            Position(0, height - 1),
            Position(width - 1, height - 1)
        )

        corners.forEach { corner ->
            val path = makePath(corner, exitPosition)
            path.forEach { pos ->
                if (grid[pos.x][pos.y] == CellType.WALL) {
                    grid[pos.x][pos.y] = CellType.EMPTY
                }
            }
        }
    }

    private fun makePath(start: Position, end: Position): List<Position> {
        val path = mutableListOf<Position>()
        var current = start.copy()

        while (current != end) {
            val dx = when {
                current.x < end.x -> 1
                current.x > end.x -> -1
                else -> 0
            }

            val dy = when {
                current.y < end.y -> 1
                current.y > end.y -> -1
                else -> 0
            }

            if (dx != 0 && Random.nextBoolean()) {
                current = current.move(dx, 0)
            } else if (dy != 0) {
                current = current.move(0, dy)
            }

            if (current.x in 0 until width && current.y in 0 until height) {
                path.add(current)
            }


            if (path.size > width * height) break
        }

        return path
    }


    private fun clearScreen() {
        repeat(50) { println() }
    }


    fun show() {
        clearScreen()
        println("=== УРОВЕНЬ $currentLevel ===")
        println("╔${"═".repeat(width)}╗")
        for (y in 0 until height) {
            print("║")
            for (x in 0 until width) {
                print(grid[x][y].symbol)
            }
            println("║")
        }
        println("╚${"═".repeat(width)}╝")

        player.showStatus()
        println("\nЛегенда:")
        println("@ - вы | █ - стена | # - враг | $ - сокровище")
        println("X - выход | * - ловушка | + - лечение")
        if (levelNumber == 5) {
            println("B - БОСС (2x2 клетки) - победите для завершения игры!")
        }
        println("\nУправление: WASD - движение, Q - выход")
    }


    private fun fightBoss(): Boolean {
        println("БОЙ С ФИНАЛЬНЫМ БОССОМ!")
        println("Дракон атакует мощным ударом!")

        val bossDamage = Random.nextInt(80, 120)
        player.takeDamage(bossDamage)
        println("Дракон нанес вам $bossDamage урона!")

        if (player.hp <= 0) {
            println("Вы проиграли бой с драконом!")
            return false
        }


        val playerDamage = (player.attack * Random.nextDouble(0.8, 1.2)).toInt()
        println("Вы атакуете дракона и наносите $playerDamage урона!")

        Thread.sleep(2000)


        if (playerDamage > 35.0) {
            println("ПОБЕДА! Вы победили дракона!")
            player.addScore(500)
            player.gold += 100
            player.gainExp(50.0)
            return true
        } else {
            println("Дракон все еще жив! Продолжайте сражаться!")
            return false
        }
    }


    private fun movePlayer(dx: Int, dy: Int): Boolean {
        val newX = player.position.x + dx
        val newY = player.position.y + dy


        if (newX !in 0 until width || newY !in 0 until height) {
            return false
        }

        val cell = grid[newX][newY]


        if (cell == CellType.WALL) {
            return false
        }


        when (cell) {
            CellType.ENEMY -> {
                val randomEnemy = enumValues<EnemyType>().random()
                println("Бой с $randomEnemy!")
                val damage = Random.nextInt(10, 21)
                player.takeDamage(damage * levelNumber)
                player.gainExp(Random.nextDouble(10.0, 50.0)-player.level*5)
                player.gold += Random.nextInt(5, 15)
                player.addScore(10)
                println("Получено ${damage * levelNumber} урона")
                Thread.sleep(1500)
            }
            CellType.TREASURE -> {
                println("Нашли сокровище!")
                val treasureGold = Random.nextInt(20, 50)
                player.gold += treasureGold
                player.gainExp(25.0)
                player.addScore(treasureGold * levelNumber)
                Thread.sleep(1500)
            }
            CellType.TRAP -> {
                println("Ловушка!")
                val damage = Random.nextInt(15, 26)
                player.takeDamage(damage * levelNumber)
                println("Получено ${damage * levelNumber} урона")
                Thread.sleep(1500)
            }
            CellType.HEAL -> {
                println("Лекарственные травы!")
                val heal = Random.nextInt(20, 40)
                player.heal(heal * player.level)
                player.addScore(5)
                println("Восстановлено ${heal * player.level} здоровья")
                Thread.sleep(1500)
            }
            CellType.BOSS -> {
                println("СТОП! Вы встретили Дракона!")
                val bossDefeated = fightBoss()
                Thread.sleep(2000)
                return bossDefeated
            }
            CellType.EXIT -> {
                if (levelNumber == 5) {
                    println("На 5 уровне нужно победить Дракона, а не искать выход!")
                    Thread.sleep(1500)
                    return false
                }
                println("Вы нашли выход! Переходим на следующий уровень...")
                player.gainExp(player.gold.toDouble())
                player.gold = 0
                player.addScore(100)
                Thread.sleep(2000)
                return true
            }
            else -> {}
        }

        grid[player.position.x][player.position.y] = CellType.EMPTY
        player.position = Position(newX, newY)
        grid[newX][newY] = CellType.PLAYER
        return false
    }

    fun startGame(): Boolean {
        var needNextLevel = false
        var bossDefeated = false

        while (player.hp > 0) {
            show()

            print("Куда идем? (WASD): ")
            val input = readlnOrNull()?.uppercase() ?: ""

            when (input) {
                "W" -> needNextLevel = movePlayer(0, -1)
                "S" -> needNextLevel = movePlayer(0, 1)
                "A" -> needNextLevel = movePlayer(-1, 0)
                "D" -> needNextLevel = movePlayer(1, 0)
                "Q" -> {
                    println("Выход из игры")
                    break
                }
                else -> println("Неверная команда! Используйте W, A, S, D")
            }

            if (needNextLevel) {
                bossDefeated = (levelNumber == 5)
                break
            }

            if (player.hp <= 0) {
                println("Игра окончена! Вы проиграли.")
            }
        }
        return bossDefeated
    }
}