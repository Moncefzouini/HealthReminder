package com.example.healthreminder.ui.statistics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import com.example.healthreminder.R;
import com.example.healthreminder.ui.common.UiKit;

/** Graphique local de présentation, sans bibliothèque ni service externe. */
public class ProgressChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private double[] values = new double[0];
    private String[] labels = new String[0];

    public ProgressChartView(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    public void setData(double[] values, String[] labels) {
        this.values = values.clone();
        this.labels = labels.clone();
        invalidate();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.length == 0) {
            return;
        }
        double maximum = 1;
        for (double value : values) {
            maximum = Math.max(maximum, value);
        }
        float left = dp(40);
        float right = getWidth() - dp(4);
        float top = dp(14);
        float bottom = getHeight() - dp(28);
        float width = (right - left) / values.length;
        paint.setTextSize(dp(10));
        for (int step = 0; step <= 2; step++) {
            float y = bottom - (bottom - top) * step / 2;
            paint.setColor(getResources().getColor(R.color.health_border, null));
            paint.setStrokeWidth(dp(1));
            canvas.drawLine(left, y, right, y, paint);
            paint.setColor(getResources().getColor(R.color.health_secondary, null));
            paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(UiKit.number(maximum * step / 2), left - dp(4), y + dp(3), paint);
        }
        for (int i = 0; i < values.length; i++) {
            float height = (float) ((bottom - top) * values[i] / maximum);
            float gap = Math.min(dp(5), width / 5);
            paint.setColor(getResources().getColor(
                    i == values.length - 1 ? R.color.health_green_dark : R.color.health_green, null));
            bar.set(left + i * width + gap, bottom - height, left + (i + 1) * width - gap, bottom);
            canvas.drawRoundRect(bar, dp(3), dp(3), paint);
            if (values.length <= 7 || i % 5 == 0 || i == values.length - 1) {
                paint.setColor(getResources().getColor(R.color.health_secondary, null));
                paint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(labels[i], left + (i + 0.5f) * width, bottom + dp(18), paint);
            }
        }
    }
}
