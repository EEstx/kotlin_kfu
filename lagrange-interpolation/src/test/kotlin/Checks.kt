import kotlin.math.abs

fun main() {
    val model = Interpolation()
    check(model.valueAt(0.0).isNaN())
    model.add(Point(0.0, 0.0))
    check(model.valueAt(5.0) == 0.0)
    model.add(Point(1.0, 1.0))
    model.add(Point(2.0, 4.0))
    check(abs(model.valueAt(1.5) - 2.25) < 1e-9)
    for (point in model.getPoints()) check(model.valueAt(point.x) == point.y)
    check(runCatching { model.add(Point(1.0 + 1e-10, 5.0)) }.isFailure)
    check(runCatching { model.add(Point(Double.NaN, 1.0)) }.isFailure)
    val bounds = Bounds(-10.0, 10.0, -10.0, 10.0)
    for ((w, h) in listOf(800 to 600, 1200 to 400)) {
        val p = bounds.toPoint(123.0, 234.0, w, h)
        check(abs(bounds.screenX(p.x, w) - 123.0) < 1e-9)
        check(abs(bounds.screenY(p.y, h) - 234.0) < 1e-9)
    }
    check(bounds.toPoint(0.0, 0.0, 800, 600) == Point(-10.0, 10.0))
    check(runCatching { Bounds(1.0, 1.0, -1.0, 1.0) }.isFailure)
    check(runCatching { Bounds(0.0, Double.POSITIVE_INFINITY, -1.0, 1.0) }.isFailure)
    model.clear()
    check(model.getPoints().isEmpty() && model.valueAt(1.0).isNaN())
    println("Проверки интерполяции пройдены")
}
