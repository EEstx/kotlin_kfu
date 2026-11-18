fun main() {
    val herb = Ingredient("Трава", Rarity.Common)
    val sameHerb = Ingredient("Трава", Rarity.Common)
    val crystal = Ingredient("Кристалл", Rarity.Rare)
    val potion = Potion("Зелье", "Лечение")
    val sword = Equipment("Меч", 10, 5, 0)
    val recipe = Recipe(mapOf(herb to 2, crystal to 1), potion)
    val table = CraftingTable()
    check(table.craft(listOf(herb, sameHerb, crystal), recipe) == potion)
    check(table.craft(listOf(crystal, herb, herb), recipe) == potion)
    check(table.craft(listOf(herb, crystal), recipe) == null)
    check(table.craft(listOf(herb, herb, herb, crystal), recipe) == null)
    check(table.craft(listOf(herb, herb, crystal, sword), recipe) == null)
    check(table.craft(listOf(herb, herb, crystal, potion), recipe) == null)
    check(table.craft(emptyList(), recipe) == null)
    check(runCatching { Recipe(emptyMap(), potion) }.isFailure)
    check(runCatching { Recipe(mapOf(herb to 0), potion) }.isFailure)
    check(runCatching { Recipe(mapOf(herb to -1), potion) }.isFailure)
    val inventory = Inventory()
    inventory += herb
    inventory += sameHerb
    val snapshot = inventory.getItems()
    inventory -= herb
    check(snapshot.size == 2 && inventory.getItems() == listOf(herb))
    inventory -= herb
    inventory -= herb
    check(inventory.getItems().isEmpty())
    inventory += herb
    inventory += herb
    inventory += crystal
    val before = inventory.getItems()
    table.craft(before, recipe)
    check(inventory.getItems() == before)
    println("Проверки крафтера пройдены")
}
