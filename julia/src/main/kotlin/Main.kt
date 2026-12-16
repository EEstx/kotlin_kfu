import kotlinx.coroutines.*
import java.awt.*
import java.awt.event.*
import java.awt.image.BufferedImage
import java.awt.image.DataBufferInt
import javax.swing.*
import kotlin.math.*

data class Complex(val re: Double, val im: Double)

private val JULIA_PRESETS = mapOf(
    KeyEvent.VK_1 to Complex(-0.7, 0.27015),
    KeyEvent.VK_2 to Complex(-0.8, 0.156),
    KeyEvent.VK_3 to Complex(0.285, 0.01),
    KeyEvent.VK_4 to Complex(-0.4, 0.6),
)

class JuliaPanel(
    private val onToggleFullscreen: () -> Unit,
    private val onEnsureFullscreen: () -> Unit,
) : JPanel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var renderJob: Job? = null

    @Volatile
    private var image: BufferedImage? = null

    // Текущая константа c для z = z^2 + c
    private var c = JULIA_PRESETS.getValue(KeyEvent.VK_1)

    // Границы видимой области на комплексной плоскости
    private var xMin = -2.0
    private var xMax = 2.0
    private var yMin = -1.5
    private var yMax = 1.5
    private var initializedBounds = false

    // Прямоугольник выделения мышью
    private var dragStart: Point? = null
    private var dragCurrent: Point? = null

    init {
        background = Color.BLACK
        isFocusable = true

        // Пересчёт пропорций при изменении размера окна
        addComponentListener(object : ComponentAdapter() {
            override fun componentResized(e: ComponentEvent) {
                if (width < 10 || height < 10) return
                if (!initializedBounds) {
                    initializedBounds = true
                    resetView()
                } else {
                    val cx = (xMin + xMax) / 2.0
                    val ySpan = yMax - yMin
                    val xSpan = ySpan * (width.toDouble() / height.toDouble())
                    xMin = cx - xSpan / 2.0
                    xMax = cx + xSpan / 2.0
                    scheduleRender()
                }
            }
        })

        // Зум колесом мыши относительно точки под курсором
        addMouseWheelListener { e ->
            if (width <= 0 || height <= 0) return@addMouseWheelListener
            val factor = if (e.wheelRotation < 0) 0.8 else 1.25
            zoomAt(e.x, e.y, factor)
        }

        // Выделение области ЛКМ для увеличения во весь экран
        val mouseAdapter = object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    requestFocusInWindow()
                    dragStart = e.point
                    dragCurrent = e.point
                    repaint()
                }
            }

            override fun mouseDragged(e: MouseEvent) {
                if (dragStart != null) {
                    dragCurrent = e.point
                    repaint()
                }
            }

            override fun mouseReleased(e: MouseEvent) {
                val start = dragStart ?: return
                dragStart = null
                dragCurrent = null

                if (!SwingUtilities.isLeftMouseButton(e) || width <= 0 || height <= 0) {
                    repaint()
                    return
                }

                val rx0 = min(start.x, e.x).coerceIn(0, width)
                val rx1 = max(start.x, e.x).coerceIn(0, width)
                val ry0 = min(start.y, e.y).coerceIn(0, height)
                val ry1 = max(start.y, e.y).coerceIn(0, height)

                // Игнорируем случайный клик без протяжки
                if (rx1 - rx0 < 12 || ry1 - ry0 < 12) {
                    repaint()
                    return
                }

                zoomToSelection(rx0, ry0, rx1, ry1)
            }
        }
        addMouseListener(mouseAdapter)
        addMouseMotionListener(mouseAdapter)

        // Горячие клавиши
        addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                when (e.keyCode) {
                    KeyEvent.VK_R -> resetView()
                    KeyEvent.VK_F11 -> onToggleFullscreen()
                    KeyEvent.VK_ESCAPE -> onToggleFullscreen()
                    else -> JULIA_PRESETS[e.keyCode]?.let { preset ->
                        c = preset
                        resetView()
                    }
                }
            }
        })
    }

    fun resetView() {
        if (width <= 0 || height <= 0) return
        val ySpan = 3.0
        val xSpan = ySpan * (width.toDouble() / height.toDouble())
        xMin = -xSpan / 2.0
        xMax = xSpan / 2.0
        yMin = -ySpan / 2.0
        yMax = ySpan / 2.0
        scheduleRender()
    }

    private fun zoomAt(px: Int, py: Int, scale: Double) {
        val cx = xMin + (px.toDouble() / width) * (xMax - xMin)
        val cy = yMax - (py.toDouble() / height) * (yMax - yMin)

        val newW = (xMax - xMin) * scale
        val newH = (yMax - yMin) * scale

        xMin = cx - (px.toDouble() / width) * newW
        xMax = xMin + newW
        yMax = cy + (py.toDouble() / height) * newH
        yMin = yMax - newH

        scheduleRender()
    }

    private fun zoomToSelection(rx0: Int, ry0: Int, rx1: Int, ry1: Int) {
        val nxMin = xMin + (rx0.toDouble() / width) * (xMax - xMin)
        val nxMax = xMin + (rx1.toDouble() / width) * (xMax - xMin)
        val nyMax = yMax - (ry0.toDouble() / height) * (yMax - yMin)
        val nyMin = yMax - (ry1.toDouble() / height) * (yMax - yMin)

        // Подгоняем выделенный прямоугольник под пропорции экрана без искажений
        var selW = nxMax - nxMin
        var selH = nyMax - nyMin
        val cx = (nxMin + nxMax) / 2.0
        val cy = (nyMin + nyMax) / 2.0
        val screenRatio = width.toDouble() / height.toDouble()

        if (selW / selH > screenRatio) {
            selH = selW / screenRatio
        } else {
            selW = selH * screenRatio
        }

        xMin = cx - selW / 2.0
        xMax = cx + selW / 2.0
        yMin = cy - selH / 2.0
        yMax = cy + selH / 2.0

        onEnsureFullscreen()
        scheduleRender()
    }

    private fun scheduleRender() {
        val w = width
        val h = height
        if (w <= 0 || h <= 0) return

        val snapXMin = xMin
        val snapXMax = xMax
        val snapYMin = yMin
        val snapYMax = yMax
        val snapC = c

        // Отменяем предыдущий рендер, если он ещё не успел завершиться
        renderJob?.cancel()
        renderJob = scope.launch {
            val nextImage = renderJuliaParallel(w, h, snapXMin, snapXMax, snapYMin, snapYMax, snapC)
            ensureActive()
            image = nextImage
            SwingUtilities.invokeLater { repaint() }
        }
    }

    /**
     * Параллельный расчёт множества Жюлиа на корутинах по горизонтальным полосам.
     */
    private suspend fun renderJuliaParallel(
        w: Int,
        h: Int,
        xMin: Double,
        xMax: Double,
        yMin: Double,
        yMax: Double,
        c: Complex,
    ): BufferedImage = coroutineScope {
        val buf = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val pixels = (buf.raster.dataBuffer as DataBufferInt).data

        // Автоматически повышаем детализацию при глубоком приближении
        val zoom = 3.0 / max(yMax - yMin, 1e-15)
        val maxIter = (140 + 50.0 * max(0.0, ln(max(zoom, 1.0)) / ln(2.0))).toInt()

        val dx = (xMax - xMin) / w
        val dy = (yMax - yMin) / h
        val cRe = c.re
        val cIm = c.im
        val ln2 = ln(2.0)

        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
        val strips = cores * 2
        val stripHeight = (h + strips - 1) / strips

        val jobs = (0 until strips).map { stripIndex ->
            async {
                val yStart = stripIndex * stripHeight
                val yEnd = min(yStart + stripHeight, h)

                for (py in yStart until yEnd) {
                    // Мгновенный выход при отмене корутины новым зумом
                    ensureActive()

                    val rowOffset = py * w
                    val zIm0 = yMax - py * dy

                    for (px in 0 until w) {
                        var zr = xMin + px * dx
                        var zi = zIm0
                        var iter = 0
                        var mag2 = zr * zr + zi * zi

                        // Радиус выхода 4 (mag2 <= 16) даёт более гладкий градиент
                        while (mag2 <= 16.0 && iter < maxIter) {
                            val nextZr = zr * zr - zi * zi + cRe
                            zi = 2.0 * zr * zi + cIm
                            zr = nextZr
                            mag2 = zr * zr + zi * zi
                            iter++
                        }

                        pixels[rowOffset + px] = if (iter == maxIter) {
                            0x000000
                        } else {
                            val logZn = ln(mag2) * 0.5
                            val nu = ln(logZn / ln2) / ln2
                            val smooth = (iter + 1.0 - nu) * 0.14
                            val r = (127.5 * (1.0 + sin(smooth))).toInt().coerceIn(0, 255)
                            val g = (127.5 * (1.0 + sin(smooth + 2.094))).toInt().coerceIn(0, 255)
                            val b = (127.5 * (1.0 + sin(smooth + 4.188))).toInt().coerceIn(0, 255)
                            (r shl 16) or (g shl 8) or b
                        }
                    }
                }
            }
        }

        jobs.awaitAll()
        buf
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g as Graphics2D

        image?.let { img ->
            g2.drawImage(img, 0, 0, width, height, null)
        }

        // Отрисовка рамки выделения
        val start = dragStart
        val current = dragCurrent
        if (start != null && current != null) {
            val rx = min(start.x, current.x)
            val ry = min(start.y, current.y)
            val rw = abs(current.x - start.x)
            val rh = abs(current.y - start.y)

            g2.color = Color(0, 255, 204, 45)
            g2.fillRect(rx, ry, rw, rh)

            g2.color = Color(0, 255, 204)
            g2.stroke = BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, floatArrayOf(6f, 4f), 0f)
            g2.drawRect(rx, ry, rw, rh)
        }

        // Подсказка по управлению
        g2.font = Font("Monospaced", Font.PLAIN, 13)
        val hud = "Колесо: зум | ЛКМ: выделить область | R: сброс | 1-4: форма | F11/Esc: экран"
        g2.color = Color(0, 0, 0, 150)
        g2.fillRect(10, 10, g2.fontMetrics.stringWidth(hud) + 16, 26)
        g2.color = Color(230, 230, 230)
        g2.drawString(hud, 18, 28)
    }

    fun dispose() {
        scope.cancel()
    }
}

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Множество Жюлиа (Kotlin Coroutines)")
        var isFullscreen = true

        fun applyFullscreen(enable: Boolean) {
            isFullscreen = enable
            frame.dispose()
            frame.isUndecorated = enable
            frame.extendedState = if (enable) JFrame.MAXIMIZED_BOTH else JFrame.NORMAL
            if (!enable) {
                frame.setSize(1280, 720)
                frame.setLocationRelativeTo(null)
            }
            frame.isVisible = true
        }

        val panel = JuliaPanel(
            onToggleFullscreen = { applyFullscreen(!isFullscreen) },
            onEnsureFullscreen = { if (!isFullscreen) applyFullscreen(true) },
        )

        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.contentPane = panel
        frame.addWindowListener(object : WindowAdapter() {
            override fun windowClosing(e: WindowEvent) {
                panel.dispose()
            }
        })

        applyFullscreen(true)
        panel.requestFocusInWindow()
    }
}
