package com.example.hrd;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class GameBoardView extends View {
    private GameEngine engine;
    private Paint bgPaint, tilePaint, textPaint, borderPaint;
    private int tileSize;
    private float textSize;

    public GameBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaints();
    }

    private void initPaints() {
        bgPaint = new Paint();
        bgPaint.setColor(Color.parseColor("#ECEFF1"));

        tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tilePaint.setColor(Color.parseColor("#FF9800"));

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2);
        borderPaint.setColor(Color.BLACK);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        tileSize = Math.min(w, h) / 4;
        textSize = tileSize * 0.4f;
        textPaint.setTextSize(textSize);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (engine == null) return;

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                int value = engine.getTile(row, col);
                if (value == 0) continue;

                int left = col * tileSize;
                int top = row * tileSize;
                int right = left + tileSize;
                int bottom = top + tileSize;

                RectF rect = new RectF(left, top, right, bottom);
                canvas.drawRoundRect(rect, 15, 15, tilePaint);
                canvas.drawRoundRect(rect, 15, 15, borderPaint);

                float x = left + tileSize / 2f;
                float y = top + tileSize / 2f - (textPaint.ascent() + textPaint.descent()) / 2f;
                canvas.drawText(String.valueOf(value), x, y, textPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && engine != null) {
            int col = (int) (event.getX() / tileSize);
            int row = (int) (event.getY() / tileSize);
            if (row >= 0 && row < 4 && col >= 0 && col < 4) {
                if (getContext() instanceof MainActivity) {
                    ((MainActivity) getContext()).onTileClick(row, col);
                }
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    public void setEngine(GameEngine engine) {
        this.engine = engine;
        invalidate();
    }

    public void refresh() {
        invalidate();
    }
}