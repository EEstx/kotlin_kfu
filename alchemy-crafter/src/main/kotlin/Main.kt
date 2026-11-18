fun main() {
    val herb = Ingredient("Трава", Rarity.Common)
    val crystal = Ingredient("Кристалл", Rarity.Rare)
    val dust = Ingredient("Золотая пыль", Rarity.Legendary)
    val sword = Equipment("Меч", 100, 15, 2)
    val potion = Potion("Зелье здоровья", "Восстанавливает здоровье")
    val recipe = Recipe(mapOf(herb to 2, crystal to 1), potion)
    val inventory = Inventory()
    inventory += herb
    inventory += herb
    inventory += crystal
    inventory += sword
    inventory -= sword
    inventory -= sword
    println("В инвентаре: ${inventory.getItems().map { it.name }}")

    val table = CraftingTable()
    fun show(label: String, items: List<Item>) {
        val result = table.craft(items, recipe)
        println("$label: ${result?.name ?: "не получилось"}")
    }
    show("Успешный крафт", inventory.getItems())
    show("Мало травы", listOf(herb, crystal))
    show("Лишний ингредиент", listOf(herb, herb, crystal, dust))
    show("Положили меч", listOf(herb, herb, crystal, sword))
    show("Положили зелье", listOf(herb, herb, crystal, potion))
    show("Другой порядок", listOf(crystal, herb, herb))
    println("После попыток в инвентаре: ${inventory.getItems().map { it.name }}")
}
