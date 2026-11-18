import java.awt.BasicStroke
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.geom.Ellipse2D
import java.awt.geom.Line2D
import javax.swing.*

class GraphPanel : JPanel() {
    val model = Interpolation()
    var viewBounds = Bounds(-10.0, 10.0, -10.0, 10.0)

    init {
        preferredSize = Dimension(850, 550)
        background = Color.WHITE
        addMouseListener(object : MouseAdapter() {
            override fun mousePressed(e: MouseEvent) {
                if (!SwingUtilities.isLeftMouseButton(e) || width <= 0 || height <= 0) return
                try {
                    model.add(viewBounds.toPoint(e.x.toDouble(), e.y.toDouble(), width, height))
                    repaint()
                } catch (e: IllegalArgumentException) {
                    JOptionPane.showMessageDialog(this@GraphPanel, e.message, "Не получилось добавить точку", JOptionPane.WARNING_MESSAGE)
                }
            }
        })
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        if (width <= 0 || height <= 0) return
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        // сетка через равные промежутки
        for (i in 0..10) {
            val sx = (i * width / 10).coerceAtMost(width - 1)
            val sy = (i * height / 10).coerceAtMost(height - 1)
            g2.color = Color(225, 225, 225)
            g2.drawLine(sx, 0, sx, height)
            g2.drawLine(0, sy, width, sy)
            val point = Point(
                viewBounds.xMin + i / 10.0 * (viewBounds.xMax - viewBounds.xMin),
                viewBounds.yMax - i / 10.0 * (viewBounds.yMax - viewBounds.yMin)
            )
            g2.color = Color.GRAY
            g2.drawString("%.2g".format(point.x), sx.coerceAtMost((width - 55).coerceAtLeast(0)), height - 6)
            g2.drawString("%.2g".format(point.y), 5, sy.coerceIn(13, height.coerceAtLeast(13)))
        }
        g2.color = Color.DARK_GRAY
        if (viewBounds.xMin <= 0 && viewBounds.xMax >= 0) {
            val x = viewBounds.screenX(0.0, width).toInt()
            g2.drawLine(x, 0, x, height)
        }
        if (viewBounds.yMin <= 0 && viewBounds.yMax >= 0) {
            val y = viewBounds.screenY(0.0, height).toInt()
            g2.drawLine(0, y, width, y)
        }
        g2.color = Color(30, 100, 210)
        g2.stroke = BasicStroke(2f)
        var previousY: Double? = null
        for (sx in 0 until width) {
            val x = viewBounds.toPoint(sx.toDouble(), 0.0, width, height).x
            val y = model.valueAt(x)
            val sy = viewBounds.screenY(y, height)
            // далеко за окном линию обрываем
            if (!y.isFinite() || !sy.isFinite() || sy < -height.toDouble() || sy > 2.0 * height) {
                previousY = null
                continue
            }
            val last = previousY
            if (last != null) g2.draw(Line2D.Double(sx - 1.0, last, sx.toDouble(), sy))
            previousY = sy
        }
        g2.color = Color(210, 45, 45)
        for (point in model.getPoints()) {
            val x = viewBounds.screenX(point.x, width)
            val y = viewBounds.screenY(point.y, height)
            if (x.isFinite() && y.isFinite() && x >= 0 && x < width && y >= 0 && y < height) {
                g2.fill(Ellipse2D.Double(x - 5, y - 5, 10.0, 10.0))
            }
        }
        g2.dispose()
    }
}

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Интерполяция Лагранжа")
        val graph = GraphPanel()
        val controls = JPanel()
        val fields = listOf(JTextField("-10", 5), JTextField("10", 5), JTextField("-10", 5), JTextField("10", 5))
        val labels = listOf("xMin", "xMax", "yMin", "yMax")
        for (i in fields.indices) {
            controls.add(JLabel(labels[i]))
            controls.add(fields[i])
        }
        val apply = JButton("Применить")
        apply.addActionListener {
            try {
                val values = fields.map { it.text.trim().replace(',', '.').toDouble() }
                graph.viewBounds = Bounds(values[0], values[1], values[2], values[3])
                graph.repaint()
            } catch (e: IllegalArgumentException) {
                JOptionPane.showMessageDialog(frame, "Проверьте границы: нужны конечные числа, минимум меньше максимума.", "Ошибка", JOptionPane.ERROR_MESSAGE)
            }
        }
        val clear = JButton("Очистить")
        clear.addActionListener { graph.model.clear(); graph.repaint() }
        controls.add(apply)
        controls.add(clear)
        frame.add(graph, BorderLayout.CENTER)
        frame.add(controls, BorderLayout.SOUTH)
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.pack()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}
