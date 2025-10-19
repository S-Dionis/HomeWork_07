package otus.homework.customview

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import otus.homework.customview.model.PieChartData
import androidx.core.graphics.toColorInt
import kotlin.math.atan2
import kotlin.math.sqrt

class PieChartView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    View(context, attrs) {

    data class Grouped(val category: String, val amount: Int, val data: List<PieChartData>)

    private var onSectorClickListener: ((String) -> Unit)? = null

    private var groups = listOf<Grouped>()
    private var totalAmount = 0f
    private var radius = 0f
    private var selectedCategory: String? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val colors = intArrayOf(
        "#FF6B6B".toColorInt(),
        "#4ECDC4".toColorInt(),
        "#45B7D1".toColorInt(),
        "#96CEB4".toColorInt(),
        "#FFEAA7".toColorInt(),
        "#DDA0DD".toColorInt(),
        "#98D8C8".toColorInt(),
        "#F7DC6F".toColorInt(),
        "#BB8FCE".toColorInt(),
        "#85C1E9".toColorInt()
    )

    private var rectF = RectF(0f, 0f, 0f, 0f)
    private var centerY = 0f
    private var centerX = 0f

    fun setOnSectorClickListener(listener: (String) -> Unit) {
        onSectorClickListener = listener
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        centerX = w / 2f
        centerY = h / 2f

        radius = minOf(w, h) / 2f

        rectF = RectF(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )
    }

    override fun onDraw(canvas: Canvas) {

        var startAngle = -90f

        groups.forEachIndexed { index, category ->
            val sweepAngle = (category.amount / totalAmount) * 360f

            paint.color = colors[index % colors.size]

            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)

            if (category.category == selectedCategory) {
                strokePaint.color = Color.RED
                strokePaint.style = Paint.Style.STROKE
                strokePaint.strokeWidth = 5f

                canvas.drawArc(rectF, startAngle, sweepAngle, true, strokePaint)
            }

            startAngle += sweepAngle
        }

    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredSize = 400 // Minimum size for pie chart

        val width = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredSize, widthSize)
            else -> desiredSize
        }

        val height = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredSize, heightSize)
            else -> desiredSize
        }

        setMeasuredDimension(width, height)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val dx = event.x - centerX
            val dy = event.y - centerY
            val distance = sqrt(dx * dx + dy * dy)

            // Check if click is within the donut area
            if (distance < radius) {
                val angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                val normalizedAngle = (angle + 90f + 360f) % 360f

                var currentAngle = 0f
                groups.forEach { category ->
                    val sweepAngle = (category.amount / totalAmount) * 360f
                    if (normalizedAngle >= currentAngle && normalizedAngle < currentAngle + sweepAngle) {

                        selectedCategory = category.category
                        onSectorClickListener?.invoke(category.category)
                        invalidate()
                        return true
                    }
                    currentAngle += sweepAngle
                }

            }
        }


        return super.onTouchEvent(event)
    }

    fun setup(data: List<PieChartData>) {
        this.totalAmount = data.sumOf { it.amount }.toFloat()

        groups = data.groupBy { it.category }
            .map { (category, data) -> Grouped(category, data.sumOf { it.amount }, data) }

        invalidate()
    }

    override fun onSaveInstanceState(): Parcelable? {
        super.onSaveInstanceState()

        val bundle = Bundle()
        bundle.putString("category", selectedCategory)
        return bundle

    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        super.onRestoreInstanceState(state)

        if (state is Bundle) {
            selectedCategory = state.getString("category")
        }

    }


}