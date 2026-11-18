fun main() {
    val zero = Matrix(2, 3)
    zero[0, 1] = 5.0
    println("Нулевая матрица после изменения:\n$zero\nЭлемент [0, 1]: ${zero[0, 1]}")
    val a = SquareMatrix(arrayOf(doubleArrayOf(4.0, 7.0), doubleArrayOf(2.0, 6.0)))
    val b = Matrix(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0)))
    println("Матрица A:\n$a\nМатрица B:\n$b")
    println("Сумма:\n${a + b}\nРазность:\n${a - b}\nПроизведение:\n${a * b}")
    println("A * 2:\n${a * 2.0}\n2 * A:\n${2.0 * a}")
    println("Случайная матрица:\n${Matrix(2, 3, -2.0, 2.0)}")
    println("Нулевая квадратная:\n${SquareMatrix(2)}\nСлучайная квадратная:\n${SquareMatrix(2, 0.0, 5.0)}")
    println("Определитель A: ${a.determinant()}\nОбратная:\n${a.inverse()}\nA * обратная:\n${a * a.inverse()}")
    val row = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0)))
    val column = Matrix(arrayOf(doubleArrayOf(4.0), doubleArrayOf(5.0), doubleArrayOf(6.0)))
    println("Прямоугольное умножение:\n${row * column}")
    try { a + zero } catch (e: IllegalArgumentException) { println(e.message) }
    try {
        SquareMatrix(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(2.0, 4.0))).inverse()
    } catch (e: IllegalArgumentException) { println(e.message) }
}
