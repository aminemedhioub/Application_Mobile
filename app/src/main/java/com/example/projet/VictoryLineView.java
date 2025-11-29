package com.example.projet;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;

public class VictoryLineView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path fullPath = new Path();
    private final Path animPath = new Path();
    private float progress = 0f;
    private int winType = -1;

    public VictoryLineView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(22f);
        paint.setColor(ContextCompat.getColor(context, R.color.victory_neon));
        paint.setShadowLayer(24f, 0, 0, ContextCompat.getColor(context, R.color.victory_neon)); // Glow
    }

    public void showVictory(int type) {
        this.winType = type;
        this.progress = 0f;
        fullPath.reset();
        animPath.reset();
        setVisibility(VISIBLE);
        // Forcer la mesure immédiate
        if (getWidth() > 0 && getHeight() > 0) {
            buildPath(type);
            startAnimation();
        }
        // Si la vue n'est pas encore mesurée → on attend
        post(this::requestLayout);
    }

    public void hideLine() {
        winType = -1;
        progress = 0f;
        setVisibility(GONE);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0 && winType != -1 && fullPath.isEmpty()) {
            buildPath(winType);
            startAnimation();
        }
    }

    private void buildPath(int type) {
        float width = getWidth();
        float height = getHeight();
        float cellW = width / 3f;
        float cellH = height / 3f;
        float padX = cellW * 0.5f;
        float padY = cellH * 0.5f;

        switch (type) {
            case 0: fullPath.moveTo(padX, padY);                     fullPath.lineTo(width - padX, padY); break;
            case 1: fullPath.moveTo(padX, cellH + padY);             fullPath.lineTo(width - padX, cellH + padY); break;
            case 2: fullPath.moveTo(padX, cellH * 2 + padY);         fullPath.lineTo(width - padX, cellH * 2 + padY); break;
            case 3: fullPath.moveTo(padX, padY);                     fullPath.lineTo(padX, height - padY); break;
            case 4: fullPath.moveTo(cellW + padX, padY);             fullPath.lineTo(cellW + padX, height - padY); break;
            case 5: fullPath.moveTo(cellW * 2 + padX, padY);         fullPath.lineTo(cellW * 2 + padX, height - padY); break;
            case 6: fullPath.moveTo(padX, padY);                     fullPath.lineTo(width - padX, height - padY); break;
            case 7: fullPath.moveTo(width - padX, padY);             fullPath.lineTo(padX, height - padY); break;
        }
    }

    private void startAnimation() {
        progress = 0f;
        final long duration = 1400; // 1.4 seconde d'animation
        final long frame = 20;
        post(new Runnable() {
            @Override public void run() {
                progress += (float) frame / duration;
                if (progress >= 1f) {
                    progress = 1f;
                    postDelayed(this, 1500); // clignote
                } else {
                    postDelayed(this, frame);
                }
                invalidate();
            }
        });
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (winType == -1 || fullPath.isEmpty()) return;

        animPath.reset();
        PathMeasure pm = new PathMeasure(fullPath, false);
        float len = pm.getLength();
        float stop = len * Math.min(progress, 1f);
        pm.getSegment(0, stop, animPath, true);

        // 3 couches de glow
        paint.setAlpha(70);
        paint.setStrokeWidth(40f);
        canvas.drawPath(animPath, paint);

        paint.setAlpha(160);
        paint.setStrokeWidth(30f);
        canvas.drawPath(animPath, paint);

        paint.setAlpha(255);
        paint.setStrokeWidth(22f);
        canvas.drawPath(animPath, paint);
    }
}