import kotlin.random.Random

private class FixedRandom(private val roll: Int) : Random() {
    override fun nextBits(bitCount: Int): Int = 0
    override fun nextInt(until: Int): Int = roll
}

fun main() {
    val target = Mage("Цель", 100)
    for (roll in listOf(0, 19, 20, 99)) {
        val warrior = Warrior("Воин", 100, FixedRandom(roll))
        val expected = if (roll < 20) 40 else 20
        check(warrior.attack(target) == expected)
        check(target.hp == 100)
        warrior.useSpecialAbility()
        check(warrior.attack(target) == expected)
    }
    target.takeDamage(30)
    check(target.hp == 70)
    target.takeDamage(Int.MAX_VALUE)
    check(target.hp == 0)
    check(runCatching { target.takeDamage(-1) }.isFailure)
    check(runCatching { Warrior("Ошибка", -1) }.isFailure)
    val mage = Mage("Маг", 80)
    check(mage.mana == 100)
    check(mage.castSpell("Огонь") && mage.mana == 80)
    mage.useSpecialAbility()
    check(mage.mana == 130)
    for (mana in listOf(20, 10, 0)) {
        mage.mana = mana
        check(!mage.castSpell("Огонь") && mage.mana == mana)
    }
    mage.mana = 21
    check(mage.castSpell("Огонь") && mage.mana == 1)
    val paladin = Paladin("Паладин", 100)
    check(paladin.attack(target) == 15 && target.hp == 0)
    paladin.useSpecialAbility()
    check(paladin.hp == 100 && paladin.mana == 100)
    val enemy = Warrior("Враг", 100)
    paladin.target = enemy
    paladin.useSpecialAbility()
    check(enemy.hp == 85 && paladin.hp == 130 && paladin.mana == 80)
    for (mana in listOf(20, 0)) {
        paladin.mana = mana
        paladin.useSpecialAbility()
        check(enemy.hp == 85 && paladin.hp == 130 && paladin.mana == mana)
    }
    paladin.mana = 21
    check(paladin.castSpell("Свет") && paladin.mana == 1)
    println("Проверки персонажей пройдены")
}
