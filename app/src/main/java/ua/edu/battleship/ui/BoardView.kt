package ua.edu.battleship.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import ua.edu.battleship.R
import ua.edu.battleship.game.Board
import ua.edu.battleship.game.CellState
import ua.edu.battleship.game.Coordinate

class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {
    var board: Board? = null
        set(value) {
            field = value
            invalidate()
        }

    var revealShips: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    var highlightedCell: Coordinate? = null
        set(value) {
            field = value
            invalidate()
        }

    var formatter: CoordinateFormatter? = null
        set(value) {
            field = value
            invalidate()
        }

    var onCellClickListener: ((Coordinate) -> Unit)? = null

    private var geometry = BoardGeometry(0f, 0f)
    private var tappedCell: Coordinate? = null

    private val waterPaint = fillPaint(R.color.board_water)
    private val shipPaint = fillPaint(R.color.board_ship)
    private val hitPaint = fillPaint(R.color.board_hit)
    private val sunkPaint = fillPaint(R.color.board_sunk)
    private val missPaint = fillPaint(R.color.board_miss)
    private val gridPaint = strokePaint(R.color.board_grid, GRID_WIDTH_DP)
    private val hitCrossPaint = strokePaint(R.color.board_hit_cross, CROSS_WIDTH_DP)
    private val sunkCrossPaint = strokePaint(R.color.board_sunk_cross, CROSS_WIDTH_DP)
    private val highlightPaint = strokePaint(R.color.board_highlight, HIGHLIGHT_WIDTH_DP)
    private val labelPaint = fillPaint(R.color.board_label).apply {
        textAlign = Paint.Align.CENTER
    }

    private fun fillPaint(colorRes: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = context.getColor(colorRes)
    }

    private fun strokePaint(colorRes: Int, widthDp: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = context.getColor(colorRes)
        strokeWidth = dpToPx(widthDp)
        strokeCap = Paint.Cap.ROUND
    }

    private fun dpToPx(dp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        val widthIsFree = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
        val heightIsFree = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED
        val side = when {
            widthIsFree && heightIsFree -> dpToPx(DEFAULT_SIDE_DP).toInt()
            widthIsFree -> height
            heightIsFree -> width
            else -> min(width, height)
        }
        setMeasuredDimension(
            resolveSize(side, widthMeasureSpec),
            resolveSize(side, heightMeasureSpec),
        )
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        geometry = BoardGeometry(width.toFloat(), height.toFloat())
        labelPaint.textSize = geometry.cellSize * LABEL_TEXT_RATIO
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val g = geometry
        canvas.drawRect(g.gridLeft, g.gridTop, g.gridRight, g.gridBottom, waterPaint)
        drawLabels(canvas)
        board?.let { drawCells(canvas, it) }
        drawGrid(canvas)
        highlightedCell?.let { drawHighlight(canvas, it) }
    }

    private fun drawLabels(canvas: Canvas) {
        val labels = formatter ?: return
        val g = geometry
        val baselineShift = (g.cellSize - labelPaint.descent() - labelPaint.ascent()) / 2
        for (index in 0 until Board.SIZE) {
            canvas.drawText(
                labels.columnLabel(index),
                g.cellLeft(index) + g.cellSize / 2,
                g.top + baselineShift,
                labelPaint,
            )
            canvas.drawText(
                labels.rowLabel(index),
                g.left + g.cellSize / 2,
                g.cellTop(index) + baselineShift,
                labelPaint,
            )
        }
    }

    private fun drawCells(canvas: Canvas, board: Board) {
        for (cell in Board.ALL_CELLS) {
            when (board.stateAt(cell, revealShips)) {
                CellState.EMPTY -> Unit
                CellState.SHIP -> fillCell(canvas, cell, shipPaint)
                CellState.MISS -> drawMiss(canvas, cell)
                CellState.HIT -> {
                    fillCell(canvas, cell, hitPaint)
                    drawCross(canvas, cell, hitCrossPaint)
                }
                CellState.SUNK -> {
                    fillCell(canvas, cell, sunkPaint)
                    drawCross(canvas, cell, sunkCrossPaint)
                }
            }
        }
    }

    private fun fillCell(canvas: Canvas, cell: Coordinate, paint: Paint) {
        val left = geometry.cellLeft(cell.column)
        val top = geometry.cellTop(cell.row)
        canvas.drawRect(left, top, left + geometry.cellSize, top + geometry.cellSize, paint)
    }

    private fun drawMiss(canvas: Canvas, cell: Coordinate) {
        val size = geometry.cellSize
        canvas.drawCircle(
            geometry.cellLeft(cell.column) + size / 2,
            geometry.cellTop(cell.row) + size / 2,
            size * MISS_DOT_RATIO,
            missPaint,
        )
    }

    private fun drawCross(canvas: Canvas, cell: Coordinate, paint: Paint) {
        val size = geometry.cellSize
        val margin = size * CROSS_MARGIN_RATIO
        val left = geometry.cellLeft(cell.column) + margin
        val top = geometry.cellTop(cell.row) + margin
        val right = geometry.cellLeft(cell.column) + size - margin
        val bottom = geometry.cellTop(cell.row) + size - margin
        canvas.drawLine(left, top, right, bottom, paint)
        canvas.drawLine(left, bottom, right, top, paint)
    }

    private fun drawGrid(canvas: Canvas) {
        val g = geometry
        for (index in 0..Board.SIZE) {
            val x = g.gridLeft + index * g.cellSize
            val y = g.gridTop + index * g.cellSize
            canvas.drawLine(x, g.gridTop, x, g.gridBottom, gridPaint)
            canvas.drawLine(g.gridLeft, y, g.gridRight, y, gridPaint)
        }
    }

    private fun drawHighlight(canvas: Canvas, cell: Coordinate) {
        val left = geometry.cellLeft(cell.column)
        val top = geometry.cellTop(cell.row)
        canvas.drawRect(
            left,
            top,
            left + geometry.cellSize,
            top + geometry.cellSize,
            highlightPaint,
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) {
            return false
        }
        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> true
            MotionEvent.ACTION_UP -> {
                tappedCell = geometry.cellAt(event.x, event.y)
                if (tappedCell != null) {
                    performClick()
                }
                true
            }
            else -> super.onTouchEvent(event)
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        tappedCell?.let { onCellClickListener?.invoke(it) }
        tappedCell = null
        return true
    }

    private companion object {
        const val DEFAULT_SIDE_DP = 320f
        const val GRID_WIDTH_DP = 1f
        const val CROSS_WIDTH_DP = 2.5f
        const val HIGHLIGHT_WIDTH_DP = 3f
        const val LABEL_TEXT_RATIO = 0.5f
        const val MISS_DOT_RATIO = 0.14f
        const val CROSS_MARGIN_RATIO = 0.22f
    }
}
