package com.wmgdg.android1deskclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.util.Calendar;

public class ClockView extends View {
    private final Paint paint = new Paint();
    private boolean digital = true;

    public ClockView(Context context) {
        super(context);
        paint.setAntiAlias(true);
        setFocusable(true);
    }

    public void toggleMode() {
        digital = !digital;
        invalidate();
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xff000000);

        if (digital) {
            drawDigital(canvas);
        } else {
            drawAnalog(canvas);
        }
    }

    private void drawDigital(Canvas canvas) {
        Calendar now = Calendar.getInstance();
        String time = twoDigits(now.get(Calendar.HOUR_OF_DAY)) + ":"
                + twoDigits(now.get(Calendar.MINUTE)) + ":"
                + twoDigits(now.get(Calendar.SECOND));

        float size = Math.min(getWidth() / 4.8f, getHeight() / 2.8f);
        if (size < 24) {
            size = 24;
        }

        paint.setColor(0xffeeeeee);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(time, getWidth() / 2.0f,
                getHeight() / 2.0f + size / 3.0f, paint);

        paint.setColor(0xff999999);
        paint.setTextSize(Math.max(18, size / 5.0f));

        String date = twoDigits(now.get(Calendar.DAY_OF_MONTH)) + "/"
                + twoDigits(now.get(Calendar.MONTH) + 1) + "/"
                + now.get(Calendar.YEAR);

        canvas.drawText(date, getWidth() / 2.0f,
                getHeight() / 2.0f + size * 1.15f, paint);
    }

    private void drawAnalog(Canvas canvas) {
        float cx = getWidth() / 2.0f;
        float cy = getHeight() / 2.0f;
        float radius = Math.min(getWidth(), getHeight()) * 0.39f;

        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR);
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);

        paint.setColor(0xffeeeeee);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(3, radius * 0.025f));
        canvas.drawCircle(cx, cy, radius, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(Math.max(20, radius * 0.13f));

        for (int i = 1; i <= 12; i++) {
            double angle = (i * Math.PI / 6.0) - Math.PI / 2.0;
            float x = cx + (float) Math.cos(angle) * radius * 0.78f;
            float y = cy + (float) Math.sin(angle) * radius * 0.78f
                    + paint.getTextSize() / 3.0f;
            canvas.drawText(String.valueOf(i), x, y, paint);
        }

        double hourAngle =
                ((hour + minute / 60.0) * Math.PI / 6.0) - Math.PI / 2.0;
        double minuteAngle =
                ((minute + second / 60.0) * Math.PI / 30.0) - Math.PI / 2.0;
        double secondAngle =
                (second * Math.PI / 30.0) - Math.PI / 2.0;

        drawHand(canvas, cx, cy, hourAngle, radius * 0.48f,
                Math.max(5, radius * 0.055f), 0xffeeeeee);
        drawHand(canvas, cx, cy, minuteAngle, radius * 0.68f,
                Math.max(3, radius * 0.035f), 0xffeeeeee);
        drawHand(canvas, cx, cy, secondAngle, radius * 0.76f,
                Math.max(2, radius * 0.015f), 0xffff5555);

        paint.setColor(0xffeeeeee);
        canvas.drawCircle(cx, cy, Math.max(4, radius * 0.04f), paint);
    }

    private void drawHand(Canvas canvas, float cx, float cy, double angle,
                          float length, float width, int color) {
        paint.setColor(color);
        paint.setStrokeWidth(width);

        float x = cx + (float) Math.cos(angle) * length;
        float y = cy + (float) Math.sin(angle) * length;
        canvas.drawLine(cx, cy, x, y, paint);
    }

    private String twoDigits(int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }
}
