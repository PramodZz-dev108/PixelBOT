package com.pixelstudio.bot;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class EspView extends View {
    public Paint fovPaint = new Paint();
    public Paint boxPaint = new Paint();
    public int fovRadius = 150;
    public boolean isEspActive = false;
    public float targetX = 0, targetY = 0;

    public EspView(Context context) {
        super(context);
        fovPaint.setColor(Color.WHITE);
        fovPaint.setStyle(Paint.Style.STROKE);
        fovPaint.setStrokeWidth(3f);
        fovPaint.setAntiAlias(true);

        boxPaint.setColor(Color.YELLOW);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(2f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawCircle(getWidth() / 2, getHeight() / 2, fovRadius, fovPaint);
        if (isEspActive && targetX > 0) {
            canvas.drawRect(targetX - 30, targetY - 60, targetX + 30, targetY + 10, boxPaint);
        }
    }
}