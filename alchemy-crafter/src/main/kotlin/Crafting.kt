sealed class Item(open val name: String)

enum class Rarity { Common, Rare, Legendary }

data class Ingredient(override val name: String, val rarity: Rarity) : Item(name)

data class Equipment(
    override val name: String,
    val durability: Int,
    val attack: Int,
    val defense: Int
) : Item(name)

data class Potion(override val name: String, val effect: String) : Item(name)

data class Recipe(val ingredients: Map<Ingredient, Int>, val result: Item) {
    init {
        require(ingredients.isNotEmpty()) { "В рецепте нужен хотя бы один ингредиент" }
        require(ingredients.values.all { it > 0 }) { "Количество ингредиентов должно быть положительным" }
    }
}

class Inventory {
    private val items = mutableListOf<Item>()

    operator fun plusAssign(item: Item) {
        items.add(item)
    }

    operator fun minusAssign(item: Item) {
        items.remove(item)
    }

    fun getItems(): List<Item> = items.toList()
}

class CraftingTable {
    fun craft(ingredients: List<Item>, recipe: Recipe): Item? {
        val counts = mutableMapOf<Ingredient, Int>()
        for (item in ingredients) {
            if (item !is Ingredient) return null
            counts[item] = (counts[item] ?: 0) + 1
        }
        return if (counts == recipe.ingredients) recipe.result else null
    }
}
