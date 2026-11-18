import kotlin.random.Random

interface Attacker {
    val baseDamage: Int
    fun attack(target: Hero): Int
}

interface Spellcaster {
    var mana: Int
    fun castSpell(spellName: String): Boolean
}

abstract class Hero(val name: String, hp: Int) {
    var hp: Int = hp
        set(value) {
            require(value >= 0) { "Здоровье не может быть отрицательным" }
            field = value
        }

    init {
        require(hp >= 0) { "Начальное здоровье не может быть отрицательным" }
    }

    abstract fun useSpecialAbility()

    fun takeDamage(damage: Int) {
        require(damage >= 0) { "Урон не может быть отрицательным" }
        hp = (hp - damage).coerceAtLeast(0)
    }
}

class Warrior(name: String, hp: Int, private val random: Random = Random.Default) : Hero(name, hp), Attacker {
    override val baseDamage = 20

    override fun attack(target: Hero): Int {
        return if (random.nextInt(100) < 20) baseDamage * 2 else baseDamage
    }

    override fun useSpecialAbility() {
        println("$name активирует ярость")
    }
}

class Mage(name: String, hp: Int) : Hero(name, hp), Spellcaster {
    override var mana = 100

    override fun castSpell(spellName: String): Boolean {
        if (mana > 20) {
            mana -= 20
            println("$name применяет $spellName, мана: $mana")
            return true
        }
        println("$name: не хватает маны для $spellName")
        return false
    }

    override fun useSpecialAbility() {
        mana += 50
        println("$name восстанавливает 50 маны, теперь $mana")
    }
}

class Paladin(name: String, hp: Int) : Hero(name, hp), Attacker, Spellcaster {
    override val baseDamage = 15
    override var mana = 100
    var target: Hero? = null

    override fun attack(target: Hero): Int = baseDamage

    override fun castSpell(spellName: String): Boolean {
        if (mana > 20) {
            mana -= 20
            println("$name применяет $spellName, мана: $mana")
            return true
        }
        println("$name: не хватает маны для $spellName")
        return false
    }

    override fun useSpecialAbility() {
        val enemy = target
        if (enemy == null) {
            println("$name: сначала нужна цель")
            return
        }
        if (castSpell("Священный удар")) {
            enemy.takeDamage(attack(enemy))
            hp += 30
            println("$name наносит $baseDamage урона и восстанавливает 30 здоровья")
        }
    }
}
