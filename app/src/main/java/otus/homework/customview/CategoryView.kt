package otus.homework.customview

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.View
import otus.homework.customview.model.PieChartData
import java.util.Calendar
import java.util.Date


const val DAILY_EXPENSES = "dailyExpenses"
const val SUPER_STATE = "dailyExpenses"

class CategoryView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var h = 0f
    private var w = 0f

    private var maxAmount = 0
    private var minAmount = 0

    val dailyExpenses = mutableMapOf<String, Int>()
    val path = Path()


    init {
        paint.color = Color.BLACK
        paint.strokeWidth = 8f
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        this.w = w.toFloat()
        this.h = h.toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        drawCategory(canvas)
    }

    fun setup(data: List<PieChartData>) {
        val calendar = Calendar.getInstance()

        dailyExpenses.clear()

        data
            .forEach { expense ->
                calendar.time = Date(expense.time * 1000)
                val dateKey = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}-${calendar.get(Calendar.DAY_OF_MONTH)}"
                dailyExpenses[dateKey] = (dailyExpenses[dateKey] ?: 0) + expense.amount
            }

        maxAmount = dailyExpenses.values.maxOrNull() ?: 0
        minAmount = dailyExpenses.values.minOrNull() ?: 0

        invalidate()
    }

    private fun drawCategory(canvas: Canvas) {
        val sortedDates = dailyExpenses.keys.sorted()

        if (sortedDates.isEmpty()) return

        val stepX = if (sortedDates.size > 1)
            w / (sortedDates.size - 1)
        else 0f
        val amountRange = maxAmount - minAmount
        val stepY = if (amountRange > 0) h / amountRange else 0f

        var isFirst = true

        path.reset()

        sortedDates.forEachIndexed { index, date ->
            val amount = dailyExpenses[date] ?: 0
            val x = stepX * index
            val y = h - (amount - minAmount) * stepY

            if (isFirst) {
                path.moveTo(x, y)
                isFirst = false
            } else {
                path.lineTo(x, y)
            }
        }

        canvas.drawPath(path, paint)


        paint.style = Paint.Style.FILL
        sortedDates.forEachIndexed { index, date ->
            val amount = dailyExpenses[date] ?: 0
            val x = stepX * index
            val y = h - (amount - minAmount) * stepY

            canvas.drawCircle(x, y, 8f, paint)
        }
        paint.style = Paint.Style.STROKE

    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredWidth = 600
        val desiredHeight = 400

        val width = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            else -> desiredWidth
        }

        val height = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredHeight, heightSize)
            else -> desiredHeight
        }

        setMeasuredDimension(width, height)
    }

    override fun onSaveInstanceState(): Parcelable? {
        val superState = super.onSaveInstanceState()

        return Bundle().apply {
            putSerializable(DAILY_EXPENSES, HashMap(dailyExpenses))
            putParcelable(SUPER_STATE, superState)
        }

    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is Bundle) {
            val savedMap = state.getSerializable(DAILY_EXPENSES) as? HashMap<String, Int>

            dailyExpenses.clear()
            if (savedMap != null) {
                dailyExpenses.putAll(savedMap)

                maxAmount = dailyExpenses.values.maxOrNull() ?: 0
                minAmount = dailyExpenses.values.minOrNull() ?: 0
                invalidate()
            }

            val superState = state.getParcelable<Parcelable>(SUPER_STATE)
            super.onRestoreInstanceState(superState)

        } else {
            super.onRestoreInstanceState(state)
        }

    }

}