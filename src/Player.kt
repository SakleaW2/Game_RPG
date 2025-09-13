class Player(var maxHp: Int, var attack: Double, var level: Int, var exp: Double) {
    var position: Position = Position(0, 0)
    var gold: Int = 0
    var score: Int = 0
    var hp: Int = maxHp
    fun takeDamage(damage: Int) {
        hp -= damage
        if (hp < 0) hp = 0
    }

    fun heal(amount: Int) {
        if (hp < maxHp){
        hp += amount
        }
        if(hp>maxHp){
            hp = maxHp
        }
    }

    fun gainExp(amount: Double) {
        exp += amount
        if (exp >= 100) {
            level++
            exp = 0.0
            maxHp += 40
            hp = maxHp
            attack += 5.0
            println("Уровень повышен! Теперь у вас $level уровень!")
        }
    }

    fun addScore(points: Int) {
        score += points
        println("+$points очков! Всего очков: $score")
    }

    fun showStatus() {
        println("Здоровье: $hp/$maxHp | Атака: $attack | Уровень: $level")
        println("Опыт: ${"%.1f".format(exp)}% | Золото: $gold | Очки: $score")
    }
}