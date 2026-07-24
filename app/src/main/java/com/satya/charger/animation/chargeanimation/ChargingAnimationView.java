package com.satya.charger.animation.chargeanimation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChargingAnimationView extends View {

    private Paint ringPaint;
    private Paint glowPaint;
    private Paint particlePaint;
    private RectF ringBounds = new RectF();
    private float rotationAngle = 0f;
    private boolean isAnimating = false;
    private List<Particle> particles = new ArrayList<>();
    private Random random = new Random();

    public ChargingAnimationView(Context context) {
        super(context);
        init();
    }

    public ChargingAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(12f);
        ringPaint.setColor(Color.parseColor("#00F2FE"));

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(24f);
        glowPaint.setColor(Color.parseColor("#3300F2FE"));

        particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        particlePaint.setStyle(Paint.Style.FILL);
        particlePaint.setColor(Color.parseColor("#4FACFE"));

        // Initialize particles
        for (int i = 0; i < 40; i++) {
            particles.add(new Particle());
        }
    }

    public void startAnimation() {
        isAnimating = true;
        invalidate();
    }

    public void stopAnimation() {
        isAnimating = false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        float centerX = width / 2f;
        float centerY = height / 2f;
        // Adjust radius to fit better inside the inner ring
        float radius = Math.min(width, height) * 0.45f;

        ringBounds.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius);

        // 1. Draw Outer Glow Ring
        canvas.drawCircle(centerX, centerY, radius, glowPaint);

        // 2. Draw Rotating Energy Sweep Arc
        canvas.save();
        canvas.rotate(rotationAngle, centerX, centerY);
        canvas.drawArc(ringBounds, 0, 270, false, ringPaint);
        canvas.restore();

        // 3. Update & Draw Energy Particles moving inward
        for (Particle particle : particles) {
            particle.update(centerX, centerY, radius);
            particlePaint.setAlpha(particle.alpha);
            canvas.drawCircle(particle.x, particle.y, particle.size, particlePaint);
        }

        // Increment rotation angle
        rotationAngle = (rotationAngle + 3f) % 360f;

        if (isAnimating) {
            postInvalidateOnAnimation();
        }
    }

    private class Particle {
        float x, y;
        float angle;
        float dist;
        float speed;
        float size;
        int alpha;

        Particle() {
            reset(400f); // Default initial max radius
        }

        void reset(float maxRadius) {
            angle = random.nextFloat() * 360f;
            dist = maxRadius * (0.8f + random.nextFloat() * 0.4f);
            speed = 2f + random.nextFloat() * 4f;
            size = 4f + random.nextFloat() * 6f;
            alpha = 255;
        }

        void update(float centerX, float centerY, float maxRadius) {
            dist -= speed;
            if (dist <= 20f) {
                reset(maxRadius);
            }
            double rad = Math.toRadians(angle);
            x = (float) (centerX + Math.cos(rad) * dist);
            y = (float) (centerY + Math.sin(rad) * dist);
            alpha = (int) (255 * (dist / maxRadius));
            if (alpha < 0) alpha = 0;
            if (alpha > 255) alpha = 255;
        }
    }
}