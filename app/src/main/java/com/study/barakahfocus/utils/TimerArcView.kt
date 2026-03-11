package com.study.barakahfocus.utils

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.study.barakahfocus.R

class TimerArcView @JvmOverloads constructor(
    ctx: Context, attrs: AttributeSet? = null, defStyle: Int = 0
) : View(ctx, attrs, defStyle) {

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 24f; strokeCap = Paint.Cap.ROUND
        color = ctx.getColor(R.color.timer_track)
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 24f; strokeCap = Paint.Cap.ROUND
        color = ctx.getColor(R.color.timer_focus)
    }
    private val rect = RectF()
    private var sweep = 0f

    fun setSweep(angle: Float) { sweep = angle; invalidate() }

    fun animateColor(newColor: Int) {
        ValueAnimator.ofArgb(arcPaint.color, newColor).apply {
            duration = 600
            addUpdateListener { arcPaint.color = it.animatedValue as Int; invalidate() }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        val pad = 28f
        rect.set(pad, pad, width - pad, height - pad)
        canvas.drawArc(rect, 0f, 360f, false, trackPaint)
        if (sweep > 0f) canvas.drawArc(rect, -90f, sweep, false, arcPaint)
    }
}
