import kotlin.math.abs
import kotlin.random.Random

open class Matrix(data: Array<DoubleArray>) {
    val rows: Int = data.size
    val cols: Int
    private val values: Array<DoubleArray>

    init {
        require(rows > 0 && data[0].isNotEmpty()) { "Размеры матрицы должны быть положительными" }
        cols = data[0].size
        require(data.all { it.size == cols }) { "Все строки должны иметь одинаковую длину" }
        values = Array(rows) { data[it].copyOf() }
    }

    constructor(rows: Int, cols: Int) : this(zeroData(rows, cols))

    constructor(rows: Int, cols: Int, min: Double, max: Double) : this(randomData(rows, cols, min, max))

    operator fun get(row: Int, col: Int): Double {
        checkIndex(row, col)
        return values[row][col]
    }

    operator fun set(row: Int, col: Int, value: Double) {
        checkIndex(row, col)
        values[row][col] = value
    }

    private fun checkIndex(row: Int, col: Int) {
        require(row in 0 until rows && col in 0 until cols) { "Индекс [$row, $col] вне матрицы $rows x $cols" }
    }

    operator fun plus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) { "Для сложения размеры должны совпадать" }
        return Matrix(Array(rows) { i -> DoubleArray(cols) { j -> this[i, j] + other[i, j] } })
    }

    operator fun minus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) { "Для вычитания размеры должны совпадать" }
        return Matrix(Array(rows) { i -> DoubleArray(cols) { j -> this[i, j] - other[i, j] } })
    }

    operator fun times(other: Matrix): Matrix {
        require(cols == other.rows) { "Для умножения число столбцов слева должно совпадать с числом строк справа" }
        val result = Matrix(rows, other.cols)
        for (i in 0 until rows) {
            for (j in 0 until other.cols) {
                for (k in 0 until cols) result[i, j] += this[i, k] * other[k, j]
            }
        }
        return result
    }

    operator fun times(number: Double): Matrix =
        Matrix(Array(rows) { i -> DoubleArray(cols) { j -> this[i, j] * number } })

    override fun toString(): String = values.joinToString("\n") { row ->
        row.joinToString(" ", "[ ", " ]") { "%.3f".format(it) }
    }
}

operator fun Double.times(matrix: Matrix): Matrix = matrix * this

private fun zeroData(rows: Int, cols: Int): Array<DoubleArray> {
    require(rows > 0 && cols > 0) { "Размеры матрицы должны быть положительными" }
    return Array(rows) { DoubleArray(cols) }
}

private fun randomData(rows: Int, cols: Int, min: Double, max: Double): Array<DoubleArray> {
    require(min.isFinite() && max.isFinite() && min < max && (max - min).isFinite()) { "Нужен конечный диапазон min < max" }
    val data = zeroData(rows, cols)
    for (row in data) {
        for (j in row.indices) row[j] = Random.nextDouble(min, max)
    }
    return data
}

class SquareMatrix(data: Array<DoubleArray>) : Matrix(data) {
    init {
        require(rows == cols) { "Матрица должна быть квадратной" }
    }

    constructor(size: Int) : this(zeroData(size, size))
    constructor(size: Int, min: Double, max: Double) : this(randomData(size, size, min, max))

    private fun copyData(): Array<DoubleArray> = Array(rows) { i -> DoubleArray(cols) { j -> this[i, j] } }

    private fun pivotRow(data: Array<DoubleArray>, col: Int): Int {
        var best = col
        for (i in col + 1 until rows) {
            if (abs(data[i][col]) > abs(data[best][col])) best = i
        }
        return best
    }

    fun determinant(): Double {
        val a = copyData()
        var result = 1.0
        for (col in 0 until cols) {
            val pivot = pivotRow(a, col)
            if (abs(a[pivot][col]) < 1e-10) return 0.0
            if (pivot != col) {
                val temp = a[col]
                a[col] = a[pivot]
                a[pivot] = temp
                result = -result
            }
            result *= a[col][col]
            for (i in col + 1 until rows) {
                val factor = a[i][col] / a[col][col]
                for (j in col until cols) a[i][j] -= factor * a[col][j]
            }
        }
        return result
    }

    fun inverse(): SquareMatrix {
        val a = copyData()
        val result = Array(rows) { i -> DoubleArray(cols) { j -> if (i == j) 1.0 else 0.0 } }
        for (col in 0 until cols) {
            val pivot = pivotRow(a, col)
            require(abs(a[pivot][col]) >= 1e-10) { "Матрица вырождена или слишком близка к вырожденной" }
            val temp = a[col]
            a[col] = a[pivot]
            a[pivot] = temp
            val tempResult = result[col]
            result[col] = result[pivot]
            result[pivot] = tempResult
            val divisor = a[col][col]
            for (j in 0 until cols) {
                a[col][j] /= divisor
                result[col][j] /= divisor
            }
            for (i in 0 until rows) {
                if (i == col) continue
                val factor = a[i][col]
                for (j in 0 until cols) {
                    a[i][j] -= factor * a[col][j]
                    result[i][j] -= factor * result[col][j]
                }
            }
        }
        return SquareMatrix(result)
    }
}
