import kotlin.math.abs

fun main() {
    val data = arrayOf(doubleArrayOf(4.0, 7.0), doubleArrayOf(2.0, 6.0))
    val a = SquareMatrix(data)
    data[0][0] = 99.0
    check(a[0, 0] == 4.0)
    check(abs(a.determinant() - 10.0) < 1e-9)
    val inverse = a.inverse()
    val expected = arrayOf(doubleArrayOf(0.6, -0.7), doubleArrayOf(-0.2, 0.4))
    val product = a * inverse
    for (i in 0..1) for (j in 0..1) {
        check(abs(inverse[i, j] - expected[i][j]) < 1e-9)
        check(abs(product[i, j] - if (i == j) 1.0 else 0.0) < 1e-9)
    }
    check(a[0, 0] == 4.0 && a[1, 1] == 6.0)
    check((a + a)[0, 1] == 14.0 && (a - a)[1, 0] == 0.0)
    check((a * 2.0)[0, 0] == 8.0 && (2.0 * a)[1, 1] == 12.0)
    val left = Matrix(arrayOf(doubleArrayOf(1.0, 2.0, 3.0), doubleArrayOf(4.0, 5.0, 6.0)))
    val right = Matrix(arrayOf(doubleArrayOf(7.0, 8.0), doubleArrayOf(9.0, 10.0), doubleArrayOf(11.0, 12.0)))
    val rect = left * right
    check(rect[0, 0] == 58.0 && rect[0, 1] == 64.0 && rect[1, 0] == 139.0 && rect[1, 1] == 154.0)
    check(runCatching { a + left }.isFailure)
    check(runCatching { a - left }.isFailure)
    check(runCatching { left * a }.isFailure)
    val singular = SquareMatrix(arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(2.0, 4.0)))
    check(singular.determinant() == 0.0 && runCatching { singular.inverse() }.isFailure)
    val single = SquareMatrix(arrayOf(doubleArrayOf(4.0)))
    check(single.determinant() == 4.0 && single.inverse()[0, 0] == 0.25)
    val swap = SquareMatrix(arrayOf(doubleArrayOf(0.0, 1.0), doubleArrayOf(2.0, 3.0)))
    check(swap.determinant() == -2.0)
    check(abs((swap * swap.inverse())[0, 0] - 1.0) < 1e-9)
    check(runCatching { Matrix(0, 2) }.isFailure)
    check(runCatching { Matrix(emptyArray()) }.isFailure)
    check(runCatching { Matrix(arrayOf(doubleArrayOf(1.0), doubleArrayOf())) }.isFailure)
    check(runCatching { SquareMatrix( arrayOf(doubleArrayOf(1.0, 2.0))) }.isFailure)
    check(runCatching { Matrix(2, 2, 1.0, 1.0) }.isFailure)
    check(runCatching { Matrix(2, 2, 0.0, Double.NaN) }.isFailure)
    val random = Matrix(5, 7, -3.0, 4.0)
    for (i in 0 until random.rows) for (j in 0 until random.cols) check(random[i, j] >= -3.0 && random[i, j] < 4.0)
    println("Проверки матриц пройдены")
}
