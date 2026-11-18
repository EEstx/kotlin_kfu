import kotlin.math.abs

data class Point(val x: Double, val y: Double)

class Interpolation {
    private val points = mutableListOf<Point>()
    private var weights = doubleArrayOf()

    fun getPoints(): List<Point> = points.toList()

    fun add(point: Point) {
        require(point.x.isFinite() && point.y.isFinite()) { "Координаты должны быть конечными числами" }
        require(points.none { abs(it.x - point.x) <= 1e-9 }) { "Точка с таким X уже есть (допуск 1e-9)" }
        points.add(point)
        weights = DoubleArray(points.size) { i ->
            var weight = 1.0
            for (j in points.indices) {
                if (i != j) weight /= points[i].x - points[j].x
            }
            weight
        }
    }

    fun clear() {
        points.clear()
        weights = doubleArrayOf()
    }

    fun valueAt(x: Double): Double {
        if (points.isEmpty() || !x.isFinite()) return Double.NaN
        if (points.size == 1) return points[0].y
        for (point in points) {
            if (x == point.x) return point.y
        }
        var top = 0.0
        var bottom = 0.0
        for (i in points.indices) {
            val term = weights[i] / (x - points[i].x)
            top += term * points[i].y
            bottom += term
        }
        return top / bottom
    }
}

data class Bounds(val xMin: Double, val xMax: Double, val yMin: Double, val yMax: Double) {
    init {
        require(listOf(xMin, xMax, yMin, yMax).all { it.isFinite() }) { "Границы должны быть конечными числами" }
        require(xMin < xMax && yMin < yMax) { "Минимум должен быть меньше максимума" }
        require((xMax - xMin).isFinite() && (yMax - yMin).isFinite()) { "Слишком большой диапазон" }
    }

    fun toPoint(sx: Double, sy: Double, width: Int, height: Int): Point = Point(
        xMin + sx / width * (xMax - xMin),
        yMax - sy / height * (yMax - yMin)
    )

    fun screenX(x: Double, width: Int): Double = (x - xMin) / (xMax - xMin) * width
    fun screenY(y: Double, height: Int): Double = (yMax - y) / (yMax - yMin) * height
}
