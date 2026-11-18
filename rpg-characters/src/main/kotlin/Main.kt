fun main() {
    val warrior = Warrior("Борис", 120)
    val mage = Mage("Мирон", 80)
    val paladin = Paladin("Павел", 100)
    val damage = warrior.attack(mage)
    println("Воин рассчитал урон $damage, здоровье мага пока ${mage.hp}")
    mage.takeDamage(damage)
    println("После применения урона у мага ${mage.hp} здоровья")
    warrior.takeDamage(paladin.attack(warrior))
    println("Паладин атаковал, у воина ${warrior.hp} здоровья")
    warrior.useSpecialAbility()
    mage.castSpell("Огненный шар")
    mage.useSpecialAbility()
    mage.mana = 20
    println("Заклинание при 20 маны: ${mage.castSpell("Лёд")}")
    mage.mana = 10
    println("Заклинание при 10 маны: ${mage.castSpell("Лёд")}")
    paladin.useSpecialAbility()
    paladin.target = warrior
    paladin.useSpecialAbility()
    println("У воина ${warrior.hp} здоровья, у паладина ${paladin.hp}")
    paladin.mana = 20
    paladin.useSpecialAbility()
    println("После неудачной способности: воин ${warrior.hp}, паладин ${paladin.hp}")
    mage.takeDamage(1000)
    println("После большого урона здоровье мага: ${mage.hp}")
}
