package com.example.cardash;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

/** Top-down car on a road. The lane lines move with the GPS speed. */
public class RoadView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float speed;      // km/h
    private float offset;
    private long last;

    public RoadView(Context c) { super(c); }

    public void setSpeed(float kmh) {
        speed = kmh;
        last = SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        // drawing space: x -60..260, y 24..260 (cropped close so the car is large)
        float k = Math.min(getWidth() / 320f, getHeight() / 236f);
        c.translate(getWidth() / 2f - 100 * k, getHeight() / 2f - 142 * k);
        c.scale(k, k);

        long now = SystemClock.uptimeMillis();
        offset = (offset + speed * 2.7f * (now - last) / 1000f) % 64;
        last = now;

        line(0xFF8A93A0, 4);
        for (float y = -64 + offset; y < 344; y += 64) {
            c.drawLine(-30, y, -30, y + 36, p);
            c.drawLine(230, y, 230, y + 36, p);
        }

        fill(0xFFD9DEE5);
        c.drawRoundRect(52, 36, 148, 248, 40, 40, p);
        fill(0xFF2A303A);
        Path front = new Path();
        front.moveTo(64, 104); front.quadTo(100, 82, 136, 104);
        front.lineTo(128, 134); front.lineTo(72, 134); front.close();
        c.drawPath(front, p);
        Path rear = new Path();
        rear.moveTo(72, 198); rear.lineTo(128, 198); rear.lineTo(134, 222);
        rear.quadTo(100, 236, 66, 222); rear.close();
        c.drawPath(rear, p);
        fill(0xFFC3C9D2);
        c.drawRoundRect(70, 138, 130, 194, 8, 8, p);
        line(0xFF8A93A0, 5);
        c.drawLine(62, 44, 80, 40, p);
        c.drawLine(120, 40, 138, 44, p);
        line(0xFFFF5D55, 5);
        c.drawLine(64, 242, 82, 245, p);
        c.drawLine(118, 245, 136, 242, p);

        if (speed > 0) postInvalidateOnAnimation();
    }

    private void fill(int color) { p.setStyle(Paint.Style.FILL); p.setColor(color); }

    private void line(int color, float w) {
        p.setStyle(Paint.Style.STROKE); p.setColor(color);
        p.setStrokeWidth(w); p.setStrokeCap(Paint.Cap.ROUND);
    }
}
